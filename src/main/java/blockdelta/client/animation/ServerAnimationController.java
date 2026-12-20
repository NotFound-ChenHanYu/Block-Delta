//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.Objects;
import java.util.UUID;
import java.util.function.LongSupplier;

public final class ServerAnimationController {
  private boolean offHand;
  private String activeClip;
  private final ClipDurationProvider clipDurationProvider;
  private double lastUpdateTime;
  private Object equippedInstance;
  private boolean playerEligible;
  private Object levelIdentity;
  private boolean initialized;
  private double clipStartTime;
  private WeaponDefinition weapon;
  private boolean fineAnimationsEnabled;
  private boolean equipInterrupted;
  private long lastRequestSequence;
  private double clipEndTime;
  private long revision;
  private String previousClip;
  private String formId;
  private String clipFormId;
  private double equipStartTime;
  private final LongSupplier revisionSupplier;
  private static final long NO_REQUEST_SEQUENCE = -1L;

  public boolean fineAnimationsEnabled() {
    return this.fineAnimationsEnabled;
  }

  public void updateEquippedWeapon(
      final WeaponDefinition weaponDefinition,
      final String s,
      final Object o,
      final boolean offHand,
      final Object levelIdentity,
      final boolean animationEnabled,
      final double lastUpdateTime) {
    requireFiniteTime(lastUpdateTime);
    final String anObject =
        (weaponDefinition == null) ? "default" : (weaponDefinition).displayForm(s);
    final boolean b =
        !this.initialized
            || this.weapon != weaponDefinition
            || !Objects.equals(this.equippedInstance, o)
            || this.levelIdentity != levelIdentity
            || this.offHand != offHand;
    final boolean b2 = this.playerEligible != animationEnabled;
    final boolean b3 = !(this.formId).equals(anObject);
    this.weapon = weaponDefinition;
    this.formId = anObject;
    this.equippedInstance = o;
    this.levelIdentity = levelIdentity;
    this.offHand = offHand;
    this.playerEligible = animationEnabled;
    this.initialized = true;
    if (b) {
      this.equipInterrupted = false;
      this.equipStartTime = lastUpdateTime;
      this.lastUpdateTime = lastUpdateTime;
      this.previousClip = "idle";
      this.playClip(
          (weaponDefinition != null && animationEnabled) ? "equip" : "idle", lastUpdateTime);
    } else if (!animationEnabled && !(this.activeClip).equals("idle")) {
      this.lastUpdateTime = lastUpdateTime;
      this.previousClip = "idle";
      this.playClip("idle", lastUpdateTime);
    } else if (b3 && (this.activeClip).equals("idle")) {
      this.playClip("idle", lastUpdateTime);
    } else if (b2) {
      this.revision = (this.revisionSupplier).getAsLong();
    }
    this.update(lastUpdateTime);
  }

  public PlayerAnimationState synchronizedState(
      final UUID player, final String dimension, final double n) {
    this.update(n);
    return new PlayerAnimationState(
        player,
        dimension,
        this.fineAnimationsEnabled && this.playerEligible,
        (this.weapon == null) ? "" : (this.weapon).identifier(),
        this.clipFormId,
        this.activeClip,
        this.offHand,
        this.revision,
        Math.min(600.0, Math.max(0.0, n - this.clipStartTime)));
  }

  public boolean requestAnimation(
      final boolean accepted,
      final String anObject,
      final boolean b,
      final String s,
      final long lastRequestSequence,
      final double n) {
    requireFiniteTime(n);
    if (lastRequestSequence >= 0L && lastRequestSequence > this.lastRequestSequence) {
      this.lastRequestSequence = lastRequestSequence;
      Label_0830:
      {
        if (!(s).isEmpty()) {
          if (!(s).equals("punch")) {
            if (this.playerEligible
                && this.weapon != null
                && ((this.weapon).identifier()).equals(anObject)
                && this.offHand == b
                && (s).matches("(equip|inspect)(_special)?")) {
              if (n + 1.0E-9 < this.lastUpdateTime) {
                if ((this.previousClip).startsWith("attack")) {
                  return false;
                }
                if ((this.previousClip).startsWith("equip")) {
                  if ((s).startsWith("inspect")) {
                    return false;
                  }
                }
              }
              if ((((this.weapon).animationForForm(this.formId)).clips()).containsKey(s)) {
                if ((s).startsWith("equip")
                    && (this.equipInterrupted
                        || n
                            > this.equipStartTime
                                + ((this.weapon).gameplayForForm(this.formId)).equipTime()
                                + 1.0)) {
                  return false;
                }
                break Label_0830;
              }
            }
            return false;
          }
          if (!this.playerEligible
              || this.weapon != null
              || !(anObject).isEmpty()
              || b
              || ((this.activeClip).equals("punch") && n < this.clipStartTime + 0.1)) {
            return false;
          }
        }
      }
      if (this.fineAnimationsEnabled != accepted) {
        this.fineAnimationsEnabled = accepted;
        this.revision = (this.revisionSupplier).getAsLong();
      }
      if (!(s).isEmpty()) {
        if ((s).startsWith("equip")) {
          this.equipInterrupted = true;
        }
        this.playClip(s, n);
      }
      return true;
    }
    return false;
  }

  public void update(final double n) {
    requireFiniteTime(n);
    if (!(this.activeClip).equals("idle") && n >= this.clipEndTime) {
      this.playClip("idle", n);
    }
  }

  public void beginAttackStage(final int n, final double n2) {
    requireFiniteTime(n2);
    if (this.weapon != null
        && this.playerEligible
        && n >= 1
        && n <= (((this.weapon).gameplayForForm(this.formId)).attacks()).size()) {
      this.playClip(("attack" + n), n2);
    }
  }

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效玩家动作时钟");
    }
  }

  public long revision() {
    return this.revision;
  }

  private void playClip(final String s, final double clipStartTime) {
    this.activeClip = s;
    this.clipFormId = this.formId;
    this.clipStartTime = clipStartTime;
    double d =
        (s).equals("idle")
            ? 0.0
            : (this.clipDurationProvider).duration(this.weapon, this.formId, s);
    if (!Double.isFinite(d) || d <= 0.0 || d > 600.0) {
      d =
          ((s).equals("idle")
              ? 0.0
              : ((this.weapon == null)
                  ? 0.6
                  : ((((this.weapon).animationForForm(this.formId)).clips()).get(s)).duration()));
    }
    this.clipEndTime = clipStartTime + d;
    final ClipTiming clipTiming =
        (this.weapon == null)
            ? null
            : ((((this.weapon).animationForForm(this.formId)).clips()).get(s));
    if (clipTiming != null && !(s).equals("idle")) {
      this.lastUpdateTime = clipStartTime + (clipTiming).duration();
      this.previousClip = s;
    }
    this.revision = (this.revisionSupplier).getAsLong();
  }

  public ServerAnimationController(final LongSupplier obj, final ClipDurationProvider obj2) {
    this.formId = "default";
    this.clipFormId = "default";
    this.activeClip = "idle";
    this.previousClip = "idle";
    this.lastRequestSequence = ServerAnimationController.NO_REQUEST_SEQUENCE;
    this.revisionSupplier = Objects.requireNonNull(obj);
    this.clipDurationProvider = Objects.requireNonNull(obj2);
  }
}

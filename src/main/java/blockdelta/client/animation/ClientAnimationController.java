//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.sound.AnimationEnvironment;
import blockdelta.client.sound.WeaponInputController;
import blockdelta.common.weapon.PlayerInputState;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class ClientAnimationController {
  private int lastSelectedSlot;
  public final Map<WeaponDefinition, Set<String>> weaponByWeaponDefinition;
  private Object lastPlayer;
  public final Set<WeaponDefinition> weapons;
  public final WeaponInputController offHandAnimation;
  public final WeaponInputController mainHandAnimation;
  private long requestSequence;
  private Object lastLevel;
  private boolean inspectWasDown;
  public final AnimationEnvironment environment;

  public void reset() {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    this.handleInspectInput(input);
  }

  public AnimationSnapshot sampleWeapon(final boolean b, final String anObject, final double n) {
    this.handleWeaponInput((this.environment).input());
    final WeaponInputController weaponInputController =
        b ? this.offHandAnimation : this.mainHandAnimation;
    if ((weaponInputController).weapon != null
        && (((weaponInputController).weapon).identifier()).equals(anObject)) {
      return ((weaponInputController).weaponAnimation).sample(n);
    }
    return null;
  }

  public CameraPose sampleCamera(final double n) {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    final WeaponInputController weaponInputController =
        ((this.mainHandAnimation).weapon != null)
            ? this.mainHandAnimation
            : (((this.offHandAnimation).weapon != null) ? this.offHandAnimation : null);
    return (weaponInputController != null && !(input).spectator())
        ? FirstPersonPoseSampler.sampleCamera(
            ((weaponInputController).weapon).assetsForForm((weaponInputController).displayForm),
            ((weaponInputController).weaponAnimation).sample(n))
        : CameraPose.copy();
  }

  private void handleInspectInput(final PlayerInputState playerInputState) {
    if ((playerInputState).canAnimate()
        && !(playerInputState).screenOpen()
        && !(playerInputState).usingItem()
        && !(playerInputState).spectator()) {
      final WeaponInputController weaponInputController =
          ((this.mainHandAnimation).weapon != null)
              ? this.mainHandAnimation
              : (((this.offHandAnimation).weapon != null) ? this.offHandAnimation : null);
      if (weaponInputController != null
          && ((weaponInputController).weaponAnimation)
              .requestInspect(
                  (playerInputState).time(),
                  (ThreadLocalRandom.current()).nextDouble()
                      < (((weaponInputController).weaponAnimation).animationSettings())
                          .specialInspectProbability())) {
        (weaponInputController).expireSounds((playerInputState).time());
        (this.environment)
            .synchronizeAnimation(
                ((weaponInputController).weapon).identifier(),
                (weaponInputController).displayForm,
                weaponInputController == this.offHandAnimation,
                (((weaponInputController).weaponAnimation).sample((playerInputState).time()))
                    .clip(),
                (playerInputState).time());
      }
    }
  }

  public ClientAnimationController(final AnimationEnvironment environment) {
    this.weaponByWeaponDefinition = new HashMap<WeaponDefinition, Set<String>>();
    this.weapons = new HashSet<WeaponDefinition>();
    this.mainHandAnimation = new WeaponInputController(this);
    this.offHandAnimation = new WeaponInputController(this);
    this.lastSelectedSlot = -1;
    this.environment = environment;
  }

  public boolean hasActiveWeapon() {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    if ((this.mainHandAnimation).weapon == null) {
      return false;
    }
    if (!(input).screenOpen()
        && !(input).usingItem()
        && !(input).spectator()
        && (this.environment).canSendAttackRequests()) {
      final boolean requestAttack =
          ((this.mainHandAnimation).weaponAnimation).requestAttack((input).time());
      if (requestAttack) {
        final WeaponInputController mainHandAnimation = this.mainHandAnimation;
        final long n = this.requestSequence + 1L;
        this.requestSequence = n;
        (mainHandAnimation).attackRequestId = n;
        final String clip;
        final String s =
            clip = (((this.mainHandAnimation).weaponAnimation).sample((input).time())).clip();
        final String s2 = "attack";
        final int int1 = Integer.parseInt((s).substring(6));
        (this.mainHandAnimation).activeAttackIndex = int1;
        (this.mainHandAnimation).attackStartTime = (input).time();
        (this.mainHandAnimation).attackAccepted = false;
        (this.mainHandAnimation).damageRequestSent = false;
        (this.environment)
            .sendAttackRequest(
                ((this.mainHandAnimation).weapon).identifier(),
                (input).selectedSlot(),
                int1,
                (this.mainHandAnimation).attackRequestId);
        (this.environment)
            .synchronizeAnimation(
                ((this.mainHandAnimation).weapon).identifier(),
                (this.mainHandAnimation).displayForm,
                false,
                s,
                (input).time());
        (this.mainHandAnimation).expireSounds((input).time());
      }
      return requestAttack;
    }
    ((this.mainHandAnimation).weaponAnimation).clearBufferedInput();
    return false;
  }

  public void cancelInspect() {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    final boolean b = (input).inspectDown() && !this.inspectWasDown;
    this.inspectWasDown = (input).inspectDown();
    if (!(input).canAnimate()) {
      return;
    }
    if (b) {
      this.handleInspectInput(input);
    }
    if ((this.mainHandAnimation).weaponAnimation != null) {
      if ((input).screenOpen() || (input).usingItem() || (input).spectator()) {
        ((this.mainHandAnimation).weaponAnimation).clearBufferedInput();
      }
      if (((this.mainHandAnimation).weaponAnimation).isAttackReady((input).time())) {
        this.hasActiveWeapon();
      }
    }
    if ((this.offHandAnimation).weaponAnimation != null) {
      ((this.offHandAnimation).weaponAnimation).isAttackReady((input).time());
    }
    (this.mainHandAnimation).expireSounds((input).time());
    (this.offHandAnimation).expireSounds((input).time());
  }

  public void applyAttackResponse(final long n, final boolean b, final float n2) {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    if ((this.mainHandAnimation).weaponAnimation == null
        || (this.mainHandAnimation).attackRequestId != n) {
      return;
    }
    if (b) {
      (this.mainHandAnimation).attackAccepted = true;
      (this.mainHandAnimation).updateSequenceSounds((input).time());
      return;
    }
    if (Float.isFinite(n2) && n2 >= 0.0f) {
      ((this.mainHandAnimation).weaponAnimation)
          .scheduleAttack((input).time(), Math.min(10.0f, n2));
      (this.mainHandAnimation).activeAttackIndex = 0;
      (this.environment)
          .synchronizeAnimation(
              ((this.mainHandAnimation).weapon).identifier(),
              (this.mainHandAnimation).displayForm,
              false,
              "idle",
              (input).time());
      (this.mainHandAnimation).expireSounds((input).time());
    }
  }

  private void handleWeaponInput(final PlayerInputState playerInputState) {
    if (!(playerInputState).canAnimate()) {
      (this.mainHandAnimation).updateWeaponSounds(null, (playerInputState).time());
      (this.offHandAnimation).updateWeaponSounds(null, (playerInputState).time());
      this.lastPlayer = null;
      this.lastLevel = null;
      this.lastSelectedSlot = -1;
      return;
    }
    final Object currentPlayer = (this.environment).currentLevel();
    if (this.lastPlayer != (playerInputState).player()
        || this.lastSelectedSlot != (playerInputState).selectedSlot()
        || this.lastLevel != currentPlayer) {
      (this.mainHandAnimation).updateWeaponSounds(null, (playerInputState).time());
      if (this.lastPlayer != (playerInputState).player() || this.lastLevel != currentPlayer) {
        (this.offHandAnimation).updateWeaponSounds(null, (playerInputState).time());
      }
      this.lastPlayer = (playerInputState).player();
      this.lastLevel = currentPlayer;
      this.lastSelectedSlot = (playerInputState).selectedSlot();
    }
    (this.mainHandAnimation)
        .updateWeaponSounds(
            WeaponRegistry.findWeapon((playerInputState).mainHand()), (playerInputState).time());
    (this.offHandAnimation).updateWeaponSounds(null, (playerInputState).time());
    (this.mainHandAnimation).handleInput(playerInputState);
    (this.offHandAnimation).handleInput(playerInputState);
  }

  public float equipProgress() {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    return ((this.mainHandAnimation).weaponAnimation == null)
        ? 1.0f
        : ((this.mainHandAnimation).weaponAnimation).equipProgress((input).time());
  }

  public boolean suppressVanillaAttack() {
    this.handleWeaponInput((this.environment).input());
    return (this.mainHandAnimation).weapon != null;
  }

  public String selectedForm(final boolean b, final String anObject) {
    this.handleWeaponInput((this.environment).input());
    final WeaponInputController weaponInputController =
        b ? this.offHandAnimation : this.mainHandAnimation;
    return ((weaponInputController).weapon != null
            && (((weaponInputController).weapon).identifier()).equals(anObject))
        ? (weaponInputController).displayForm
        : "default";
  }

  public double animationTime() {
    this.handleWeaponInput((this.environment).input());
    return ((((this.mainHandAnimation).weapon != null)
                ? (this.mainHandAnimation).weapon
                : (this.offHandAnimation).weapon)
            == null)
        ? 0.0
        : ((((((this.mainHandAnimation).weapon != null)
                        ? this.mainHandAnimation
                        : this.offHandAnimation))
                    .weaponAnimation)
                .animationSettings())
            .weaponFov();
  }

  public void attack() {
    final PlayerInputState input = (this.environment).input();
    this.handleWeaponInput(input);
    if ((this.mainHandAnimation).weapon != null
        && !(input).screenOpen()
        && !(input).usingItem()
        && !(input).spectator()) {
      ((this.mainHandAnimation).weaponAnimation).cancelAttack((input).time());
    }
  }
}

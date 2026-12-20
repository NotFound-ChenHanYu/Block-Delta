//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.sound.SoundEventWindow;
import blockdelta.common.weapon.WeaponAnimationSettings;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class WeaponAnimationController {
  private double lastAttackTime;
  private double attackCooldownEndTime;
  private boolean finishing;
  private double currentBlendDuration;
  private CameraPose cameraPose;
  private double clipStartTime;
  private int attackVariantCount;
  private String currentClipName;
  private double bufferedAttackExpiresAt;
  private double equipStartTime;
  private int nextAttackIndex;
  private static final double TIME_EPSILON = 1.0E-9;
  private int bufferedAttackIndex;
  private FirstPersonHandPose handPose;
  public static final double DEFAULT_RECOVERY_SECONDS = 0.1;
  private double equipReadyTime;
  private ClipTransition transition;
  private boolean restartAttackChain;
  private WeaponAnimationSettings animationSettings;
  private long animationSerial;
  private AnimationSnapshot snapshot;

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("Animation time must be finite");
    }
  }

  private boolean isAttackClip() {
    return (this.currentClipName).startsWith("attack");
  }

  private static float normalizedProgress(final double n, final double n2) {
    return (n2 > 0.0) ? ((float) Math.max(0.0, Math.min(1.0, n / n2))) : 1.0f;
  }

  private void advanceTimeline(final double n) {
    final ClipTiming clipTiming = ((this.animationSettings).clips()).get(this.currentClipName);
    if (!(this.currentClipName).equals("idle")
        && n - this.clipStartTime + 1.0E-9 >= (clipTiming).duration()) {
      final AnimationSnapshot snapshotForClip =
          this.snapshotForClip(
              this.currentClipName,
              clipTiming,
              Math.max(0.0, n - this.clipStartTime - (clipTiming).duration()),
              this.animationSerial + 1L);
      this.clipStartTime += (clipTiming).duration();
      this.currentClipName = "idle";
      this.nextAttackIndex = 1;
      this.bufferedAttackIndex = 1;
      this.restartAttackChain = true;
      this.transition = (snapshotForClip).transition();
      this.currentBlendDuration = (this.animationSettings).finishBlendDuration();
      ++this.animationSerial;
    }
  }

  public void beginFinishTransition(final double n) {
    requireFiniteTime(n);
    if (this.finishing) {
      return;
    }
    this.snapshot = this.sample(n);
    this.finishing = true;
    this.clearBufferedInput();
    this.nextAttackIndex = 1;
  }

  private void playClip(final String s, final double clipStartTime) {
    final AnimationSnapshot sample = this.sample(clipStartTime);
    AnimationSnapshot animationSnapshot;
    if ((sample).blendIn() >= 1.0f
        && (sample).blendOut() >= 1.0f
        && (((sample).idlePose() == null && (sample).idleCamera() == null)
            || !((sample).clip()).equals("idle"))) {
      animationSnapshot = null;
    } else {
      animationSnapshot =
          new AnimationSnapshot(
              (sample).clip(),
              (sample).time(),
              (sample).serial(),
              ((sample).blendIn() < 1.0f) ? (sample).transition() : null,
              (sample).blendIn(),
              (sample).blendOut(),
              (sample).idlePose(),
              (sample).idleCamera());
    }
    final AnimationSnapshot sourceSnapshot = animationSnapshot;
    double currentBlendDuration = (((this.animationSettings).clips()).get(s)).blendIn();
    if (currentBlendDuration == 0.0
        && ((sample).clip()).equals("idle")
        && (sample).blendIn() < 1.0f) {
      currentBlendDuration =
          Math.max(0.0, (this.animationSettings).finishBlendDuration() - (sample).time());
    }
    this.transition = new ClipTransition((sample).clip(), (sample).time(), sourceSnapshot);
    this.currentClipName = s;
    this.clipStartTime = clipStartTime;
    this.currentBlendDuration = currentBlendDuration;
    ++this.animationSerial;
  }

  public void scheduleAttack(final double n, final double d) {
    requireFiniteTime(n);
    if (Double.isFinite(d) && d >= 0.0) {
      final AnimationSnapshot sample = this.sample(n);
      this.transition = new ClipTransition((sample).clip(), (sample).time(), sample);
      this.currentClipName = "idle";
      this.clipStartTime = n;
      this.currentBlendDuration = (this.animationSettings).finishBlendDuration();
      this.nextAttackIndex = 1;
      this.clearBufferedInput();
      this.equipStartTime = n;
      this.equipReadyTime = n + d;
      this.attackCooldownEndTime = Double.NEGATIVE_INFINITY;
      ++this.animationSerial;
      return;
    }
    throw new IllegalArgumentException("无效攻击等待时间");
  }

  public boolean requestAttack(final double lastAttackTime) {
    if (!this.isAttackReady(lastAttackTime)) {
      return false;
    }
    final int n = this.isAttackClip() ? this.bufferedAttackIndex : 1;
    this.playClip(("attack" + n), lastAttackTime);
    this.nextAttackIndex = n % this.attackVariantCount + 1;
    final ClipTiming clipTiming = ((this.animationSettings).clips()).get(this.currentClipName);
    this.lastAttackTime = lastAttackTime;
    this.attackCooldownEndTime =
        lastAttackTime
            + Math.max(
                (this.animationSettings).fireInterval(),
                Math.max(0.0, (clipTiming).attackInterval()));
    this.clearBufferedInput();
    return true;
  }

  public WeaponAnimationSettings animationSettings() {
    return this.animationSettings;
  }

  public float equipProgress(final double n) {
    requireFiniteTime(n);
    final double n2 =
        (this.currentClipName).startsWith("equip")
            ? (this.clipStartTime + (this.animationSettings).equipTime())
            : Math.max(this.attackCooldownEndTime, this.equipReadyTime);
    final double n3 =
        (this.currentClipName).startsWith("equip")
            ? (this.animationSettings).equipTime()
            : (n2
                - ((this.equipReadyTime >= this.attackCooldownEndTime)
                    ? this.equipStartTime
                    : this.lastAttackTime));
    return (n3 <= 0.0) ? 1.0f : ((float) Math.max(0.0, Math.min(1.0, 1.0 - (n2 - n) / n3)));
  }

  public void cancelAttack(final double n) {
    requireFiniteTime(n);
    if (this.finishing) {
      return;
    }
    this.advanceTimeline(n);
    if (this.bufferedAttackExpiresAt >= n && !this.isEquipping(n)) {
      return;
    }
    this.restartAttackChain =
        (!this.isAttackClip()
            || n - this.clipStartTime + 1.0E-9 >= this.clipDuration(this.currentClipName));
    this.bufferedAttackIndex = (this.restartAttackChain ? 1 : this.nextAttackIndex);
    this.bufferedAttackExpiresAt =
        Math.max(
            n + (this.animationSettings).inputBufferLifetime(),
            Math.max(this.attackCooldownEndTime, this.equipReadyTime) + 0.1);
  }

  public boolean isAttackReady(final double n) {
    requireFiniteTime(n);
    if (this.finishing) {
      return false;
    }
    this.advanceTimeline(n);
    if (this.bufferedAttackExpiresAt < n) {
      this.clearBufferedInput();
    }
    return this.bufferedAttackExpiresAt >= n && this.isEquipping(n);
  }

  public static WeaponAnimationSettings readAnimationSettings(final InputStream inputStream) {
    Objects.requireNonNull(inputStream, "stream");
    try {
      final InputStreamReader inputStreamReader =
          new InputStreamReader(inputStream, StandardCharsets.UTF_8);
      try {
        final JsonObject asJsonObject =
            (JsonParser.parseReader((Reader) inputStreamReader)).getAsJsonObject();
        final HashMap hashMap = new HashMap();
        final HashMap hashMap2 = new HashMap();
        if ((asJsonObject).has("combos")) {
          final Iterator iterator = ((asJsonObject).getAsJsonArray("combos")).iterator();
          while ((iterator).hasNext()) {
            final JsonObject asJsonObject2 = ((JsonElement) (iterator).next()).getAsJsonObject();
            ((Map) hashMap)
                .put(
                    ((asJsonObject2).get("clip")).getAsString(),
                    Double.valueOf(finiteParameter(asJsonObject2, "recoveryStart", 0.0)));
            if ((asJsonObject2).has("restartStart")
                && !((asJsonObject2).get("restartStart")).isJsonNull()) {
              ((Map) hashMap2)
                  .put(
                      ((asJsonObject2).get("clip")).getAsString(),
                      Double.valueOf(finiteParameter(asJsonObject2, "restartStart", 0.0)));
            }
          }
        }
        final HashMap<String, ClipTiming> clips = new HashMap<String, ClipTiming>();
        final Iterator iterator2 =
            ((Set) ((asJsonObject).getAsJsonObject("clips")).entrySet()).iterator();
        while ((iterator2).hasNext()) {
          final Map.Entry entry = (Map.Entry) (iterator2).next();
          final JsonObject asJsonObject3 = ((JsonElement) (entry).getValue()).getAsJsonObject();
          final ArrayList<SoundEventWindow> sounds = new ArrayList<SoundEventWindow>();
          if ((asJsonObject3).has("soundMarkers")) {
            final Iterator iterator3 = ((asJsonObject3).getAsJsonArray("soundMarkers")).iterator();
            while ((iterator3).hasNext()) {
              final JsonObject asJsonObject4 = ((JsonElement) (iterator3).next()).getAsJsonObject();
              ((List<SoundEventWindow>) sounds)
                  .add(
                      new SoundEventWindow(
                          ((asJsonObject4).get("event")).getAsString(),
                          finiteParameter(asJsonObject4, "start", 0.0),
                          finiteParameter(asJsonObject4, "end", 0.0),
                          ((asJsonObject4).get("stopOnSequenceExit")).getAsBoolean(),
                          finiteParameter(asJsonObject4, "duration", 0.0)));
            }
          }
          final double finiteParameter = finiteParameter(asJsonObject3, "duration", 0.0);
          double recoveryStart =
              ((Number)
                      hashMap.getOrDefault(
                          entry.getKey(), finiteParameter(asJsonObject3, "recoveryStart", 0.0)))
                  .doubleValue();
          double restartStart =
              ((Number)
                      hashMap2.getOrDefault(
                          entry.getKey(),
                          finiteParameter(asJsonObject3, "restartStart", finiteParameter / 2.0)))
                  .doubleValue();
          clips.put(
              (String) entry.getKey(),
              new ClipTiming(
                  finiteParameter,
                  finiteParameter(asJsonObject3, "blendIn", 0.0),
                  finiteParameter(asJsonObject3, "blendOut", 0.0),
                  recoveryStart,
                  restartStart,
                  asJsonObject3.has("damageDelay")
                      ? finiteParameter(asJsonObject3, "damageDelay", 0.0)
                      : -1.0,
                  asJsonObject3.has("attackInterval")
                      ? finiteParameter(asJsonObject3, "attackInterval", 0.0)
                      : -1.0,
                  sounds));
        }
        final JsonObject jsonObject =
            (asJsonObject).has("userOverride")
                ? (asJsonObject).getAsJsonObject("userOverride")
                : new JsonObject();
        final WeaponAnimationSettings weaponAnimationSettings =
            new WeaponAnimationSettings(
                finiteParameter(asJsonObject, "weaponFov", 85.0),
                finiteParameter(asJsonObject, "fireInterval", 0.5),
                finiteParameter(asJsonObject, "equipTime", 0.5),
                finiteParameter(asJsonObject, "comboInputBufferLifetime", 0.5),
                finiteParameter(jsonObject, "specialEquipProbability", 0.3),
                finiteParameter(jsonObject, "finishBlendDuration", 0.2),
                clips,
                finiteParameter(jsonObject, "specialInspectProbability", 0.0));
        (inputStreamReader).close();
        return weaponAnimationSettings;
      } catch (final Throwable t) {
        try {
          (inputStreamReader).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final IOException | RuntimeException cause) {
      throw new IllegalArgumentException("Invalid weapon playback parameters", (Throwable) cause);
    }
  }

  public void clearBufferedInput() {
    this.bufferedAttackExpiresAt = Double.NEGATIVE_INFINITY;
    this.bufferedAttackIndex = 1;
    this.restartAttackChain = true;
  }

  public void setIdleCameraPose(final CameraPose obj) {
    this.cameraPose = Objects.requireNonNull(obj, "pose");
  }

  private static boolean isAttackStage(final String s, final int n) {
    for (int i = 1; i <= n; ++i) {
      if ((s).equals("attack" + i)) {
        return true;
      }
    }
    return false;
  }

  public boolean requestInspect(final double n, final boolean b) {
    requireFiniteTime(n);
    if (this.finishing) {
      return false;
    }
    this.advanceTimeline(n);
    if (!this.isAttackClip() && !(this.currentClipName).startsWith("equip")) {
      this.clearBufferedInput();
      this.nextAttackIndex = 1;
      this.playClip(
          (this.currentClipName).startsWith("inspect")
              ? this.currentClipName
              : ((b && ((this.animationSettings).clips()).containsKey("inspect_special"))
                  ? "inspect_special"
                  : "inspect"),
          n);
      return true;
    }
    return false;
  }

  public boolean isBusy(final double n) {
    return this.requestInspect(n, false);
  }

  public void setAnimationSettings(final WeaponAnimationSettings weaponAnimationSettings) {
    final WeaponAnimationController weaponAnimationController =
        new WeaponAnimationController(weaponAnimationSettings);
    if (!((weaponAnimationSettings).clips()).containsKey(this.currentClipName)) {
      throw new IllegalArgumentException("当前动作不属于新的武器状态");
    }
    this.animationSettings = (weaponAnimationController).animationSettings;
    this.attackVariantCount = (weaponAnimationController).attackVariantCount;
    if (this.nextAttackIndex > this.attackVariantCount) {
      this.nextAttackIndex = 1;
    }
    if (this.bufferedAttackIndex > this.attackVariantCount) {
      this.clearBufferedInput();
    }
  }

  public AnimationSnapshot sample(final double n) {
    requireFiniteTime(n);
    if (this.finishing) {
      return this.snapshot;
    }
    final double max = Math.max(0.0, n - this.clipStartTime);
    final ClipTiming clipTiming = ((this.animationSettings).clips()).get(this.currentClipName);
    if (!(this.currentClipName).equals("idle") && max + 1.0E-9 >= (clipTiming).duration()) {
      return this.snapshotForClip(
          this.currentClipName,
          clipTiming,
          Math.max(0.0, max - (clipTiming).duration()),
          this.animationSerial + 1L);
    }
    return new AnimationSnapshot(
        this.currentClipName,
        max,
        this.animationSerial,
        this.transition,
        normalizedProgress(max, this.currentBlendDuration),
        ((clipTiming).blendOut() > 0.0 && this.isAttackClip())
            ? ((float)
                Math.max(
                    0.0, Math.min(1.0, ((clipTiming).duration() - max) / (clipTiming).blendOut())))
            : 1.0f,
        this.handPose,
        this.cameraPose);
  }

  public double clipDuration(final String s) {
    final ClipTiming clipTiming = ((this.animationSettings).clips()).get(s);
    if (clipTiming != null && (s).startsWith("attack")) {
      return (clipTiming).restartStart();
    }
    throw new IllegalArgumentException("Unknown attack clip: " + s);
  }

  private AnimationSnapshot snapshotForClip(
      final String s, final ClipTiming clipTiming, final double time, final long serial) {
    return new AnimationSnapshot(
        "idle",
        time,
        serial,
        ((s).startsWith("attack") && (clipTiming).blendOut() > 0.0)
            ? new ClipTransition("idle", 0.0)
            : new ClipTransition(s, (clipTiming).duration()),
        normalizedProgress(time, (this.animationSettings).finishBlendDuration()),
        1.0f,
        this.handPose,
        this.cameraPose);
  }

  private boolean isEquipping(final double n) {
    if (n + 1.0E-9 < Math.max(this.equipReadyTime, this.attackCooldownEndTime)) {
      return false;
    }
    final double n2 = n - this.clipStartTime;
    if ((this.currentClipName).startsWith("equip")) {
      return n2 >= (this.animationSettings).equipTime();
    }
    if (!this.isAttackClip()) {
      return true;
    }
    final ClipTiming clipTiming = ((this.animationSettings).clips()).get(this.currentClipName);
    return n2 + 1.0E-9
        >= (this.restartAttackChain ? (clipTiming).restartStart() : (clipTiming).recoveryStart());
  }

  public void finishCurrentClip(final double n) {
    requireFiniteTime(n);
    this.currentClipName = "idle";
    this.clipStartTime = n;
    this.equipReadyTime = Double.NEGATIVE_INFINITY;
    this.attackCooldownEndTime = Double.NEGATIVE_INFINITY;
    this.lastAttackTime = n;
    this.bufferedAttackExpiresAt = Double.NEGATIVE_INFINITY;
    this.bufferedAttackIndex = 1;
    this.restartAttackChain = true;
    this.nextAttackIndex = 1;
    this.transition = null;
    this.currentBlendDuration = 0.0;
    this.finishing = false;
    this.snapshot = null;
    this.handPose = null;
    this.cameraPose = null;
    ++this.animationSerial;
  }

  public void setIdleHandPose(final FirstPersonHandPose obj) {
    this.handPose = Objects.requireNonNull(obj, "pose");
  }

  public void requestEquip(final double n, final boolean b) {
    this.finishCurrentClip(n);
    this.playClip(
        (b && ((this.animationSettings).clips()).containsKey("equip_special"))
            ? "equip_special"
            : "equip",
        n);
  }

  private static double finiteParameter(
      final JsonObject jsonObject, final String s, final double n) {
    final JsonElement value = (jsonObject).get(s);
    final double d = (value != null && !(value).isJsonNull()) ? (value).getAsDouble() : n;
    if (Double.isFinite(d) && d >= 0.0) {
      return d;
    }
    throw new IllegalArgumentException("Invalid parameter: " + s);
  }

  public boolean isFinishing() {
    return this.finishing;
  }

  public WeaponAnimationController(final WeaponAnimationSettings obj) {
    this.currentClipName = "idle";
    this.equipReadyTime = Double.NEGATIVE_INFINITY;
    this.attackCooldownEndTime = Double.NEGATIVE_INFINITY;
    this.bufferedAttackExpiresAt = Double.NEGATIVE_INFINITY;
    this.bufferedAttackIndex = 1;
    this.restartAttackChain = true;
    this.nextAttackIndex = 1;
    this.animationSettings = Objects.requireNonNull(obj, "parameters");
    int attackVariantCount = 0;
    for (attackVariantCount = 0;
        ((obj).clips()).containsKey("attack" + (attackVariantCount + 1));
        ++attackVariantCount) {}
    if (attackVariantCount == 0) {
      throw new IllegalArgumentException("Missing attack1 clip");
    }
    final Iterator<String> iterator = (((obj).clips()).keySet()).iterator();
    while ((iterator).hasNext()) {
      final String s = (iterator).next();
      if ((s).startsWith("attack") && !isAttackStage(s, attackVariantCount)) {
        throw new IllegalArgumentException("Attack clips must be numbered contiguously: " + s);
      }
    }
    this.attackVariantCount = attackVariantCount;
  }
}

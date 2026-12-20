//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.client.animation.ClipTiming;
import blockdelta.client.animation.WeaponAnimationController;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public record WeaponAnimationSettings(
    double weaponFov,
    double fireInterval,
    double equipTime,
    double inputBufferLifetime,
    double specialEquipProbability,
    double finishBlendDuration,
    Map<String, ClipTiming> clips,
    double specialInspectProbability) {
  public double weaponFov() {
    return this.weaponFov;
  }

  public double fireInterval() {
    return this.fireInterval;
  }

  public Map<String, ClipTiming> clips() {
    return this.clips;
  }

  public double specialInspectProbability() {
    return this.specialInspectProbability;
  }

  public static WeaponAnimationSettings read(final InputStream inputStream) {
    return WeaponAnimationController.readAnimationSettings(inputStream);
  }

  public double inputBufferLifetime() {
    return this.inputBufferLifetime;
  }

  public WeaponAnimationSettings(
      final double weaponFov,
      final double fireInterval,
      final double equipTime,
      final double inputBufferLifetime,
      final double specialEquipProbability,
      final double finishBlendDuration,
      final Map<String, ClipTiming> clips) {
    this(
        weaponFov,
        fireInterval,
        equipTime,
        inputBufferLifetime,
        specialEquipProbability,
        finishBlendDuration,
        clips,
        0.0);
  }

  public double equipTime() {
    return this.equipTime;
  }

  public double specialEquipProbability() {
    return this.specialEquipProbability;
  }

  public double finishBlendDuration() {
    return this.finishBlendDuration;
  }

  public WeaponAnimationSettings(
      final double n,
      final double n2,
      final double n3,
      final double n4,
      final double n5,
      final Map<String, ClipTiming> map) {
    this(n, n2, n3, n4, n5, 0.2, map);
  }

  public WeaponAnimationSettings(
      final double weaponFov,
      final double fireInterval,
      final double equipTime,
      final double inputBufferLifetime,
      final double specialEquipProbability,
      final double finishBlendDuration,
      final Map<String, ClipTiming> clips,
      final double specialInspectProbability) {
    for (final double d :
        new double[] {
          weaponFov,
          fireInterval,
          equipTime,
          inputBufferLifetime,
          specialEquipProbability,
          finishBlendDuration,
          specialInspectProbability
        }) {
      if (!Double.isFinite(d) || d < 0.0) {
        throw new IllegalArgumentException("Invalid playback parameter");
      }
    }
    if (weaponFov <= 0.0
        || weaponFov >= 180.0
        || specialEquipProbability > 1.0
        || specialInspectProbability > 1.0) {
      throw new IllegalArgumentException("Invalid FOV or equip probability");
    }
    final Map<String, ClipTiming> copy = Map.copyOf(clips);
    if (!copy.keySet().containsAll(List.of("idle", "equip", "inspect", "attack1"))) {
      throw new IllegalArgumentException("Missing required weapon clips");
    }
    this.weaponFov = weaponFov;
    this.fireInterval = fireInterval;
    this.equipTime = equipTime;
    this.inputBufferLifetime = inputBufferLifetime;
    this.specialEquipProbability = specialEquipProbability;
    this.finishBlendDuration = finishBlendDuration;
    this.clips = copy;
    this.specialInspectProbability = specialInspectProbability;
  }
}

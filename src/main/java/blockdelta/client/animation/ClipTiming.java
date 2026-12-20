//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.sound.SoundEventWindow;
import java.util.Collection;
import java.util.List;

public record ClipTiming(
    double duration,
    double blendIn,
    double blendOut,
    double recoveryStart,
    double restartStart,
    double damageDelay,
    double attackInterval,
    List<SoundEventWindow> sounds) {
  public double duration() {
    return this.duration;
  }

  public double blendIn() {
    return this.blendIn;
  }

  public double attackInterval() {
    return this.attackInterval;
  }

  public List<SoundEventWindow> sounds() {
    return this.sounds;
  }

  public ClipTiming(
      final double n,
      final double n2,
      final double n3,
      final double n4,
      final List<SoundEventWindow> list) {
    this(n, n2, n3, n4, n / 2.0, list);
  }

  public double recoveryStart() {
    return this.recoveryStart;
  }

  public ClipTiming(
      final double duration,
      final double blendIn,
      final double blendOut,
      final double recoveryStart,
      final double restartStart,
      final double damageDelay,
      final List<SoundEventWindow> sounds) {
    this(duration, blendIn, blendOut, recoveryStart, restartStart, damageDelay, -1.0, sounds);
  }

  public double blendOut() {
    return this.blendOut;
  }

  public double restartStart() {
    return this.restartStart;
  }

  public double damageDelay() {
    return this.damageDelay;
  }

  public ClipTiming(
      final double n,
      final double n2,
      final double n3,
      final double n4,
      final double n5,
      final List<SoundEventWindow> list) {
    this(n, n2, n3, n4, n5, -1.0, list);
  }

  public ClipTiming(
      final double duration,
      final double blendIn,
      final double blendOut,
      final double recoveryStart,
      final double restartStart,
      final double damageDelay,
      final double attackInterval,
      final List<SoundEventWindow> sounds) {
    for (final double d : new double[] {duration, blendIn, blendOut, recoveryStart, restartStart}) {
      if (!Double.isFinite(d) || d < 0.0) {
        throw new IllegalArgumentException("Invalid clip timing");
      }
    }
    if (duration <= 0.0 || recoveryStart > duration || restartStart > duration) {
      throw new IllegalArgumentException("Invalid clip duration or input boundary");
    }
    if (!Double.isFinite(damageDelay) || (damageDelay < 0.0 && damageDelay != -1.0)) {
      throw new IllegalArgumentException("无效前摇判伤时间");
    }
    if (!Double.isFinite(attackInterval) || (attackInterval < 0.0 && attackInterval != -1.0)) {
      throw new IllegalArgumentException("无效攻击间隔");
    }
    final List copy =
        (List) List.copyOf((Collection<? extends SoundEventWindow>) (Collection) sounds);
    this.duration = duration;
    this.blendIn = blendIn;
    this.blendOut = blendOut;
    this.recoveryStart = recoveryStart;
    this.restartStart = restartStart;
    this.damageDelay = damageDelay;
    this.attackInterval = attackInterval;
    this.sounds = (List<SoundEventWindow>) copy;
  }
}

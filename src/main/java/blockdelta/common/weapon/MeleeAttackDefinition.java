//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record MeleeAttackDefinition(
    int stage,
    double damage,
    double reach,
    double radius,
    double width,
    double height,
    double castTime,
    double backswingTime,
    double duration) {
  public double width() {
    return this.width;
  }

  public double castTime() {
    return this.castTime;
  }

  public MeleeAttackDefinition {
    for (final double d :
        new double[] {damage, reach, radius, width, height, castTime, backswingTime, duration}) {
      if (!Double.isFinite(d) || d < 0.0) {
        throw new IllegalArgumentException("无效攻击参数");
      }
    }
    if (stage < 1
        || damage <= 0.0
        || reach <= 0.0
        || width <= 0.0
        || height <= 0.0
        || duration <= 0.0
        || castTime > duration
        || castTime + backswingTime <= 0.0) {
      throw new IllegalArgumentException("无效攻击范围或时序");
    }
  }

  public int stage() {
    return this.stage;
  }

  public double totalTime() {
    return this.castTime + this.backswingTime;
  }

  public double radius() {
    return this.radius;
  }

  public double duration() {
    return this.duration;
  }

  public double reach() {
    return this.reach;
  }

  public double damage() {
    return this.damage;
  }

  public double height() {
    return this.height;
  }

  public double backswingTime() {
    return this.backswingTime;
  }
}

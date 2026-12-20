//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record LocomotionInput(
    double forward,
    double strafe,
    double vertical,
    boolean sprinting,
    boolean crouching,
    boolean swimming,
    boolean onGround,
    boolean prone) {
  public double forward() {
    return this.forward;
  }

  public double strafe() {
    return this.strafe;
  }

  public boolean onGround() {
    return this.onGround;
  }

  public boolean prone() {
    return this.prone;
  }

  public static LocomotionInput neutral() {
    return new LocomotionInput(0.0, 0.0, 0.0, false, false, false, true);
  }

  public boolean sprinting() {
    return this.sprinting;
  }

  public LocomotionInput {
    if (!Double.isFinite(forward) || !Double.isFinite(strafe) || !Double.isFinite(vertical)) {
      throw new IllegalArgumentException("玩家动作速度无效");
    }
  }

  public double vertical() {
    return this.vertical;
  }

  public boolean crouching() {
    return this.crouching;
  }

  public boolean swimming() {
    return this.swimming;
  }

  public double horizontalSpeed() {
    return Math.hypot(this.forward, this.strafe);
  }

  public LocomotionInput(
      final double forward,
      final double strafe,
      final double vertical,
      final boolean sprinting,
      final boolean crouching,
      final boolean swimming,
      final boolean onGround) {
    this(forward, strafe, vertical, sprinting, crouching, swimming, onGround, false);
  }
}

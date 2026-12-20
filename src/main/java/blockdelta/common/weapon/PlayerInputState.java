//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record PlayerInputState(
    Object player,
    int selectedSlot,
    String mainHand,
    String offHand,
    double time,
    boolean inWorld,
    boolean screenOpen,
    boolean usingItem,
    boolean spectator,
    boolean inspectDown,
    double horizontalSpeed,
    boolean sprinting,
    boolean prone,
    boolean swimming,
    double forward,
    double strafe,
    double vertical) {
  public boolean swimming() {
    return this.swimming;
  }

  public double horizontalSpeed() {
    return this.horizontalSpeed;
  }

  public boolean prone() {
    return this.prone;
  }

  public boolean canAnimate() {
    return this.player != null && this.inWorld;
  }

  public static PlayerInputState empty() {
    return new PlayerInputState(null, -1, "", "", 0.0, false, false, false, false, false);
  }

  public double strafe() {
    return this.strafe;
  }

  public boolean inWorld() {
    return this.inWorld;
  }

  public boolean spectator() {
    return this.spectator;
  }

  public Object player() {
    return this.player;
  }

  public double time() {
    return this.time;
  }

  public String offHand() {
    return this.offHand;
  }

  public double vertical() {
    return this.vertical;
  }

  public boolean sprinting() {
    return this.sprinting;
  }

  public PlayerInputState(
      final Object o,
      final int n,
      final String s,
      final String s2,
      final double n2,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final boolean b4,
      final boolean b5) {
    this(o, n, s, s2, n2, b, b2, b3, b4, b5, 0.0, false);
  }

  public PlayerInputState(
      final Object player,
      final int selectedSlot,
      final String mainHand,
      final String offHand,
      final double time,
      final boolean inWorld,
      final boolean screenOpen,
      final boolean usingItem,
      final boolean spectator,
      final boolean inspectDown,
      final double n,
      final boolean sprinting) {
    this(
        player,
        selectedSlot,
        mainHand,
        offHand,
        time,
        inWorld,
        screenOpen,
        usingItem,
        spectator,
        inspectDown,
        n,
        sprinting,
        false,
        false,
        n,
        0.0,
        0.0);
  }

  public double forward() {
    return this.forward;
  }

  public boolean inspectDown() {
    return this.inspectDown;
  }

  public String mainHand() {
    return this.mainHand;
  }

  public int selectedSlot() {
    return this.selectedSlot;
  }

  public boolean usingItem() {
    return this.usingItem;
  }

  public boolean screenOpen() {
    return this.screenOpen;
  }
}

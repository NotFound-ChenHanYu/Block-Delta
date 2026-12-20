//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public final class DrawnWeaponState {
  private boolean drawn;
  private long requestId;
  private long lastRequestId;
  private double scheduledDrawTime;
  private static final long NO_REQUEST_ID = -1L;

  public String form() {
    return this.drawn ? "drawn" : "sheathed";
  }

  public void cancelScheduledDraw() {
    this.scheduledDrawTime = Double.POSITIVE_INFINITY;
  }

  public boolean update(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效黑伤状态时钟");
    }
    if (!this.drawn && d + 1.0E-9 >= this.scheduledDrawTime) {
      this.drawn = true;
      this.scheduledDrawTime = Double.POSITIVE_INFINITY;
      ++this.requestId;
      return true;
    }
    return false;
  }

  public void setDrawn(final boolean drawn) {
    this.cancelScheduledDraw();
    if (this.drawn != drawn) {
      this.drawn = drawn;
      ++this.requestId;
    }
  }

  public DrawnWeaponState(final boolean drawn) {
    this.lastRequestId = NO_REQUEST_ID;
    this.scheduledDrawTime = Double.POSITIVE_INFINITY;
    this.drawn = drawn;
  }

  public long revision() {
    return this.requestId;
  }

  public void scheduleDrawFromAttack(
      final int n, final long lastRequestId, final double d, final double d2) {
    if (n >= 1
        && n <= 3
        && lastRequestId >= 0L
        && lastRequestId > this.lastRequestId
        && Double.isFinite(d)
        && Double.isFinite(d2)
        && d2 >= 0.0) {
      this.lastRequestId = lastRequestId;
      this.scheduledDrawTime = ((!this.drawn && n == 3) ? (d + d2) : Double.POSITIVE_INFINITY);
      return;
    }
    throw new IllegalArgumentException("无效黑伤攻击状态");
  }
}

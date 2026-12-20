//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

public final class LowFpsWarningGate {
  private Object connectionIdentity;
  private double activeSinceSeconds;
  private double lowFpsSinceSeconds;
  private boolean warningShown;
  private static final int LOW_FPS_THRESHOLD = 60;

  public LowFpsWarningGate() {
    this.activeSinceSeconds = Double.NaN;
    this.lowFpsSinceSeconds = Double.NaN;
  }

  public boolean update(
      final Object activeInputIdentity,
      final boolean b,
      final boolean b2,
      final int n,
      final double n2) {
    if (this.connectionIdentity != activeInputIdentity) {
      this.connectionIdentity = activeInputIdentity;
      this.activeSinceSeconds = Double.NaN;
      this.lowFpsSinceSeconds = Double.NaN;
      this.warningShown = false;
    }
    if (activeInputIdentity == null || this.warningShown) {
      return false;
    }
    if (b && Double.isNaN(this.activeSinceSeconds)) {
      this.activeSinceSeconds = n2;
    }
    if (b
        && b2
        && n > 0
        && n < blockdelta.client.LowFpsWarningGate.LOW_FPS_THRESHOLD
        && !Double.isNaN(this.activeSinceSeconds)
        && n2 - this.activeSinceSeconds >= 5.0) {
      if (Double.isNaN(this.lowFpsSinceSeconds)) {
        this.lowFpsSinceSeconds = n2;
      }
      return n2 - this.lowFpsSinceSeconds >= 3.0 && (this.warningShown = true);
    }
    this.lowFpsSinceSeconds = Double.NaN;
    return false;
  }
}

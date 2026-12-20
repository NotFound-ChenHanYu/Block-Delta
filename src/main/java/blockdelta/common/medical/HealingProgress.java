//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

public record HealingProgress(double progress, double remainingSeconds, double totalSeconds) {
  public double remainingSeconds() {
    return this.remainingSeconds;
  }

  public double totalSeconds() {
    return this.totalSeconds;
  }

  public double progress() {
    return this.progress;
  }
}

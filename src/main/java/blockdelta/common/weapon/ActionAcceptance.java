//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record ActionAcceptance(boolean accepted, double retryAfter) {
  public double retryAfter() {
    return this.retryAfter;
  }

  public boolean accepted() {
    return this.accepted;
  }
}

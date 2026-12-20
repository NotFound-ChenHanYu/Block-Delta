//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record TimeRange(double start, double end) {
  public double end() {
    return this.end;
  }

  public double start() {
    return this.start;
  }
}

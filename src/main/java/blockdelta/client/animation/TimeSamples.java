//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record TimeSamples(double rate, double[] times) {
  public double[] times() {
    return this.times;
  }

  public double rate() {
    return this.rate;
  }
}

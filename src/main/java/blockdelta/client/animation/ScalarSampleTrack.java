//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record ScalarSampleTrack(float rate, int frames, float[] values) {
  public int frames() {
    return this.frames;
  }

  public float[] values() {
    return this.values;
  }

  public float rate() {
    return this.rate;
  }
}

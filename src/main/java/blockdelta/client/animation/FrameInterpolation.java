//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record FrameInterpolation(int from, int to, float alpha) {
  public int to() {
    return this.to;
  }

  public float alpha() {
    return this.alpha;
  }

  public int from() {
    return this.from;
  }
}

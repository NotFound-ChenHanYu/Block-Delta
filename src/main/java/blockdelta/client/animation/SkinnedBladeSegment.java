//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record SkinnedBladeSegment(SkinnedPoint base, SkinnedPoint tip) {
  public SkinnedPoint tip() {
    return this.tip;
  }

  public SkinnedPoint base() {
    return this.base;
  }
}

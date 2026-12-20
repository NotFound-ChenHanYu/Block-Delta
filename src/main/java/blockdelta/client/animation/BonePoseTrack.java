//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record BonePoseTrack(float rate, int frames, BoneTransform[] poses) {
  public int frames() {
    return this.frames;
  }

  public BoneTransform[] poses() {
    return this.poses;
  }

  public float rate() {
    return this.rate;
  }
}

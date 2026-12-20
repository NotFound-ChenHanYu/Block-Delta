//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record CameraPoseTrack(float rate, CameraPose[] poses) {
  public CameraPose[] poses() {
    return this.poses;
  }

  public float rate() {
    return this.rate;
  }
}

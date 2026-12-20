//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record AnimationSnapshot(
    String clip,
    double time,
    long serial,
    ClipTransition transition,
    float blendIn,
    float blendOut,
    FirstPersonHandPose idlePose,
    CameraPose idleCamera) {
  public ClipTransition transition() {
    return this.transition;
  }

  public float blendOut() {
    return this.blendOut;
  }

  public AnimationSnapshot(
      final String clip,
      final double time,
      final long serial,
      final ClipTransition transition,
      final float blendIn,
      final float blendOut,
      final FirstPersonHandPose idlePose) {
    this(clip, time, serial, transition, blendIn, blendOut, idlePose, null);
  }

  public AnimationSnapshot(
      final String s,
      final double n,
      final long n2,
      final ClipTransition clipTransition,
      final float n3,
      final float n4) {
    this(s, n, n2, clipTransition, n3, n4, null);
  }

  public long serial() {
    return this.serial;
  }

  public CameraPose idleCamera() {
    return this.idleCamera;
  }

  public double time() {
    return this.time;
  }

  public String clip() {
    return this.clip;
  }

  public float blendIn() {
    return this.blendIn;
  }

  public FirstPersonHandPose idlePose() {
    return this.idlePose;
  }
}

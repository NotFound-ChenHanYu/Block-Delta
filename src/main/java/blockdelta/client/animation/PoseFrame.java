//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record PoseFrame(float[] poses, Matrix4f rightHand, Matrix4f leftHand) {
  public float[] poses() {
    return this.poses;
  }

  public Matrix4f leftHand() {
    return this.leftHand;
  }

  public Matrix4f weaponMountTransform(final PlayerPose playerPose, final boolean b) {
    final Matrix4f matrix4f = b ? this.leftHand : this.rightHand;
    if (matrix4f == null) {
      return null;
    }
    return (((new Matrix4f((Matrix4fc) matrix4f))
                .mul(
                    (Matrix4fc)
                        (((new Matrix4f((Matrix4fc) ReflectivePlayerPoseAdapter.matrix))
                                    .mul(
                                        (Matrix4fc)
                                            ((playerPose)
                                                    .limbTransform(
                                                        b
                                                            ? LimbBone.LEFT_FOREARM
                                                            : LimbBone.RIGHT_FOREARM))
                                                .toMatrix()))
                                .translate(0.0f, 0.375f, 0.0f))
                            .invert()))
            .mul((Matrix4fc) ReflectivePlayerPoseAdapter.matrix))
        .mul((Matrix4fc) (playerPose).weaponTransform());
  }

  public Matrix4f rightHand() {
    return this.rightHand;
  }
}

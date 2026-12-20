//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record FirstPersonHandPose(
    Matrix4f knife,
    Matrix4f rightWrist,
    Matrix4f leftWrist,
    Matrix4f rightForearm,
    Matrix4f leftForearm) {
  public Matrix4f leftForearm() {
    return new Matrix4f((Matrix4fc) this.leftForearm);
  }

  public Matrix4f rightForearm() {
    return new Matrix4f((Matrix4fc) this.rightForearm);
  }

  public Matrix4f leftWrist() {
    return new Matrix4f((Matrix4fc) this.leftWrist);
  }

  public Matrix4f rightWrist() {
    return new Matrix4f((Matrix4fc) this.rightWrist);
  }

  public FirstPersonHandPose {
    knife = new Matrix4f((Matrix4fc) knife);
    rightWrist = new Matrix4f((Matrix4fc) rightWrist);
    leftWrist = new Matrix4f((Matrix4fc) leftWrist);
    rightForearm = new Matrix4f((Matrix4fc) rightForearm);
    leftForearm = new Matrix4f((Matrix4fc) leftForearm);
  }

  public Matrix4f knife() {
    return new Matrix4f((Matrix4fc) this.knife);
  }
}

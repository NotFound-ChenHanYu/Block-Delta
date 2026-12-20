//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;

public record ArmMatrices(Matrix4f wrist, Matrix4f forearm) {
  public Matrix4f forearm() {
    return this.forearm;
  }

  public Matrix4f wrist() {
    return this.wrist;
  }
}

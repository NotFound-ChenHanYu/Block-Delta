//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record SkinnedPoint(Vector3f position, int[] joints, float[] weights) {
  public Vector3f position() {
    return this.position;
  }

  public float[] weights() {
    return this.weights;
  }

  public Vector3f skin(final Matrix4f[] array) {
    final Vector3f vector3f = new Vector3f();
    final Vector3f vector3f2 = new Vector3f();
    for (int i = 0; i < 4; ++i) {
      if (this.weights[i] > 0.0f) {
        (vector3f)
            .fma(
                this.weights[i],
                (Vector3fc)
                    (array[this.joints[i]])
                        .transformPosition((Vector3fc) this.position, vector3f2));
      }
    }
    return vector3f;
  }

  public int[] joints() {
    return this.joints;
  }
}

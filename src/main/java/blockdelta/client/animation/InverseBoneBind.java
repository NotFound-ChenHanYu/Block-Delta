//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;

public record InverseBoneBind(Matrix4f inverse, float length) {
  public float length() {
    return this.length;
  }

  public Matrix4f inverse() {
    return this.inverse;
  }
}

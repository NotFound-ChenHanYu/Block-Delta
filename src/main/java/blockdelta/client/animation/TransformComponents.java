//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record TransformComponents(Vector3f translation, Quaternionf rotation, Vector3f scale) {
  public Vector3f translation() {
    return new Vector3f((Vector3fc) this.translation);
  }

  public TransformComponents {
    translation = new Vector3f((Vector3fc) translation);
    rotation = new Quaternionf((Quaternionfc) rotation).normalize();
    scale = new Vector3f((Vector3fc) scale);
    if (!translation.isFinite()
        || !scale.isFinite()
        || !Float.isFinite(rotation.x)
        || !Float.isFinite(rotation.y)
        || !Float.isFinite(rotation.z)
        || !Float.isFinite(rotation.w)) {
      throw new IllegalArgumentException("玩家姿态无效");
    }
  }

  public Vector3f scale() {
    return new Vector3f((Vector3fc) this.scale);
  }

  public Matrix4f toMatrix() {
    return new Matrix4f()
        .translationRotateScale(
            (Vector3fc) new Vector3f((Vector3fc) this.translation).div(16.0f),
            (Quaternionfc) this.rotation,
            (Vector3fc) this.scale);
  }

  public Quaternionf rotation() {
    return new Quaternionf((Quaternionfc) this.rotation);
  }
}

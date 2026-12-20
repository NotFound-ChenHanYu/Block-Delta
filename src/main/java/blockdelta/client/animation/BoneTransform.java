//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record BoneTransform(Vector3f position, Quaternionf rotation, Vector3f scale) {
  public BoneTransform interpolate(final BoneTransform boneTransform, final float n) {
    return new BoneTransform(
        new Vector3f((Vector3fc) this.position).lerp((Vector3fc) boneTransform.position, n),
        new Quaternionf((Quaternionfc) this.rotation)
            .slerp((Quaternionfc) boneTransform.rotation, n)
            .normalize(),
        new Vector3f((Vector3fc) this.scale).lerp((Vector3fc) boneTransform.scale, n));
  }

  public Matrix4f toMatrix() {
    return new Matrix4f()
        .translationRotateScale(
            (Vector3fc) this.position, (Quaternionfc) this.rotation, (Vector3fc) this.scale);
  }
}

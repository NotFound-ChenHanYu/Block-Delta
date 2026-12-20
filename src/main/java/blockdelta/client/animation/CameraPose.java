//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record CameraPose(Vector3f position, Quaternionf rotation) {
  public Vector3f position() {
    return new Vector3f((Vector3fc) this.position);
  }

  public CameraPose {
    position = new Vector3f((Vector3fc) position);
    rotation = new Quaternionf((Quaternionfc) rotation);
  }

  public static CameraPose copy() {
    return new CameraPose(new Vector3f(), new Quaternionf());
  }

  public CameraPose interpolate(final CameraPose cameraPose, final float f) {
    if (Float.isFinite(f) && f >= 0.0f && f <= 1.0f) {
      return new CameraPose(
          (this.position()).lerp((Vector3fc) (cameraPose).position, f),
          (this.rotation()).slerp((Quaternionfc) (cameraPose).rotation, f));
    }
    throw new IllegalArgumentException("相机混合权重越界");
  }

  public Quaternionf rotation() {
    return new Quaternionf((Quaternionfc) this.rotation);
  }
}

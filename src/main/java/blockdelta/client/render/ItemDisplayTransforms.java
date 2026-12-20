//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ItemDisplayTransforms {
  private static final float TRANSFORM_TOLERANCE_UPPER = 0.10378361f;
  private static final float TRANSFORM_TOLERANCE_LOWER = 0.10378351f;

  public static Matrix4f applyDisplayTransform(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final boolean b,
      final boolean b2,
      final float f,
      final float f2,
      final float f3) {
    if (!Float.isFinite(f) || f <= 0.0f || f > 0.3f) {
      throw new IllegalArgumentException("无效手掌长度");
    }
    if (!Float.isFinite(f2) || f2 <= 0.0f || f2 > 2.0f || !Float.isFinite(f3)) {
      throw new IllegalArgumentException("无效手臂显示参数");
    }
    final Vector3f translation = (matrix4f).getTranslation(new Vector3f());
    final Vector3f translation2 = (matrix4f2).getTranslation(new Vector3f());
    final float distance = (translation).distance((Vector3fc) translation2);
    if (distance < 1.0E-4f) {
      throw new IllegalArgumentException("无效前臂长度");
    }
    final Vector3f normalize =
        ((new Vector3f((Vector3fc) translation)).sub((Vector3fc) translation2)).normalize();
    final Vector3f transformDirection;
    final Vector3f vector3f =
        transformDirection = (matrix4f).transformDirection(0.0f, 0.0f, 1.0f, new Vector3f());
    (vector3f)
        .sub(
            (Vector3fc)
                (new Vector3f((Vector3fc) normalize)).mul((vector3f).dot((Vector3fc) normalize)));
    if ((vector3f).lengthSquared() < 1.0E-10f) {
      ((vector3f).set((Vector3fc) (matrix4f).transformDirection(1.0f, 0.0f, 0.0f, new Vector3f())))
          .cross((Vector3fc) normalize);
    }
    (vector3f).normalize();
    final Vector3f normalize2 =
        ((new Vector3f((Vector3fc) normalize)).cross((Vector3fc) vector3f)).normalize();
    (((vector3f).set((Vector3fc) normalize2)).cross((Vector3fc) normalize)).normalize();
    final Matrix4f m22 =
        (((((((((new Matrix4f()).m00((normalize2).x)).m01((normalize2).y)).m02((normalize2).z))
                                .m10((normalize).x))
                            .m11((normalize).y))
                        .m12((normalize).z))
                    .m20((vector3f).x))
                .m21((vector3f).y))
            .m22((vector3f).z);
    final float n = (distance + f) / 0.75f;
    final float n2 = b ? -1.0f : 1.0f;
    final float n3 = -n2 * 0.1f;
    final Vector3f add =
        ((new Vector3f(n2 * (b2 ? 0.5f : 1.0f) / 16.0f, -0.125f + distance / n, 0.0f)).rotateZ(n3))
            .add(n2 * 5.0f / 16.0f, f3, 0.0f);
    return ((((((new Matrix4f()).translation((Vector3fc) translation)).mul((Matrix4fc) m22))
                    .scale(f2, 1.0f, f2))
                .rotateZ(-n3))
            .scale(n))
        .translate(-(add).x, -(add).y, -(add).z);
  }

  public static Matrix4f applyScaledTransform(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final boolean b,
      final boolean b2,
      final float n) {
    return applyDisplayTransform(matrix4f, matrix4f2, b, b2, n, 1.0f, 0.125f);
  }

  public static Matrix4f applyHandTransform(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final boolean b,
      final boolean b2,
      final boolean b3) {
    return applyScaledTransform(matrix4f, matrix4f2, b2, b3, b ? 0.10378361f : 0.10378351f);
  }

  private ItemDisplayTransforms() {}
}

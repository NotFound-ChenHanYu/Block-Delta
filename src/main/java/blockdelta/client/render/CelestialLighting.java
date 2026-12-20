//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.config.RenderQuality;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public record CelestialLighting(
    float sunX, float sunY, float sunZ, float moonX, float moonY, float moonZ) {
  public static final CelestialLighting celestialLighting;

  public float sunX() {
    return this.sunX;
  }

  private static float clampUnit(final float n) {
    final float max = Math.max(0.0f, Math.min(1.0f, (n + 0.05f) / 0.17f));
    return max * max * (3.0f - 2.0f * max);
  }

  public float moonZ() {
    return this.moonZ;
  }

  static {
    celestialLighting = new CelestialLighting(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
  }

  public Matrix4f materialTransform(final MaterialAnimationState materialAnimationState) {
    return ((((((((new Matrix4f()).set((materialAnimationState).transformValues())).m21(this.sunX))
                            .m22(this.sunY))
                        .m23(this.sunZ))
                    .m30(this.moonX))
                .m31(this.moonY))
            .m32(this.moonZ))
        .m33(2.0f + (RenderQuality.current()).meshDetailScale());
  }

  public float sunZ() {
    return this.sunZ;
  }

  public static CelestialLighting fromSkyAngles(final float f, final float f2, final float n) {
    if (Float.isFinite(f) && Float.isFinite(f2) && Float.isFinite(n)) {
      final float n2 = 1.0f - Math.max(0.0f, Math.min(1.0f, n));
      final float n3 = (float) Math.cos(f);
      final float n4 = (float) Math.cos(f2);
      final float n5 = clampUnit(n3) * n2;
      final float n6 = clampUnit(n4) * n2 * 0.45f;
      return new CelestialLighting(
          -(float) Math.sin(f) * n5, n3 * n5, 0.0f, -(float) Math.sin(f2) * n6, n4 * n6, 0.0f);
    }
    return CelestialLighting.celestialLighting;
  }

  public float sunY() {
    return this.sunY;
  }

  public float moonX() {
    return this.moonX;
  }

  public float moonY() {
    return this.moonY;
  }

  public CelestialLighting transform(final Matrix3fc matrix3fc) {
    final Vector3f transform = (matrix3fc).transform(new Vector3f(this.sunX, this.sunY, this.sunZ));
    final Vector3f transform2 =
        (matrix3fc).transform(new Vector3f(this.moonX, this.moonY, this.moonZ));
    return new CelestialLighting(
        (transform).x,
        (transform).y,
        (transform).z,
        (transform2).x,
        (transform2).y,
        (transform2).z);
  }
}

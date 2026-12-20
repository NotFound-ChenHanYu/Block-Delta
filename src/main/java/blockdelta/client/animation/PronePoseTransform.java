//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public final class PronePoseTransform {
  private PronePoseTransform() {}

  public static TransformComponents applyProneRotation(
      final TransformComponents transformComponents, final float f, final float f2) {
    if (Float.isFinite(f) && Float.isFinite(f2)) {
      final float n = 0.017453292f;
      return new TransformComponents(
          (transformComponents).translation(),
          (((new Quaternionf()).rotationYXZ(f * n, f2 * n, 0.0f))
                  .mul((Quaternionfc) (transformComponents).rotation()))
              .normalize(),
          (transformComponents).scale());
    }
    throw new IllegalArgumentException("玩家视角无效");
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.config.RenderQuality;

public record MaterialAnimationState(
    float time,
    float energy,
    float scan,
    float sparkle,
    float discharge,
    float screenEnergy,
    float screenProgress,
    float screenIntensity,
    float energyWidth) {
  public MaterialAnimationState {
    final float[] array = {
      time,
      energy,
      scan,
      sparkle,
      discharge,
      screenEnergy,
      screenProgress,
      screenIntensity,
      energyWidth
    };
    for (int length = array.length, i = 0; i < length; ++i) {
      if (!Float.isFinite(array[i])) {
        throw new IllegalArgumentException("材质帧参数必须有限");
      }
    }
  }

  public float[] effectUniformValues() {
    return this.uniformValues(3);
  }

  public float[] transformValues() {
    return this.uniformValues(1);
  }

  private float[] uniformValues(final int n) {
    return new float[] {
      this.time,
      this.energy,
      this.scan,
      this.sparkle,
      this.discharge,
      this.screenEnergy,
      this.screenProgress,
      this.screenIntensity,
      this.energyWidth,
      0.0f,
      1.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      n + RenderQuality.current().meshDetailScale()
    };
  }
}

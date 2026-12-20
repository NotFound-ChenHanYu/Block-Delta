//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

public final class MaterialEffectTint {
  private final int argbColor;
  private final float alpha;
  private final float bandWidth;
  private final float intensity;
  private final float bandCenter;
  private final int rgbColor;

  public boolean active() {
    return MaterialEffectRenderer.colorByte(this.alpha + this.intensity) != 0;
  }

  public int colorAt(final float n, final float n2) {
    if (this.intensity == 0.0f) {
      return this.argbColor;
    }
    final float smoothUnit =
        MaterialEffectRenderer.smoothUnit(1.0f - Math.abs(n2 - this.bandCenter) / this.bandWidth);
    return MaterialEffectRenderer.colorByte(
                this.alpha + this.intensity * smoothUnit * smoothUnit * (3.0f - 2.0f * smoothUnit))
            << 24
        | this.rgbColor;
  }

  public MaterialEffectTint(
      final int rgbColor,
      final float alpha,
      final float intensity,
      final float bandCenter,
      final float bandWidth) {
    this.rgbColor = rgbColor;
    this.alpha = alpha;
    this.intensity = intensity;
    this.bandCenter = bandCenter;
    this.bandWidth = bandWidth;
    this.argbColor = (MaterialEffectRenderer.colorByte(alpha) << 24 | rgbColor);
  }
}

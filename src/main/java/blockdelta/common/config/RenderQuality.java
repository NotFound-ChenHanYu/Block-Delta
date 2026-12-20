//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

public enum RenderQuality {
  VERY_LOW(0, false),
  LOW(0, false),
  MEDIUM(4, true),
  HIGH(8, true),
  VERY_HIGH(12, true);

  private final int level;
  private final boolean usesMaterialEffects;

  public float meshDetailScale() {
    return ((RenderQuality.VERY_HIGH).ordinal() - this.ordinal()) / 16.0f;
  }

  public boolean usesMaterialEffects() {
    return this.usesMaterialEffects;
  }

  private RenderQuality(final int level, final boolean usesMaterialEffects) {
    this.level = level;
    this.usesMaterialEffects = usesMaterialEffects;
  }

  public int level() {
    return this.level;
  }

  public static RenderQuality current() {
    return (ConfigurationStore.currentConfiguration).renderQuality();
  }

  public boolean usesDynamicTextures() {
    return this == RenderQuality.HIGH || this == RenderQuality.VERY_HIGH;
  }
}

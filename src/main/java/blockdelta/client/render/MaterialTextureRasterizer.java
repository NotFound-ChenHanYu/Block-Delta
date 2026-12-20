//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.model.TexturePixels;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class MaterialTextureRasterizer {
  private final TexturePixels circuitTexture;
  private final TexturePixels screenPrimaryTexture;
  private final TexturePixels energyPatternTexture;
  private final ColorRgba primaryEffectColor;
  private final float[] effectParameters;
  private final float alphaCutout;
  private final TexturePixels flowPatternTexture;
  private final float primaryEffectParameter;
  private final boolean hasBaseTexture;
  private final TexturePixels noisePatternTexture;
  private final float secondaryEffectParameter;
  private final float detailEffectParameter;
  private final int maskChannel;
  private final ColorRgba[] colorRgbas;
  private final int colorMaskChannel;
  private final ColorRgba secondaryEffectColor;
  private final TexturePixels specialMaskTexture;
  private final float depthEffectParameter;
  private final TexturePixels screenSecondaryTexture;
  private final TexturePixels bladeTexture;
  private final MaterialEffect effect;
  private final TexturePixels baseTexture;
  private final int emissiveMaskChannel;
  private final TexturePixels spaceTexture;

  private int shadeHologram(final float n, final float n2, final float n3) {
    final float srgbToLinear =
        MaterialEffectRenderer.srgbToLinear(
            (this.specialMaskTexture)
                .sample(
                    n * MaterialEffectRenderer.clampUnit(this.effectParameters[5])
                        + this.effectParameters[3],
                    n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[5])
                        + this.effectParameters[4]));
    final float b =
        MaterialEffectRenderer.srgbToLinear((this.energyPatternTexture).sample(n, n2))
            * MaterialEffectRenderer.smoothUnit(this.effectParameters[6]);
    return MaterialEffectRenderer.blendColors(
        n3 * Math.max(srgbToLinear, b),
        this.colorRgbas[1],
        (this.colorRgbas[1]).w()
            * MaterialEffectRenderer.smoothUnit(this.effectParameters[8])
            * srgbToLinear,
        this.colorRgbas[0],
        (this.colorRgbas[0]).w() * b * 0.3f);
  }

  private int shadePearl(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(n, 1);
    if (normalizedChannel <= 0.0f) {
      return 0;
    }
    return MaterialEffectRenderer.blendColors(
        n4 * normalizedChannel,
        this.colorRgbas[0],
        (0.32f
                + ((this.energyPatternTexture).isPixels()
                        ? MaterialEffectRenderer.normalizedChannel(
                            (this.energyPatternTexture)
                                .sample(
                                    n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[1]),
                                    n3
                                        * MaterialEffectRenderer.clampUnit(
                                            this.effectParameters[1])),
                            0)
                        : 0.0f)
                    * 0.32f)
            * MaterialEffectRenderer.smoothUnit(this.effectParameters[13]),
        MaterialEffectRenderer.WHITE_COLOR,
        0.022f);
  }

  private int shadeGem(final int n, final float n2, final float n3, final float n4) {
    final float interpolateScalar =
        MaterialEffectRenderer.interpolateScalar(
            this.primaryEffectParameter,
            this.secondaryEffectParameter,
            MaterialEffectRenderer.normalizedChannel(n, this.maskChannel));
    if (interpolateScalar > 0.0f && (this.energyPatternTexture).isPixels()) {
      final int sample =
          (this.energyPatternTexture)
              .sample(n2 * this.detailEffectParameter, n3 * this.detailEffectParameter);
      final float srgbToLinear = MaterialEffectRenderer.srgbToLinear(sample);
      final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(sample, 0);
      return MaterialEffectRenderer.blendColors(
          n4 * interpolateScalar,
          this.primaryEffectColor,
          0.5f + srgbToLinear * 1.5f,
          this.secondaryEffectColor,
          normalizedChannel * normalizedChannel * this.depthEffectParameter);
    }
    return 0;
  }

  private int shadeIridescent(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(n, 0);
    final float max =
        Math.max(
            MaterialEffectRenderer.normalizedChannel(n, 2),
            MaterialEffectRenderer.normalizedChannel(n, 3));
    final float max2 = Math.max(normalizedChannel, max);
    if (max2 <= 0.0f) {
      return 0;
    }
    return MaterialEffectRenderer.blendColors(
        n4 * max2,
        (normalizedChannel >= max) ? this.colorRgbas[2] : this.colorRgbas[0],
        0.28f
            + ((this.energyPatternTexture).isPixels()
                    ? MaterialEffectRenderer.normalizedChannel(
                        (this.energyPatternTexture)
                            .sample(
                                n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[16]),
                                n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[16])),
                        2)
                    : 0.0f)
                * 0.22f,
        this.colorRgbas[3],
        0.19f
            * MaterialEffectRenderer.positiveRatio(
                this.effectParameters[9], this.effectParameters[10]));
  }

  private int shadeBlood(final int n, final float n2, final float n3, final float n4) {
    final float a =
        (this.energyPatternTexture).isPixels()
            ? MaterialEffectRenderer.normalizedChannel(n, this.colorMaskChannel)
            : 0.0f;
    final float normalizedChannel =
        MaterialEffectRenderer.normalizedChannel(n, this.emissiveMaskChannel);
    final float max = Math.max(a, normalizedChannel);
    if (max <= 0.0f) {
      return 0;
    }
    final int sample =
        (this.flowPatternTexture)
            .sample(
                n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[14]),
                n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[14]));
    final float n5 =
        (this.flowPatternTexture).isPixels()
            ? (Math.min(2.0f, Math.abs(this.effectParameters[9])) * 0.025f)
            : 0.0f;
    final float n6 =
        n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[3])
            + n5 * (2.0f * MaterialEffectRenderer.normalizedChannel(sample, 0) - 1.0f);
    final float n7 =
        n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[3])
            + n5 * (2.0f * MaterialEffectRenderer.normalizedChannel(sample, 1) - 1.0f);
    float n8 =
        MaterialEffectRenderer.normalizedChannel(
            (this.energyPatternTexture)
                .sample(
                    n6 * MaterialEffectRenderer.clampUnit(this.effectParameters[13]),
                    n7 * MaterialEffectRenderer.clampUnit(this.effectParameters[13])),
            0);
    if ((this.noisePatternTexture).isPixels()) {
      n8 =
          MaterialEffectRenderer.smoothStep(
              n8,
              MaterialEffectRenderer.normalizedChannel(
                  (this.noisePatternTexture)
                      .sample(
                          n6 * MaterialEffectRenderer.clampUnit(this.effectParameters[16]),
                          n7 * MaterialEffectRenderer.clampUnit(this.effectParameters[16])),
                  0),
              MaterialEffectRenderer.smoothUnit(this.effectParameters[15]));
    }
    final float smoothUnit =
        MaterialEffectRenderer.smoothUnit(
            (n8 * this.effectParameters[4] - this.effectParameters[21])
                / Math.max(1.0E-4f, this.effectParameters[11] - this.effectParameters[21]));
    final float n9 = a / max;
    final float n10 =
        normalizedChannel
            / max
            * MaterialEffectRenderer.positiveRatio(this.effectParameters[23], 0.35f);
    return MaterialEffectRenderer.packColor(
        n4 * max,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).x(), (this.colorRgbas[1]).x(), smoothUnit)
                * n9
            + (this.colorRgbas[2]).x() * n10,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).y(), (this.colorRgbas[1]).y(), smoothUnit)
                * n9
            + (this.colorRgbas[2]).y() * n10,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).z(), (this.colorRgbas[1]).z(), smoothUnit)
                * n9
            + (this.colorRgbas[2]).z() * n10);
  }

  public int shadePixel(final int n, final float n2, final float n3) {
    final float n4 =
        this.hasBaseTexture
            ? MaterialEffectRenderer.normalizedChannel((this.baseTexture).wrapCoordinate(n), 3)
            : 1.0f;
    if (n4 <= 0.0f || n4 < this.alphaCutout) {
      return 0;
    }
    if (this.effect == MaterialEffect.SCREEN) {
      return this.shadeScreen(n2, n3);
    }
    if (!(this.specialMaskTexture).isPixels()) {
      return 0;
    }
    final int wrapCoordinate = (this.specialMaskTexture).wrapCoordinate(n);
    return switch (this.effect) {
      case BLOOD -> this.shadeBlood(wrapCoordinate, n2, n3, n4);
      case VOLUME -> this.shadeVolume(wrapCoordinate, n2, n3, n4);
      case STARFIELD -> this.shadeStarfield(wrapCoordinate, n2, n3, n4);
      case ELEGY -> this.shadeElegy(wrapCoordinate, n2, n3, n4);
      case IRIDESCENT -> this.shadeIridescent(wrapCoordinate, n2, n3, n4);
      default -> 0;
      case HOLOGRAM -> this.shadeHologram(n2, n3, n4);
      case ENERGY ->
          this.shadeEnergy(wrapCoordinate, (this.energyPatternTexture).wrapCoordinate(n), n4);
      case PEARL -> this.shadePearl(wrapCoordinate, n2, n3, n4);
      case JADE ->
          this.shadeJade((this.bladeTexture).wrapCoordinate(n), wrapCoordinate, n2, n3, n4);
      case OCEAN -> this.shadeOcean(wrapCoordinate, n2, n3, n4);
      case GEM -> this.shadeGem(wrapCoordinate, n2, n3, n4);
    };
  }

  private int shadeElegy(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(n, 0);
    if (normalizedChannel <= 0.0f || !(this.energyPatternTexture).isPixels()) {
      return 0;
    }
    return MaterialEffectRenderer.blendColors(
        n4 * normalizedChannel,
        this.colorRgbas[0],
        (this.colorRgbas[0]).w()
            * (0.2f
                + MaterialEffectRenderer.normalizedChannel(
                        (this.energyPatternTexture)
                            .sample(
                                n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[2]),
                                n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[2])),
                        0)
                    * 0.8f),
        this.colorRgbas[1],
        (this.colorRgbas[1]).w()
            * MaterialEffectRenderer.normalizedChannel(
                (this.energyPatternTexture)
                    .sample(
                        n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[4]),
                        n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[4])),
                2)
            * 0.2f);
  }

  private int shadeStarfield(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(n, 3);
    if (normalizedChannel > 0.0f && (this.energyPatternTexture).isPixels()) {
      final int sample =
          (this.energyPatternTexture)
              .sample(
                  n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[9]),
                  n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[9]));
      final float n5 =
          1.0f
              + MaterialEffectRenderer.srgbToLinear(sample)
                  * MaterialEffectRenderer.smoothUnit(this.effectParameters[8] * 0.25f);
      return MaterialEffectRenderer.packColor(
          n4 * normalizedChannel,
          MaterialEffectRenderer.luminanceChannel(sample, 0) * n5,
          MaterialEffectRenderer.luminanceChannel(sample, 1) * n5,
          MaterialEffectRenderer.luminanceChannel(sample, 2) * n5);
    }
    return 0;
  }

  private int shadeJade(final int n, final int n2, final float n3, final float n4, final float n5) {
    if (!(this.bladeTexture).isPixels() || !(this.noisePatternTexture).isPixels()) {
      return 0;
    }
    final float n6 =
        MaterialEffectRenderer.interpolateScalar(
                0.08f,
                0.25f,
                MaterialEffectRenderer.luminanceChannel(n, 0)
                    - Math.max(
                        MaterialEffectRenderer.luminanceChannel(n, 1),
                        MaterialEffectRenderer.luminanceChannel(n, 2)))
            * (1.0f - MaterialEffectRenderer.normalizedChannel(n2, 0));
    if (n6 <= 0.0f) {
      return 0;
    }
    final float n7 = n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[3]);
    final float n8 = n4 * MaterialEffectRenderer.clampUnit(this.effectParameters[3]);
    final int sample = (this.flowPatternTexture).sample(n7, n8);
    final float n9 =
        (this.flowPatternTexture).isPixels()
            ? (Math.min(2.0f, Math.abs(this.effectParameters[1])) * 0.025f)
            : 0.0f;
    final float positivePower =
        MaterialEffectRenderer.positivePower(
            MaterialEffectRenderer.smoothUnit(
                (MaterialEffectRenderer.normalizedChannel(
                                (this.noisePatternTexture)
                                    .sample(
                                        n7
                                            + n9
                                                * (2.0f
                                                        * MaterialEffectRenderer.normalizedChannel(
                                                            sample, 0)
                                                    - 1.0f),
                                        n8
                                            + n9
                                                * (2.0f
                                                        * MaterialEffectRenderer.normalizedChannel(
                                                            sample, 1)
                                                    - 1.0f)),
                                0)
                            - 0.5f)
                        * this.effectParameters[7]
                    + 0.5f),
            this.effectParameters[9]);
    final float smoothUnit = MaterialEffectRenderer.smoothUnit(this.effectParameters[6]);
    return MaterialEffectRenderer.packColor(
        n5 * n6,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).x(), (this.colorRgbas[1]).x(), positivePower)
                * smoothUnit
            + (this.colorRgbas[2]).x() * 0.12f,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).y(), (this.colorRgbas[1]).y(), positivePower)
                * smoothUnit
            + (this.colorRgbas[2]).y() * 0.12f,
        MaterialEffectRenderer.smoothStep(
                    (this.colorRgbas[0]).z(), (this.colorRgbas[1]).z(), positivePower)
                * smoothUnit
            + (this.colorRgbas[2]).z() * 0.12f);
  }

  private int shadeScreen(final float n, final float n2) {
    if (!(this.screenPrimaryTexture).isPixels()) {
      return 0;
    }
    final int sample =
        (this.screenPrimaryTexture)
            .sample(n * this.primaryEffectParameter, n2 * this.primaryEffectParameter);
    final float max =
        Math.max(
            MaterialEffectRenderer.normalizedChannel(sample, 0),
            MaterialEffectRenderer.normalizedChannel(sample, 1) * 0.68f);
    final int sample2 =
        (this.screenSecondaryTexture)
            .sample(n * this.secondaryEffectParameter, n2 * this.secondaryEffectParameter);
    final int sample3 =
        (this.circuitTexture)
            .sample(n * this.detailEffectParameter, n2 * this.detailEffectParameter);
    final int sample4 =
        (this.spaceTexture).sample(n * this.detailEffectParameter, n2 * this.detailEffectParameter);
    final float b =
        MaterialEffectRenderer.normalizedChannel(sample3, 0) * 0.4f
            + MaterialEffectRenderer.normalizedChannel(sample3, 1) * 0.3f
            + MaterialEffectRenderer.normalizedChannel(sample3, 2) * 0.2f
            + MaterialEffectRenderer.normalizedChannel(sample3, 3) * 0.1f;
    final float n3 =
        0.25f
            + 2.0f * max
            + 3.0f * b
            + 0.24f
                * (1.0f
                    - MaterialEffectRenderer.interpolateScalar(
                        0.012f,
                        0.026f,
                        Math.abs(
                            (float) Math.hypot(n - 0.5f, n2 - 0.5f) - this.depthEffectParameter)));
    return MaterialEffectRenderer.packColor(
        0.82f + 0.18f * Math.max(max, b),
        (this.primaryEffectColor).x() * n3
            + MaterialEffectRenderer.luminanceChannel(sample2, 0) * 0.65f
            + MaterialEffectRenderer.luminanceChannel(sample4, 0) * 0.2f,
        (this.primaryEffectColor).y() * n3
            + MaterialEffectRenderer.luminanceChannel(sample2, 1) * 0.65f
            + MaterialEffectRenderer.luminanceChannel(sample4, 1) * 0.2f,
        (this.primaryEffectColor).z() * n3
            + MaterialEffectRenderer.luminanceChannel(sample2, 2) * 0.65f
            + MaterialEffectRenderer.luminanceChannel(sample4, 2) * 0.2f);
  }

  private int shadeVolume(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel =
        MaterialEffectRenderer.normalizedChannel(n, (int) this.effectParameters[22]);
    if (normalizedChannel > 0.0f && (this.energyPatternTexture).isPixels()) {
      final float n5 = n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[9]) - 0.5f;
      final float n6 = n3 * MaterialEffectRenderer.clampUnit(this.effectParameters[9]) - 0.5f;
      return MaterialEffectRenderer.blendColors(
          n4 * normalizedChannel,
          this.colorRgbas[2],
          (this.colorRgbas[2]).w()
              * (0.22f
                  + MaterialEffectRenderer.smoothUnit(
                          (MaterialEffectRenderer.normalizedChannel(
                                      (this.energyPatternTexture)
                                          .sample(
                                              this.primaryEffectParameter * n5
                                                  - this.secondaryEffectParameter * n6
                                                  + 0.5f,
                                              this.secondaryEffectParameter * n5
                                                  + this.primaryEffectParameter * n6
                                                  + 0.5f),
                                      2)
                                  - this.effectParameters[11])
                              / Math.max(
                                  1.0E-4f,
                                  Math.abs(this.effectParameters[10] - this.effectParameters[11])))
                      * 0.56f),
          this.colorRgbas[3],
          MaterialEffectRenderer.positiveRatio(this.effectParameters[15], this.effectParameters[19])
              * MaterialEffectRenderer.smoothUnit(
                  MaterialEffectRenderer.smoothStep(
                      this.effectParameters[21],
                      this.effectParameters[20],
                      MaterialEffectRenderer.normalizedChannel(n, 2)))
              * 0.42f);
    }
    return 0;
  }

  public MaterialTextureRasterizer(
      final MaterialProperties materialProperties,
      final MaterialEffect effect,
      final Map<String, BufferedImage> map,
      final int n,
      final int n2) {
    this.effect = effect;
    this.effectParameters = ShaderMaterialUniforms.scalarUniformValues(materialProperties);
    this.colorRgbas = ShaderMaterialUniforms.vectorUniformValues(materialProperties);
    final HashMap<String, TexturePixels> hashMap = new HashMap<>();
    final Iterator<String> iterator = (effect).textureKeys.iterator();
    while (iterator.hasNext()) {
      hashMap.computeIfAbsent(
          MaterialEffectRenderer.patternTexture(materialProperties, effect, iterator.next()),
          path -> TexturePixels.fromImage(map.get(path), n, n2));
    }
    final String baseTexture = MaterialEffectRenderer.baseTexture(materialProperties, effect);
    this.hasBaseTexture = (baseTexture != null);
    this.alphaCutout = (materialProperties).alphaCutout();
    this.baseTexture =
        this.hasBaseTexture
            ? hashMap.computeIfAbsent(
                baseTexture, path -> TexturePixels.fromImage(map.get(path), n, n2))
            : TexturePixels.texturePixels;
    this.specialMaskTexture = this.textureForMaterial(hashMap, materialProperties, "special_mask");
    this.energyPatternTexture =
        this.textureForMaterial(hashMap, materialProperties, "energy_pattern");
    this.flowPatternTexture = this.textureForMaterial(hashMap, materialProperties, "flow_pattern");
    this.noisePatternTexture =
        this.textureForMaterial(hashMap, materialProperties, "noise_pattern");
    this.bladeTexture = this.textureForMaterial(hashMap, materialProperties, "blade");
    this.screenPrimaryTexture = this.textureForMaterial(hashMap, materialProperties, "screen01");
    this.screenSecondaryTexture = this.textureForMaterial(hashMap, materialProperties, "screen02");
    this.circuitTexture = this.textureForMaterial(hashMap, materialProperties, "circuit");
    this.spaceTexture = this.textureForMaterial(hashMap, materialProperties, "space");
    this.maskChannel = (materialProperties).maskChannel();
    this.colorMaskChannel = (materialProperties).colorMaskChannel();
    this.emissiveMaskChannel = (materialProperties).emissiveMaskChannel();
    final float n3 = (float) (this.effectParameters[12] % 1.0f * 6.283185307179586);
    switch (effect) {
      case SCREEN:
        {
          this.primaryEffectColor =
              (materialProperties)
                  .vector("EnergyColor", MaterialEffectRenderer.DEFAULT_PURPLE_ENERGY_COLOR);
          this.secondaryEffectColor = MaterialEffectRenderer.WHITE_COLOR;
          this.primaryEffectParameter =
              MaterialEffectRenderer.clampUnit((materialProperties).scalar("Layer0_Tiling", 1.0f));
          this.secondaryEffectParameter =
              MaterialEffectRenderer.clampUnit((materialProperties).scalar("Layer1_Tiling", 0.1f));
          this.detailEffectParameter =
              MaterialEffectRenderer.clampUnit((materialProperties).scalar("Layer2_Tiling", 0.2f));
          this.depthEffectParameter =
              MaterialEffectRenderer.smoothUnit((materialProperties).scalar("EnergyRadius", 0.28f));
          break;
        }
      case ENERGY:
        {
          this.primaryEffectColor =
              (materialProperties)
                  .vector("EnergyColor", MaterialEffectRenderer.DEFAULT_CYAN_ENERGY_COLOR);
          this.secondaryEffectColor =
              (materialProperties).vector("EmissiveColor", MaterialEffectRenderer.WHITE_COLOR);
          this.primaryEffectParameter =
              Math.max(1.0E-4f, (materialProperties).scalar("EnergyMaskPow_Pattern", 4.0f));
          this.secondaryEffectParameter =
              Math.max(1.0E-4f, (materialProperties).scalar("EnergyMaskPow_Line", 6.0f));
          final float n4 = 0.0f;
          this.depthEffectParameter = n4;
          this.detailEffectParameter = n4;
          break;
        }
      case GEM:
        {
          this.primaryEffectColor =
              (materialProperties).vector("GemColor", MaterialEffectRenderer.DEFAULT_GEM_COLOR);
          this.secondaryEffectColor =
              (materialProperties)
                  .vector("CausticsColor", MaterialEffectRenderer.DEFAULT_CAUSTICS_COLOR);
          this.primaryEffectParameter = (materialProperties).scalar("HeightMaskMin", 0.409259f);
          this.secondaryEffectParameter =
              Math.max(
                  this.primaryEffectParameter + 1.0E-5f,
                  (materialProperties).scalar("HeightMaskMax", 0.507231f));
          this.detailEffectParameter =
              MaterialEffectRenderer.clampUnit((materialProperties).scalar("GemTilling", 5.0f));
          this.depthEffectParameter =
              MaterialEffectRenderer.smoothUnit((materialProperties).scalar("GemDepth", 0.5f));
          break;
        }
      default:
        {
          final ColorRgba white_COLOR = MaterialEffectRenderer.WHITE_COLOR;
          this.secondaryEffectColor = white_COLOR;
          this.primaryEffectColor = white_COLOR;
          this.primaryEffectParameter = (float) Math.cos(n3);
          this.secondaryEffectParameter = (float) Math.sin(n3);
          final float n5 = 0.0f;
          this.depthEffectParameter = n5;
          this.detailEffectParameter = n5;
          break;
        }
    }
  }

  private int shadeOcean(final int n, final float n2, final float n3, final float n4) {
    final float normalizedChannel = MaterialEffectRenderer.normalizedChannel(n, 2);
    final float normalizedChannel2 = MaterialEffectRenderer.normalizedChannel(n, 3);
    final float max = Math.max(normalizedChannel, normalizedChannel2);
    if (max <= 0.0f) {
      return 0;
    }
    return MaterialEffectRenderer.blendColors(
        n4 * max,
        this.colorRgbas[1],
        normalizedChannel
            / max
            * (0.32f
                + 0.2f
                    * ((this.energyPatternTexture).isPixels()
                        ? MaterialEffectRenderer.normalizedChannel(
                            (this.energyPatternTexture)
                                .sample(
                                    n2 * MaterialEffectRenderer.clampUnit(this.effectParameters[8]),
                                    n3
                                        * MaterialEffectRenderer.clampUnit(
                                            this.effectParameters[8])),
                            0)
                        : 0.0f)),
        this.colorRgbas[4],
        normalizedChannel2 / max * 0.35f);
  }

  private int shadeEnergy(final int n, final int n2, final float n3) {
    final float positivePower =
        MaterialEffectRenderer.positivePower(
            MaterialEffectRenderer.normalizedChannel(n2, 3), this.primaryEffectParameter);
    final float positivePower2 =
        MaterialEffectRenderer.positivePower(
            MaterialEffectRenderer.normalizedChannel(n, 0), this.secondaryEffectParameter);
    final float max =
        Math.max(
            MaterialEffectRenderer.normalizedChannel(n, 2),
            MaterialEffectRenderer.normalizedChannel(n, 1) * 0.25f);
    return MaterialEffectRenderer.blendColors(
        n3 * Math.max(Math.max(positivePower, positivePower2), 0.65f * max),
        this.primaryEffectColor,
        0.84f,
        this.secondaryEffectColor,
        max * 0.16f);
  }

  private TexturePixels textureForMaterial(
      final Map<String, TexturePixels> map,
      final MaterialProperties materialProperties,
      final String s) {
    return (this.effect).textureKeys.contains(s)
        ? (map.get(MaterialEffectRenderer.patternTexture(materialProperties, this.effect, s)))
        : TexturePixels.texturePixels;
  }
}

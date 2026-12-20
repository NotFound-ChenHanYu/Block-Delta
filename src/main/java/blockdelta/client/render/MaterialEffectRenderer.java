//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.internal.MaterialEffectSwitchTable;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class MaterialEffectRenderer {
  public static final ColorRgba DEFAULT_PURPLE_ENERGY_COLOR;
  private static final float[] SRGB_TO_LINEAR;
  private static final double TWO_PI = 6.283185307179586;
  public static final ColorRgba DEFAULT_CAUSTICS_COLOR;
  private static final MaterialEffectTint materialEffectTint;
  public static final ColorRgba DEFAULT_GEM_COLOR;
  public static final ColorRgba DEFAULT_CYAN_ENERGY_COLOR;
  public static final ColorRgba WHITE_COLOR;
  private static final int[] LINEAR_TO_SRGB;
  private static final int WHITE_RGB = 16777215;

  public static float clampUnit(final float b) {
    return Math.max(-9.0f, Math.min(9.0f, b));
  }

  public static float positivePower(final float n, final float b) {
    return (float) Math.pow(n, Math.max(1.0E-4f, b));
  }

  public static float positiveRatio(final float b, final float b2) {
    final double n = Math.max(0.0f, b) * (double) Math.max(0.0f, b2);
    return (float) (n / (1.0 + n));
  }

  private static MaterialEffectTint tint(
      final float n, final float n2, final float n3, final float n4, final float n5) {
    if (n2 == 0.0f) {
      return new MaterialEffectTint(16777215, n3, 0.0f, 0.0f, 1.0f);
    }
    return new MaterialEffectTint(
        16777215, n3 + n4 * sinePulse(n, n2), n5, scrollingPhase(n, n2), 0.29f);
  }

  private static float scrollingPhase(final float n, final double n2) {
    final double a = n * n2;
    return (float) (a - Math.floor(a));
  }

  public static float interpolateScalar(final float n, final float n2, final float n3) {
    final float smoothUnit = smoothUnit((n3 - n) / (n2 - n));
    return smoothUnit * smoothUnit * (3.0f - 2.0f * smoothUnit);
  }

  public static float srgbToLinear(final int n) {
    return (normalizedChannel(n, 0) + normalizedChannel(n, 1) + normalizedChannel(n, 2)) / 3.0f;
  }

  public static String patternTexture(
      final MaterialProperties materialProperties,
      final MaterialEffect materialEffect,
      final String s) {
    return (materialEffect == MaterialEffect.SCREEN)
        ? s
        : (materialProperties)
            .texture(
                s,
                ((s).equals("flow_pattern") || (s).equals("noise_pattern")) ? "energy_pattern" : s);
  }

  private static int channelByte(final int n, final int n2) {
    return n >>> ((n2 == 3) ? 24 : (16 - n2 * 8)) & 0xFF;
  }

  private static MaterialEffect effectForMaterial(
      final MaterialProperties materialProperties, final boolean b) {
    if (b) {
      return MaterialEffect.SCREEN;
    }
    final String effectName = (materialProperties).effectName();
    int n = -1;
    switch ((effectName).hashCode()) {
      case 102223:
        {
          if ((effectName).equals("gem")) {
            n = 1;
            break;
          }
          break;
        }
      case 93832698:
        {
          if ((effectName).equals("blood")) {
            n = 6;
            break;
          }
          break;
        }
      case 96593424:
        {
          if ((effectName).equals("elegy")) {
            n = 10;
            break;
          }
          break;
        }
      case 106540102:
        {
          if ((effectName).equals("pearl")) {
            n = 5;
            break;
          }
          break;
        }
      case -810883302:
        {
          if ((effectName).equals("volume")) {
            n = 4;
            break;
          }
          break;
        }
      case -2141602328:
        {
          if ((effectName).equals("starfield")) {
            n = 2;
            break;
          }
          break;
        }
      case 817885274:
        {
          if ((effectName).equals("iridescent")) {
            n = 3;
            break;
          }
          break;
        }
      case -1298713976:
        {
          if ((effectName).equals("energy")) {
            n = 0;
            break;
          }
          break;
        }
      case -505017823:
        {
          if ((effectName).equals("hologram")) {
            n = 9;
            break;
          }
          break;
        }
      case 3254264:
        {
          if ((effectName).equals("jade")) {
            n = 8;
            break;
          }
          break;
        }
      case 105560318:
        {
          if ((effectName).equals("ocean")) {
            n = 7;
            break;
          }
          break;
        }
    }
    return switch (n) {
      case 6 -> MaterialEffect.BLOOD;
      case 2 -> MaterialEffect.STARFIELD;
      case 5 -> MaterialEffect.PEARL;
      case 7 -> MaterialEffect.OCEAN;
      case 1 -> MaterialEffect.GEM;
      case 9 -> MaterialEffect.HOLOGRAM;
      case 8 -> MaterialEffect.JADE;
      case 3 -> MaterialEffect.IRIDESCENT;
      default -> MaterialEffect.NONE;
      case 4 -> MaterialEffect.VOLUME;
      case 0 -> MaterialEffect.ENERGY;
      case 10 -> MaterialEffect.ELEGY;
    };
  }

  public static String baseTexture(
      final MaterialProperties materialProperties, final MaterialEffect materialEffect) {
    if (materialEffect == MaterialEffect.SCREEN || materialEffect == MaterialEffect.NONE) {
      return null;
    }
    if ((materialProperties).cullFaces()) {
      return (materialProperties).texture("mra", "mra");
    }
    return (materialProperties).emissive() ? (materialProperties).texture("blade", "blade") : null;
  }

  private static float[] linearColorTable() {
    final float[] array = new float[256];
    for (int i = 0; i < array.length; ++i) {
      final float n = i / (float) (array.length - 1);
      array[i] = ((n <= 0.04045f) ? (n / 12.92f) : ((float) Math.pow((n + 0.055f) / 1.055f, 2.4)));
    }
    return array;
  }

  public static MaterialEffectTint sampleEffectTint(
      final MaterialProperties materialProperties,
      final boolean b,
      final MaterialAnimationState materialAnimationState) {
    final float time = (materialAnimationState).time();
    MaterialEffectTint materialEffectTint = null;
    switch (MaterialEffectSwitchTable.INDEX_BY_EFFECT[
        (effectForMaterial(materialProperties, b)).ordinal()]) {
      case 6:
        {
          final float positiveRatio =
              positiveRatio(
                  (materialProperties).scalar("PannerIntensity", 5.5f),
                  (materialProperties).scalar("IsPanner", 1.0f));
          final float scalar = (materialProperties).scalar("RingSpeed", 0.5f);
          final float positiveRatio2 =
              positiveRatio(
                  (materialProperties).scalar("InspectIntensity", 20.0f),
                  (materialProperties).scalar("IsInspect", 0.0f));
          materialEffectTint =
              new MaterialEffectTint(
                  16777215,
                  0.35f + positiveRatio * (0.08f + sinePulse(time, scalar) * 0.06f),
                  positiveRatio * 0.22f + positiveRatio2 * 0.2f,
                  scrollingPhase(
                      time,
                      (positiveRatio2 > 0.0f)
                          ? ((double) (materialProperties).scalar("inspectSpeed", 2.0f))
                          : ((double) scalar)),
                  0.28f);
          break;
        }
      case 4:
        {
          materialEffectTint =
              tint(time, (materialProperties).scalar("Speed", 3.0f) * 0.025f, 0.58f, 0.12f, 0.14f);
          break;
        }
      case 12:
        {
          materialEffectTint = new MaterialEffectTint(16777215, 0.88f, 0.0f, 0.0f, 1.0f);
          break;
        }
      case 11:
        {
          materialEffectTint = new MaterialEffectTint(16777215, 0.53f, 0.0f, 0.0f, 1.0f);
          break;
        }
      case 7:
        {
          materialEffectTint =
              tint(
                  time,
                  Math.max(
                      Math.abs((materialProperties).scalar("ScanSpeed", 0.0f)),
                      Math.abs((materialProperties).scalar("ScanSpeedY", 0.0f))),
                  0.63f,
                  0.13f,
                  0.23f);
          break;
        }
      case 13:
        {
          materialEffectTint = new MaterialEffectTint(16777215, 0.68f, 0.0f, 0.0f, 1.0f);
          break;
        }
      case 9:
        {
          materialEffectTint =
              tint(
                  time,
                  Math.max(
                      Math.abs((materialProperties).scalar("[Noise]SpeedX", 0.0f)),
                      Math.abs((materialProperties).scalar("[Noise]SpeedY", 0.0f))),
                  0.52f,
                  0.1f,
                  0.1f);
          break;
        }
      case 1:
        {
          materialEffectTint = MaterialEffectRenderer.materialEffectTint;
          break;
        }
      case 10:
        {
          materialEffectTint = new MaterialEffectTint(16777215, 0.48f, 0.0f, 0.0f, 1.0f);
          break;
        }
      case 3:
        {
          final float scalar2 = (materialProperties).scalar("EnergyIntensity_All", 3.0f);
          final float positiveRatio3 = positiveRatio((materialAnimationState).energy(), scalar2);
          final float n =
              positiveRatio((materialAnimationState).discharge(), scalar2)
                  * (0.7f + 0.3f * sinePulse(time, 5.729577951308232));
          materialEffectTint =
              new MaterialEffectTint(
                  16777215,
                  positiveRatio3 * 0.16f
                      + n * 0.28f
                      + positiveRatio(
                              (materialAnimationState).sparkle(),
                              (materialProperties).scalar("SparkleEmissiveStr", 3.0f))
                          * (0.75f
                              + 0.25f
                                  * sinePulse(
                                      time, (materialProperties).scalar("SparkleSpeed", 0.05f)))
                          * 0.18f,
                  positiveRatio3 * 0.52f + n * 0.28f,
                  (materialAnimationState).scan(),
                  Math.max(
                      0.09f,
                      (materialProperties).scalar("ScanWidth", 0.08f)
                          + (materialAnimationState).energyWidth()));
          break;
        }
      case 8:
        {
          final float n2;
          materialEffectTint =
              new MaterialEffectTint(
                  16777215,
                  positiveRatio(
                          n2 =
                              (materialProperties).scalar("Breath", 0.5f)
                                  + (materialProperties).scalar("BreathOffset", 0.3f)
                                  + sinePulse(
                                          time, (materialProperties).scalar("BreathSpeed", 0.3f))
                                      * (materialProperties).scalar("BreathScale", 0.5f),
                          (materialProperties).scalar("Intensity", 10.0f) * 0.14f)
                      * 0.72f,
                  positiveRatio((materialProperties).scalar("AttackPulse", 1.0f), 1.0f) * 0.52f,
                  scrollingPhase(time, (materialProperties).scalar("ScanSpeed", 0.1f))
                      + (materialAnimationState).scan(),
                  Math.max(0.1f, (materialProperties).scalar("ScanRange", 0.5f) * 0.32f));
          break;
        }
      default:
        {
          throw new IncompatibleClassChangeError();
        }
      case 5:
        {
          materialEffectTint =
              tint(time, (materialProperties).scalar("FlowSpeed", 0.05f), 0.58f, 0.08f, 0.15f);
          break;
        }
      case 2:
        {
          final float smoothUnit = smoothUnit((materialAnimationState).screenIntensity() * 0.47f);
          final float smoothUnit2 = smoothUnit((materialAnimationState).screenEnergy());
          final float n3 = 0.4f + smoothUnit((materialAnimationState).screenProgress()) * 0.6f;
          final float sinePulse =
              sinePulse(time, (materialProperties).scalar("ScreenFlowSpeed", -0.5f));
          materialEffectTint =
              new MaterialEffectTint(
                  0xFF0000 | 247 + Math.round(8.0f * sinePulse) << 8 | 0xFF,
                  smoothUnit * n3 * (0.93f + 0.05f * sinePulse),
                  smoothUnit * smoothUnit2 * 0.14f,
                  (materialAnimationState).scan(),
                  0.23f);
          break;
        }
    }
    return materialEffectTint;
  }

  public static BufferedImage renderTexture(
      final MaterialProperties materialProperties,
      final boolean b,
      final Map<String, BufferedImage> map,
      final int width,
      final int height) {
    final BufferedImage bufferedImage = new BufferedImage(width, height, 2);
    final MaterialEffect effectForMaterial = effectForMaterial(materialProperties, b);
    if (effectForMaterial == MaterialEffect.NONE) {
      return bufferedImage;
    }
    final MaterialTextureRasterizer materialTextureRasterizer =
        new MaterialTextureRasterizer(materialProperties, effectForMaterial, map, width, height);
    final int[] data = ((DataBufferInt) ((bufferedImage).getRaster()).getDataBuffer()).getData();
    for (int i = 0; i < height; ++i) {
      final float n = (i + 0.5f) / height;
      for (int j = 0; j < width; ++j) {
        final int n2 = i * width + j;
        data[n2] = (materialTextureRasterizer).shadePixel(n2, (j + 0.5f) / (float) width, n);
      }
    }
    return bufferedImage;
  }

  static {
    DEFAULT_CYAN_ENERGY_COLOR = new ColorRgba(0.231102f, 0.953548f, 1.0f, 1.0f);
    DEFAULT_GEM_COLOR = new ColorRgba(0.15f, 0.0f, 0.007454f, 1.0f);
    DEFAULT_CAUSTICS_COLOR = new ColorRgba(1.0f, 0.0f, 0.14996f, 1.0f);
    DEFAULT_PURPLE_ENERGY_COLOR = new ColorRgba(0.078125f, 0.007322f, 0.074633f, 1.0f);
    WHITE_COLOR = new ColorRgba(1.0f, 1.0f, 1.0f, 1.0f);
    SRGB_TO_LINEAR = linearColorTable();
    LINEAR_TO_SRGB = srgbColorTable();
    materialEffectTint = new MaterialEffectTint(16777215, 0.0f, 0.0f, 0.0f, 1.0f);
  }

  public static int blendColors(
      final float n,
      final ColorRgba colorRgba,
      final float n2,
      final ColorRgba colorRgba2,
      final float n3) {
    return packColor(
        n,
        (colorRgba).x() * n2 + (colorRgba2).x() * n3,
        (colorRgba).y() * n2 + (colorRgba2).y() * n3,
        (colorRgba).z() * n2 + (colorRgba2).z() * n3);
  }

  public static float smoothUnit(final float b) {
    return Math.max(0.0f, Math.min(1.0f, b));
  }

  public static int colorByte(final float n) {
    return Math.round(255.0f * smoothUnit(n));
  }

  private static int signedColorByte(final float n) {
    return MaterialEffectRenderer.LINEAR_TO_SRGB[
        Math.round((float) (MaterialEffectRenderer.LINEAR_TO_SRGB.length - 1) * smoothUnit(n))];
  }

  private MaterialEffectRenderer() {}

  public static float normalizedChannel(final int n, final int n2) {
    return channelByte(n, n2) / 255.0f;
  }

  public static float smoothStep(final float n, final float n2, final float n3) {
    return n + (n2 - n) * n3;
  }

  private static int[] srgbColorTable() {
    final int[] array = new int[4096];
    for (int i = 0; i < array.length; ++i) {
      final float n = i / (float) (array.length - 1);
      array[i] =
          colorByte(
              (n <= 0.0031308f)
                  ? (n * 12.92f)
                  : (1.055f * (float) Math.pow(n, 0.4166666666666667) - 0.055f));
    }
    return array;
  }

  private static float sinePulse(final float n, final double n2) {
    return (float) Math.sin((double) scrollingPhase(n, n2) * 6.283185307179586);
  }

  public static int packColor(final float n, final float a, final float a2, final float b) {
    final int colorByte = colorByte(n);
    if (colorByte == 0) {
      return 0;
    }
    final float max = Math.max(a, Math.max(a2, b));
    final float n2 = (max > 1.0f) ? (1.0f / max) : 1.0f;
    return colorByte << 24
        | signedColorByte(a * n2) << 16
        | signedColorByte(a2 * n2) << 8
        | signedColorByte(b * n2);
  }

  public static float luminanceChannel(final int n, final int n2) {
    return MaterialEffectRenderer.SRGB_TO_LINEAR[channelByte(n, n2)];
  }

  public static List<String> requiredTextures(
      final MaterialProperties materialProperties, final boolean b) {
    final MaterialEffect effectForMaterial = effectForMaterial(materialProperties, b);
    final Stream<String> map =
        effectForMaterial.textureKeys.stream()
            .map(texture -> patternTexture(materialProperties, effectForMaterial, texture));
    final String baseTexture = baseTexture(materialProperties, effectForMaterial);
    return (((baseTexture == null) ? map : Stream.concat(map, Stream.of(baseTexture))))
        .distinct()
        .toList();
  }

  public static boolean hasMaterialEffect(
      final MaterialProperties materialProperties, final boolean b) {
    return effectForMaterial(materialProperties, b) != MaterialEffect.NONE;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.weapon.WeaponDefinition;
import java.util.function.BiConsumer;

public final class ShaderMaterialUniforms {
  public static void emitDefaultUniforms(
      final WeaponDefinition weaponDefinition, final BiConsumer<String, Float> biConsumer) {
    emitMaterialUniforms(weaponDefinition, "blade", biConsumer);
  }

  private static void collectVectorUniforms(
      final float[] array,
      final MaterialProperties materialProperties,
      final String[] array2,
      final float[] array3) {
    for (int i = 0; i < array2.length; ++i) {
      array[i + 1] = materialProperties.scalar(array2[i], array3[i]);
    }
  }

  private static void emitColorUniform(
      final BiConsumer<String, Float> biConsumer, final String s, final ColorRgba colorRgba) {
    biConsumer.accept(s + "_R", Float.valueOf(colorRgba.x()));
    biConsumer.accept(s + "_G", Float.valueOf(colorRgba.y()));
    biConsumer.accept(s + "_B", Float.valueOf(colorRgba.z()));
  }

  public static float[] scalarUniformValues(final MaterialProperties materialProperties) {
    final float[] array = {
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      0.0f,
      materialProperties.cullFaces() ? 1.0f : 0.0f,
      materialProperties.alphaCutout(),
      materialProperties.emissive() ? 1.0f : 0.0f
    };
    final String effectName = materialProperties.effectName();
    int n = -1;
    switch (effectName.hashCode()) {
      case -2141602328:
        {
          if (effectName.equals("starfield")) {
            n = 0;
            break;
          }
          break;
        }
      case 817885274:
        {
          if (effectName.equals("iridescent")) {
            n = 1;
            break;
          }
          break;
        }
      case -810883302:
        {
          if (effectName.equals("volume")) {
            n = 2;
            break;
          }
          break;
        }
      case 98436988:
        {
          if (effectName.equals("glass")) {
            n = 3;
            break;
          }
          break;
        }
      case -505017823:
        {
          if (effectName.equals("hologram")) {
            n = 4;
            break;
          }
          break;
        }
      case -1853231955:
        {
          if (effectName.equals("surface")) {
            n = 5;
            break;
          }
          break;
        }
      case 106540102:
        {
          if (effectName.equals("pearl")) {
            n = 6;
            break;
          }
          break;
        }
      case 93832698:
        {
          if (effectName.equals("blood")) {
            n = 7;
            break;
          }
          break;
        }
      case 105560318:
        {
          if (effectName.equals("ocean")) {
            n = 8;
            break;
          }
          break;
        }
      case 3254264:
        {
          if (effectName.equals("jade")) {
            n = 9;
            break;
          }
          break;
        }
      case 110621190:
        {
          if (effectName.equals("trail")) {
            n = 10;
            break;
          }
          break;
        }
      case 96593424:
        {
          if (effectName.equals("elegy")) {
            n = 11;
            break;
          }
          break;
        }
      case 105091339:
        {
          if (effectName.equals("nrmac")) {
            n = 12;
            break;
          }
          break;
        }
      case -1741312354:
        {
          if (effectName.equals("collection")) {
            n = 13;
            break;
          }
          break;
        }
      case -863532208:
        {
          if (effectName.equals("motion_blur")) {
            n = 14;
            break;
          }
          break;
        }
    }
    switch (n) {
      case 0:
        {
          array[0] = 1.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "NormalFlatten",
                "DetailAlbedoUVScale",
                "FlowSpeed",
                "HeightRatio",
                "Metallic",
                "Roughness",
                "StarrySkyHeightContrast",
                "StarrySkyHeightEmissiveScale",
                "StarryUVScale",
                "RefractionDepthBias"
              },
              new float[] {0.1f, 2.0f, 0.05f, 0.2f, 0.5f, 0.2f, 0.1f, 0.1f, 3.0f, 0.0f});
          break;
        }
      case 1:
        {
          array[0] = 2.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "CarbonFiberNRUVScale",
                "CarbonFiberNormalIntensity",
                "CarbonFiberERoughness",
                "Diamond_UVScaleX",
                "Diamond_UVScaleY",
                "UseLaserMask",
                "RingCount",
                "RingSpeed",
                "PannerIntensity",
                "IsPanner",
                "InspectIntensity",
                "inspectSpeed",
                "IsInspect",
                "RingOffestX",
                "RingOffestY",
                "LaserNoiseUVScale",
                "Diamond_HeightRatio",
                "DiamondMask_Brightness",
                "DiamondMaskContrast",
                "GemMetallic",
                "GemRoughness"
              },
              new float[] {
                5.0f, 0.2f, 0.33f, 1.5f, 3.0f, 1.0f, 5.0f, 0.5f, 5.5f, 1.0f, 20.0f, 2.0f, 0.0f,
                0.67f, 0.5f, 5.0f, -1.0f, 20.0f, 0.1f, 1.0f, 0.1f
              });
          break;
        }
      case 2:
        {
          array[0] = 3.0f;
          array[22] = 0.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "IridescenceLerp",
                "[Iridescence]Exp01",
                "[Iridescence]NormalIntensity",
                "[Iridescence]Contrast01",
                "[Iridescence]Offest01",
                "Depth",
                "DepthMax",
                "DepthMin",
                "DepthTiling",
                "InnerMax",
                "InnerMin",
                "InnerTexRotator",
                "ScanSpeedY",
                "RoughnessFactor",
                "ScatterIntensity",
                "ScatterPower",
                "ScanSpeed",
                "RefractionDepthBias",
                "ScatterScale",
                "ThicknessMax",
                "ThicknessMin"
              },
              new float[] {
                0.0f, 1.0f, 1.0f, 1.0f, 0.0f, 1.0f, 1.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f,
                0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f
              });
          break;
        }
      case 3:
        {
          array[0] = 4.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {"IOR", "GlassOpacityHD", "Specular", "RefractionDepthBias"},
              new float[] {1.5f, 0.5f, 0.8f, 0.0f});
          break;
        }
      case 4:
        {
          array[0] = 5.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "ExponentIn",
                "LogoDepth",
                "LogoOffestX",
                "LogoOffestY",
                "LogoScale",
                "MatCapIntensity",
                "Roughness",
                "LogoIntensity"
              },
              new float[] {2.5f, 0.35f, -0.22f, 11.58f, 0.8f, 0.5f, 0.1f, 1.0f});
          break;
        }
      case 5:
        {
          array[0] = 6.0f;
          array[1] = materialProperties.scalar("NonmetalSpecularIntensity", 0.5f);
          break;
        }
      case 6:
        {
          array[0] = 7.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "ClearCoatNormalUVScale",
                "FritillariaMetallic_HD",
                "FritillariaRoughness_HD",
                "Fritillaria_Change Multiplier",
                "ClearcoatNormal Influence",
                "Roughness  Strength(Fritillaria",
                "FritillariaNoise Influence",
                "Specularity",
                "AnisotropyExp",
                "AnisotropyNormalFaltness",
                "AnisotropyIntensity",
                "ClearCoatNormalFlatness",
                "Fritillaria_Color_inrnsity",
                "Anisotropy"
              },
              new float[] {
                9.0f, 0.55f, 0.25f, 2.0f, 0.6f, 0.3f, 1.0f, 0.5f, 500.0f, -2.0f, 0.3f, 0.8f, 0.8f,
                0.1f
              });
          break;
        }
      case 7:
        {
          array[0] = 8.0f;
          array[26] = (float) materialProperties.colorMaskChannel();
          array[27] = (float) materialProperties.emissiveMaskChannel();
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "GemMetallic",
                "GemRoughness",
                "Tiling",
                "DetailStrength",
                "ScanSpeed",
                "ScanPower",
                "BreathSpeed",
                "BreathScale",
                "InnerNoise",
                "Breath",
                "Max",
                "Speed",
                "BloodTiling",
                "GolbalTiling",
                "GlobalNoise",
                "GlobalNoiseTiling",
                "Intensity",
                "LiveTime",
                "ScanRange",
                "BreathOffset",
                "Min",
                "Anisotropy",
                "AttackPulse",
                "ScanOffset",
                "RefractionDepthBias"
              },
              new float[] {
                1.0f, 0.1f, 5.0f, 2.0f, 0.1f, 20.0f, 0.3f, 0.5f, 2.0f, 0.5f, 1.0f, 1.0f, 4.0f, 2.0f,
                0.222222f, 1.0f, 10.0f, 1.0f, 0.5f, 0.3f, 0.1f, 0.0f, 1.0f, 0.0f, 0.0f
              });
          break;
        }
      case 8:
        {
          array[0] = 9.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "[Iridescence]Exp",
                "[Iridescence]Contrast",
                "AnisotropyExp",
                "RefractionDepthBias",
                "Metallic",
                "Roughness",
                "Clear Coat Roughness",
                "BottomNormalUVScale",
                "BottomNormalFlatness",
                "HandleMetallic",
                "HandleRoughness",
                "AnisotropyNormalFaltness"
              },
              new float[] {
                5.0f, 0.3f, 500.0f, 0.0f, 0.8f, 0.05f, 0.01f, 5.0f, 0.8f, 0.9f, 0.15f, -2.0f
              });
          break;
        }
      case 9:
        {
          array[0] = 10.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "[Flow]Intensity",
                "[Flow]Speed",
                "[Noise]UVScale",
                "[Noise]SpeedX",
                "[Noise]SpeedY",
                "[Noise]Intensity",
                "[Noise]Contrast",
                "[Noise]Depth",
                "[Noise]PowerExp",
                "FresnelExponentIn",
                "RefractionDepthBias"
              },
              new float[] {0.236f, 0.0f, 0.33f, 0.0f, 0.0f, 0.6f, 1.35f, 1.35f, 6.6f, 3.0f, 0.0f});
          break;
        }
      case 10:
        {
          array[0] = 11.0f;
          break;
        }
      case 11:
        {
          array[0] = 12.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {
                "Gem0Depth",
                "Gem0tiling",
                "Gem1Depth",
                "Gem1tiling",
                "GemMetallic",
                "GemRoughness",
                "ClearCoatNormalIntensity",
                "ClearCoatNormalTiling",
                "ClearCoatRoughness",
                "RefractionDepthBias"
              },
              new float[] {0.06f, 1.25f, 0.08f, 0.088f, 0.0f, 0.1f, 0.8f, 12.0f, 0.05f, 0.0f});
          break;
        }
      case 12:
        {
          array[0] = 13.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {"GlassBRF", "GlassExponetIn", "GlassMax", "GlassMin"},
              new float[] {0.04f, 4.0f, 1.0f, 0.0f});
          break;
        }
      case 13:
        {
          array[0] = 14.0f;
          array[1] = materialProperties.scalar("Brightness", 1.0f);
          array[2] = materialProperties.scalar("UseEmissiveMap", 0.0f);
          break;
        }
      case 14:
        {
          array[0] = 15.0f;
          collectVectorUniforms(
              array,
              materialProperties,
              new String[] {"Appear", "Opacity", "PannerX", "BlurTileYScale", "BlurTilePowExp"},
              new float[] {0.0f, 1.0f, -15.0f, 0.5f, 1.0f});
          break;
        }
    }
    return array;
  }

  private ShaderMaterialUniforms() {}

  public static void emitMaterialUniforms(
      final WeaponDefinition weaponDefinition,
      final String s,
      final BiConsumer<String, Float> biConsumer) {
    final MaterialProperties material = weaponDefinition.materials().material(s);
    final MaterialProperties materialProperties =
        weaponDefinition.materials().materials().getOrDefault("screen", material);
    biConsumer.accept("BD_BASE_ALPHA_IS_OPACITY", Float.valueOf(material.emissive() ? 1.0f : 0.0f));
    biConsumer.accept(
        "BD_GEM_MODE", Float.valueOf(material.effectName().equals("gem") ? 1.0f : 0.0f));
    emitColorUniform(
        biConsumer,
        "BD_GEM",
        material.vector("GemColor", new ColorRgba(0.15f, 0.0f, 0.007454f, 1.0f)));
    emitColorUniform(
        biConsumer,
        "BD_CAUSTICS",
        material.vector("CausticsColor", new ColorRgba(1.0f, 0.0f, 0.14996f, 1.0f)));
    biConsumer.accept("BD_GEM_MASK_CHANNEL", Float.valueOf((float) material.maskChannel()));
    biConsumer.accept("BD_GEM_DEPTH", Float.valueOf(material.scalar("GemDepth", 0.5f)));
    biConsumer.accept("BD_GEM_TILING", Float.valueOf(material.scalar("GemTilling", 5.0f)));
    biConsumer.accept(
        "BD_GEM_HEIGHT_MAX", Float.valueOf(material.scalar("HeightMaskMax", 0.507231f)));
    biConsumer.accept(
        "BD_GEM_HEIGHT_MIN", Float.valueOf(material.scalar("HeightMaskMin", 0.409259f)));
    biConsumer.accept("BD_CAUSTICS_TILE", Float.valueOf(material.scalar("CausticsTile", 50.0f)));
    biConsumer.accept("BD_CAUSTICS2_TILE", Float.valueOf(material.scalar("Caustics2Tile", 15.0f)));
    biConsumer.accept("BD_GEM_EDGE", Float.valueOf(material.scalar("GemEdgeIntensity", 5.0f)));
    biConsumer.accept("BD_GEM_SPEED", Float.valueOf(material.scalar("Speed", 3.0f)));
    biConsumer.accept(
        "BD_GEM_REFRACTION_BIAS", Float.valueOf(material.scalar("RefractionDepthBias", 0.0f)));
    emitColorUniform(
        biConsumer,
        "BD_ENERGY",
        material.vector("EnergyColor", new ColorRgba(0.231102f, 0.953548f, 1.0f, 1.0f)));
    emitColorUniform(
        biConsumer,
        "BD_EMISSIVE",
        material.vector("EmissiveColor", new ColorRgba(1.0f, 1.0f, 1.0f, 1.0f)));
    emitColorUniform(
        biConsumer,
        "BD_SCREEN",
        materialProperties.vector(
            "EnergyColor", new ColorRgba(0.078125f, 0.007322f, 0.074633f, 1.0f)));
    biConsumer.accept("BD_SCAN_WIDTH", Float.valueOf(material.scalar("ScanWidth", 0.08f)));
    biConsumer.accept(
        "BD_ENERGY_HARDNESS", Float.valueOf(material.scalar("EnergyHardness", 0.001f)));
    biConsumer.accept(
        "BD_ENERGY_INTENSITY_ALL", Float.valueOf(material.scalar("EnergyIntensity_All", 3.0f)));
    biConsumer.accept(
        "BD_PATTERN_MASK_POWER", Float.valueOf(material.scalar("EnergyMaskPow_Pattern", 4.0f)));
    biConsumer.accept(
        "BD_LINE_MASK_POWER", Float.valueOf(material.scalar("EnergyMaskPow_Line", 6.0f)));
    biConsumer.accept(
        "BD_SPARKLE_EMISSIVE", Float.valueOf(material.scalar("SparkleEmissiveStr", 3.0f)));
    biConsumer.accept("BD_SPARKLE_HEIGHT", Float.valueOf(material.scalar("SparkleHight", 3.0f)));
    biConsumer.accept("BD_SPARKLE_SPEED", Float.valueOf(material.scalar("SparkleSpeed", 0.05f)));
    biConsumer.accept("BD_SPARKLE_TILING", Float.valueOf(material.scalar("SparkleTiling", 1.0f)));
    biConsumer.accept(
        "BD_SCREEN_FLOW_SPEED", Float.valueOf(materialProperties.scalar("ScreenFlowSpeed", -0.5f)));
    biConsumer.accept(
        "BD_SCREEN_ENERGY_RADIUS", Float.valueOf(materialProperties.scalar("EnergyRadius", 0.28f)));
    biConsumer.accept(
        "BD_SCREEN_LAYER0_TILING", Float.valueOf(materialProperties.scalar("Layer0_Tiling", 1.0f)));
    biConsumer.accept(
        "BD_SCREEN_LAYER1_TILING", Float.valueOf(materialProperties.scalar("Layer1_Tiling", 0.1f)));
    biConsumer.accept(
        "BD_SCREEN_LAYER2_TILING", Float.valueOf(materialProperties.scalar("Layer2_Tiling", 0.2f)));
    final float[] scalarUniformValues = scalarUniformValues(material);
    for (int i = 0; i < scalarUniformValues.length; ++i) {
      biConsumer.accept("BD_ARG" + i, Float.valueOf(scalarUniformValues[i]));
    }
    final ColorRgba[] vectorUniformValues = vectorUniformValues(material);
    for (int j = 0; j < vectorUniformValues.length; ++j) {
      emitColorUniform(biConsumer, "BD_COLOR" + j, vectorUniformValues[j]);
      biConsumer.accept("BD_COLOR" + j + "_A", Float.valueOf(vectorUniformValues[j].w()));
    }
  }

  public static ColorRgba[] vectorUniformValues(final MaterialProperties materialProperties) {
    final String effectName = materialProperties.effectName();
    int n = -1;
    switch (effectName.hashCode()) {
      case -2141602328:
        {
          if (effectName.equals("starfield")) {
            n = 0;
            break;
          }
          break;
        }
      case 817885274:
        {
          if (effectName.equals("iridescent")) {
            n = 1;
            break;
          }
          break;
        }
      case -810883302:
        {
          if (effectName.equals("volume")) {
            n = 2;
            break;
          }
          break;
        }
      case 98436988:
        {
          if (effectName.equals("glass")) {
            n = 3;
            break;
          }
          break;
        }
      case -505017823:
        {
          if (effectName.equals("hologram")) {
            n = 4;
            break;
          }
          break;
        }
      case 106540102:
        {
          if (effectName.equals("pearl")) {
            n = 5;
            break;
          }
          break;
        }
      case 93832698:
        {
          if (effectName.equals("blood")) {
            n = 6;
            break;
          }
          break;
        }
      case 105560318:
        {
          if (effectName.equals("ocean")) {
            n = 7;
            break;
          }
          break;
        }
      case 3254264:
        {
          if (effectName.equals("jade")) {
            n = 8;
            break;
          }
          break;
        }
      case 96593424:
        {
          if (effectName.equals("elegy")) {
            n = 9;
            break;
          }
          break;
        }
      case -863532208:
        {
          if (effectName.equals("motion_blur")) {
            n = 10;
            break;
          }
          break;
        }
    }
    final String[] array2 =
        switch (n) {
          case 0 -> new String[] {"DetailAlbedoColor"};
          case 1 ->
              new String[] {
                "[Iridescence]Color",
                "[Iridescence]Position",
                "GEM_[Iridescence]Color",
                "EmissiveColor",
                "GEM_[Iridescence]Position"
              };
          case 2 ->
              new String[] {
                "[Iridescence]Color01", "[Iridescence]Position01", "InnerColor", "ScatterColor"
              };
          case 3 -> new String[] {"GlassColor", "GlassIORColor", "GlassEmissiveColor"};
          case 4 -> new String[] {"FresnelColor", "LogoColor"};
          case 5 ->
              new String[] {
                "FritillariaColor",
                "FritillariaColorPosition",
                "AnisotropyLightVector",
                "Random Direction"
              };
          case 6 -> new String[] {"DarkColor", "LightColor", "ScanColor"};
          case 7 ->
              new String[] {
                "[Iridescence]Position",
                "[Iridescence]Color",
                "AnisotropyColor",
                "AnisotropyLightVector",
                "HandleColor",
                "HandlePosition"
              };
          case 8 -> new String[] {"Color01", "Color02", "FresnelColor"};
          case 9 -> new String[] {"Gem0Color", "Gem1Color"};
          case 10 -> new String[] {"BlurColor"};
          default -> new String[0];
        };
    final ColorRgba[] array3 = new ColorRgba[6];
    for (int i = 0; i < array3.length; ++i) {
      array3[i] =
          i < array2.length
              ? materialProperties.vector(array2[i], new ColorRgba(0.0f, 0.0f, 0.0f, 1.0f))
              : new ColorRgba(0.0f, 0.0f, 0.0f, 1.0f);
    }
    return array3;
  }
}

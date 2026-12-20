package blockdelta.common.config;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record ModConfiguration(
    Map<MedicalItemType, Integer> medical,
    Map<String, blockdelta.common.config.EquipSelection> weapons,
    RenderQuality renderQuality,
    double firstPersonScale,
    double handScale,
    boolean glassBreaking) {
  public ModConfiguration {
    Objects.requireNonNull(renderQuality);
    if (!Double.isFinite(firstPersonScale)
        || firstPersonScale < 0.75
        || firstPersonScale > 1.5
        || !Double.isFinite(handScale)
        || handScale < 0.65
        || handScale > 1.1) {
      throw new IllegalArgumentException("Invalid first-person proportions");
    }
    medical = Map.copyOf(medical);
    weapons = Map.copyOf(weapons);
    for (MedicalItemType item : MedicalItemType.values()) {
      Integer duration = medical.get(item);
      if (duration == null || duration < 0 || duration > 1200) {
        throw new IllegalArgumentException("Invalid medical preparation duration");
      }
    }
    for (WeaponDefinition weapon : WeaponRegistry.weapons) {
      Objects.requireNonNull(weapons.get(weapon.identifier()));
    }
  }

  public ModConfiguration(
      Map<MedicalItemType, Integer> medical,
      Map<String, blockdelta.common.config.EquipSelection> weapons) {
    this(medical, weapons, RenderQuality.VERY_HIGH);
  }

  public ModConfiguration(
      Map<MedicalItemType, Integer> medical,
      Map<String, blockdelta.common.config.EquipSelection> weapons,
      RenderQuality quality) {
    this(medical, weapons, quality, 1.15, 0.85);
  }

  public ModConfiguration(
      Map<MedicalItemType, Integer> medical,
      Map<String, blockdelta.common.config.EquipSelection> weapons,
      RenderQuality quality,
      double firstPersonScale,
      double handScale) {
    this(medical, weapons, quality, firstPersonScale, handScale, true);
  }

  public ModConfiguration withEquipSelection(
      WeaponDefinition weapon, blockdelta.common.config.EquipSelection selection) {
    Map<String, blockdelta.common.config.EquipSelection> updated = new HashMap<>(weapons);
    updated.put(weapon.identifier(), selection);
    return new ModConfiguration(
        medical, updated, renderQuality, firstPersonScale, handScale, glassBreaking);
  }

  public blockdelta.common.config.EquipSelection equipSelection(WeaponDefinition weapon) {
    return weapons.get(weapon.identifier());
  }

  public ModConfiguration merge(ModConfiguration visualSettings) {
    return new ModConfiguration(
        medical,
        weapons,
        visualSettings.renderQuality,
        visualSettings.firstPersonScale,
        visualSettings.handScale,
        glassBreaking);
  }

  public ModConfiguration withMedicalPreparationTicks(MedicalItemType item, int duration) {
    Map<MedicalItemType, Integer> updated = new EnumMap<>(MedicalItemType.class);
    updated.putAll(medical);
    updated.put(item, duration);
    return new ModConfiguration(
        updated, weapons, renderQuality, firstPersonScale, handScale, glassBreaking);
  }

  public int medicalPreparationTicks(MedicalItemType item) {
    return medical.get(item);
  }

  public ModConfiguration withFirstPersonScale(double scale) {
    return new ModConfiguration(medical, weapons, renderQuality, scale, handScale, glassBreaking);
  }

  public ModConfiguration withHandScale(double scale) {
    return new ModConfiguration(
        medical, weapons, renderQuality, firstPersonScale, scale, glassBreaking);
  }

  public ModConfiguration withRenderQuality(RenderQuality quality) {
    return new ModConfiguration(
        medical, weapons, quality, firstPersonScale, handScale, glassBreaking);
  }

  public ModConfiguration withGlassBreaking(boolean enabled) {
    return new ModConfiguration(
        medical, weapons, renderQuality, firstPersonScale, handScale, enabled);
  }
}

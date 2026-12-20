//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;

public final class ConfigurationStore {
  public static volatile ModConfiguration currentConfiguration;
  public static final ModConfiguration defaultConfiguration;
  public static final double MIN_SCALE_MULTIPLIER = 0.85;
  private static Path path;
  public static final double MAX_SCALE_MULTIPLIER = 1.15;

  public static synchronized void applyConfiguration(
      final ModConfiguration modConfiguration, final boolean b, final boolean b2) {
    final ModConfiguration load = ConfigurationStore.currentConfiguration;
    save(
        ((b ? modConfiguration : (load).merge(modConfiguration)))
            .withGlassBreaking(b2 ? (modConfiguration).glassBreaking() : (load).glassBreaking()));
  }

  public static ModConfiguration effectiveConfiguration(final boolean b) {
    return b ? ConfigurationStore.currentConfiguration : ConfigurationStore.defaultConfiguration;
  }

  public static ModConfiguration defaultConfiguration() {
    return ConfigurationStore.defaultConfiguration;
  }

  private static ModConfiguration createDefaults() {
    final EnumMap enumMap = new EnumMap(MedicalItemType.class);
    for (final MedicalItemType medicalItemType : MedicalItemType.values()) {
      (enumMap).put(medicalItemType, Integer.valueOf((medicalItemType).preparationTicks()));
    }
    final HashMap<String, blockdelta.common.config.EquipSelection> hashMap =
        new HashMap<String, blockdelta.common.config.EquipSelection>();
    final Iterator<WeaponDefinition> iterator = (WeaponRegistry.weapons).iterator();
    while ((iterator).hasNext()) {
      final WeaponDefinition weaponDefinition = (iterator).next();
      (hashMap)
          .put(
              (weaponDefinition).identifier(),
              new blockdelta.common.config.EquipSelection(
                  blockdelta.common.config.EquipMode.RANDOM,
                  (weaponDefinition == WeaponRegistry.W06)
                      ? 0.15
                      : ((weaponDefinition).animationSettings()).specialEquipProbability()));
    }
    return new ModConfiguration(enumMap, hashMap);
  }

  public static ModConfiguration current() {
    return ConfigurationStore.currentConfiguration;
  }

  private ConfigurationStore() {}

  static {
    defaultConfiguration = createDefaults();
    ConfigurationStore.currentConfiguration = ConfigurationStore.defaultConfiguration;
  }

  public static synchronized void initialize(final Path path) {
    ConfigurationStore.path = (path).toAbsolutePath();
    ConfigurationStore.currentConfiguration = ConfigurationStore.defaultConfiguration;
    if (!Files.exists(ConfigurationStore.path, new LinkOption[0])) {
      return;
    }
    try {
      final InputStream inputStream =
          Files.newInputStream(ConfigurationStore.path, new OpenOption[0]);
      try {
        final byte[] nBytes = (inputStream).readNBytes(65537);
        if (nBytes.length > 65536) {
          throw new IOException("Block Delta settings exceed size limit");
        }
        final JsonObject asJsonObject =
            (JsonParser.parseString(new String(nBytes, StandardCharsets.UTF_8))).getAsJsonObject();
        ModConfiguration modConfiguration = ConfigurationStore.defaultConfiguration;
        if ((asJsonObject).has("renderQuality")) {
          modConfiguration =
              (modConfiguration)
                  .withRenderQuality(
                      RenderQuality.valueOf(((asJsonObject).get("renderQuality")).getAsString()));
        }
        if ((asJsonObject).has("firstPersonScale")) {
          modConfiguration =
              (modConfiguration)
                  .withFirstPersonScale(((asJsonObject).get("firstPersonScale")).getAsDouble());
        }
        if ((asJsonObject).has("handScale")) {
          modConfiguration =
              (modConfiguration).withHandScale(((asJsonObject).get("handScale")).getAsDouble());
        }
        if ((asJsonObject).has("glassBreaking")) {
          final JsonElement value = (asJsonObject).get("glassBreaking");
          if (!(value).isJsonPrimitive() || !((value).getAsJsonPrimitive()).isBoolean()) {
            throw new IllegalArgumentException("Invalid glass breaking setting");
          }
          modConfiguration = (modConfiguration).withGlassBreaking((value).getAsBoolean());
        }
        if ((asJsonObject).has("medicalStartTicks")) {
          final JsonObject asJsonObject2 = (asJsonObject).getAsJsonObject("medicalStartTicks");
          for (final MedicalItemType medicalItemType : MedicalItemType.values()) {
            if ((asJsonObject2).has((medicalItemType).itemId())) {
              modConfiguration =
                  (modConfiguration)
                      .withMedicalPreparationTicks(
                          medicalItemType,
                          ((asJsonObject2).get((medicalItemType).itemId())).getAsInt());
            }
          }
        }
        if ((asJsonObject).has("equip")) {
          final JsonObject asJsonObject3 = (asJsonObject).getAsJsonObject("equip");
          final Iterator<WeaponDefinition> iterator = (WeaponRegistry.weapons).iterator();
          while ((iterator).hasNext()) {
            final WeaponDefinition weaponDefinition = (iterator).next();
            if (!(asJsonObject3).has((weaponDefinition).itemIdentifier())) {
              continue;
            }
            final JsonObject asJsonObject4 =
                (asJsonObject3).getAsJsonObject((weaponDefinition).itemIdentifier());
            modConfiguration =
                (modConfiguration)
                    .withEquipSelection(
                        weaponDefinition,
                        new blockdelta.common.config.EquipSelection(
                            blockdelta.common.config.EquipMode.valueOf(
                                ((asJsonObject4).get("mode")).getAsString()),
                            ((asJsonObject4).get("specialProbability")).getAsDouble()));
          }
        }
        ConfigurationStore.currentConfiguration = modConfiguration;
        if (inputStream != null) {
          (inputStream).close();
        }
      } catch (final Throwable t) {
        if (inputStream != null) {
          try {
            (inputStream).close();
          } catch (final Throwable t2) {
            (t).addSuppressed(t2);
          }
        }
        throw t;
      }
    } catch (final IOException | RuntimeException ex) {
      (System.getLogger("Block Delta"))
          .log(System.Logger.Level.WARNING, "Failed to read Block Delta settings", (Throwable) ex);
    }
  }

  public static synchronized void save(final ModConfiguration modConfiguration) {
    if (ConfigurationStore.path == null) {
      throw new IllegalStateException("Block Delta settings have not been initialized");
    }
    final JsonObject jsonObject2;
    final JsonObject jsonObject = jsonObject2 = new JsonObject();
    (jsonObject).addProperty("renderQuality", ((modConfiguration).renderQuality()).name());
    (jsonObject)
        .addProperty(
            "firstPersonScale", (Number) Double.valueOf((modConfiguration).firstPersonScale()));
    (jsonObject).addProperty("handScale", (Number) Double.valueOf((modConfiguration).handScale()));
    (jsonObject)
        .addProperty(
            "glassBreaking", Boolean.valueOf(Boolean.valueOf((modConfiguration).glassBreaking())));
    final JsonObject jsonObject3 = new JsonObject();
    for (final MedicalItemType medicalItemType : MedicalItemType.values()) {
      (jsonObject3)
          .addProperty(
              (medicalItemType).itemId(),
              (Number)
                  Integer.valueOf((modConfiguration).medicalPreparationTicks(medicalItemType)));
    }
    (jsonObject).add("medicalStartTicks", (JsonElement) jsonObject3);
    final JsonObject jsonObject4 = new JsonObject();
    final Iterator<WeaponDefinition> iterator = (WeaponRegistry.weapons).iterator();
    while ((iterator).hasNext()) {
      final WeaponDefinition weaponDefinition = (iterator).next();
      final blockdelta.common.config.EquipSelection weaponInspectSelection =
          (modConfiguration).equipSelection(weaponDefinition);
      final JsonObject jsonObject6;
      final JsonObject jsonObject5 = jsonObject6 = new JsonObject();
      (jsonObject5).addProperty("mode", ((weaponInspectSelection).mode()).name());
      (jsonObject5)
          .addProperty(
              "specialProbability",
              (Number) Double.valueOf((weaponInspectSelection).specialProbability()));
      (jsonObject4).add((weaponDefinition).itemIdentifier(), (JsonElement) jsonObject5);
    }
    (jsonObject).add("equip", (JsonElement) jsonObject4);
    try {
      Files.createDirectories(
          (ConfigurationStore.path).getParent(), (FileAttribute<?>[]) new FileAttribute[0]);
      Files.writeString(
          ConfigurationStore.path,
          (CharSequence)
              (((new GsonBuilder()).setPrettyPrinting()).create()).toJson((JsonElement) jsonObject),
          StandardCharsets.UTF_8,
          new OpenOption[0]);
      ConfigurationStore.currentConfiguration = modConfiguration;
    } catch (final IOException cause) {
      throw new IllegalStateException("Failed to save Block Delta settings", cause);
    }
  }
}

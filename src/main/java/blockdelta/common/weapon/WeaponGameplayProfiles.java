//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class WeaponGameplayProfiles {
  private static final double REACH_MULTIPLIER = 2.0;
  private static final double VOLUME_MULTIPLIER = 1.2;
  private static final WeaponProfiles weaponProfiles;
  private static final Map<String, WeaponGameplayDefinition> allProfiles;

  public static Map<String, WeaponGameplayDefinition> allProfiles() {
    return WeaponGameplayProfiles.allProfiles;
  }

  private static WeaponGameplayDefinition parseProfile(
      final JsonObject jsonObject, final WeaponGameplayDefinition weaponGameplayDefinition) {
    final ArrayList attacks = new ArrayList();
    final Iterator iterator = ((jsonObject).getAsJsonArray("attacks")).iterator();
    while ((iterator).hasNext()) {
      final JsonObject asJsonObject = ((JsonElement) (iterator).next()).getAsJsonObject();
      (attacks)
          .add(
              new MeleeAttackDefinition(
                  ((asJsonObject).get("stage")).getAsInt(),
                  ((asJsonObject).get("damage")).getAsDouble(),
                  ((asJsonObject).get("reach")).getAsDouble() * 2.0,
                  ((asJsonObject).get("radius")).getAsDouble() * 1.2,
                  ((asJsonObject).get("width")).getAsDouble() * 1.2,
                  ((asJsonObject).get("height")).getAsDouble() * 1.2,
                  ((asJsonObject).get("castTime")).getAsDouble(),
                  ((asJsonObject).get("backswingTime")).getAsDouble(),
                  ((asJsonObject).get("duration")).getAsDouble()));
    }
    return new WeaponGameplayDefinition(
        (jsonObject).has("name")
            ? ((jsonObject).get("name")).getAsString()
            : (weaponGameplayDefinition).name(),
        (jsonObject).has("lore")
            ? ((jsonObject).get("lore")).getAsString()
            : (weaponGameplayDefinition).lore(),
        (jsonObject).has("fireInterval")
            ? ((jsonObject).get("fireInterval")).getAsDouble()
            : (weaponGameplayDefinition).fireInterval(),
        (jsonObject).has("equipTime")
            ? ((jsonObject).get("equipTime")).getAsDouble()
            : (weaponGameplayDefinition).equipTime(),
        attacks,
        (jsonObject).has("stageIntervalsOnly")
            ? ((jsonObject).get("stageIntervalsOnly")).getAsBoolean()
            : (weaponGameplayDefinition != null
                && (weaponGameplayDefinition).stageIntervalsOnly()));
  }

  static {
    weaponProfiles = loadProfiles();
    allProfiles = (WeaponGameplayProfiles.weaponProfiles).profiles();
  }

  public static WeaponGameplayDefinition profileForForm(final String s, final String s2) {
    final Map<String, WeaponGameplayDefinition> map =
        WeaponGameplayProfiles.weaponProfiles.states().get(s);
    final WeaponGameplayDefinition weaponGameplayDefinition =
        (map == null) ? null : ((WeaponGameplayDefinition) ((Map) map).get(s2));
    if (weaponGameplayDefinition == null) {
      throw new IllegalArgumentException("缺少武器状态数值：" + s + "/" + s2);
    }
    return weaponGameplayDefinition;
  }

  private WeaponGameplayProfiles() {}

  public static WeaponGameplayDefinition profile(final String s) {
    final WeaponGameplayDefinition weaponGameplayDefinition =
        (WeaponGameplayProfiles.allProfiles).get(s);
    if (weaponGameplayDefinition == null) {
      throw new IllegalArgumentException("缺少武器数值：" + s);
    }
    return weaponGameplayDefinition;
  }

  private static WeaponProfiles loadProfiles() {
    try (final InputStream open =
            ProtectedResources.open(
                (Class) WeaponGameplayProfiles.class, "/assets/blockdelta/weapon/profiles.json");
        final InputStreamReader inputStreamReader =
            new InputStreamReader(open, StandardCharsets.UTF_8)) {
      final JsonObject asJsonObject =
          JsonParser.parseReader((Reader) inputStreamReader).getAsJsonObject();
      if (asJsonObject.get("schemaVersion").getAsInt() != 1) {
        throw new IllegalArgumentException("武器数值格式错误");
      }
      final HashMap map = new HashMap();
      final HashMap map2 = new HashMap();
      for (final Map.Entry entry : asJsonObject.getAsJsonObject("weapons").entrySet()) {
        final JsonObject asJsonObject2 = ((JsonElement) entry.getValue()).getAsJsonObject();
        final WeaponGameplayDefinition profile = parseProfile(asJsonObject2, null);
        map.put(entry.getKey(), profile);
        if (asJsonObject2.has("extraStates")) {
          final HashMap<String, WeaponGameplayDefinition> map3 =
              new HashMap<String, WeaponGameplayDefinition>();
          for (final Map.Entry entry2 : asJsonObject2.getAsJsonObject("extraStates").entrySet()) {
            if (((JsonElement) entry2.getValue()).isJsonObject()
                && ((JsonElement) entry2.getValue()).getAsJsonObject().has("attacks")) {
              map3.put(
                  (String) entry2.getKey(),
                  parseProfile(((JsonElement) entry2.getValue()).getAsJsonObject(), profile));
            }
          }
          map2.put(entry.getKey(), Map.copyOf((Map<?, ?>) map3));
        }
      }
      return new WeaponProfiles(
          Map.copyOf((Map<? extends String, ? extends WeaponGameplayDefinition>) map),
          Map.copyOf(
              (Map<? extends String, ? extends Map<String, WeaponGameplayDefinition>>) map2));
    } catch (final Exception cause) {
      throw new IllegalStateException("武器数值加载失败", cause);
    }
  }
}

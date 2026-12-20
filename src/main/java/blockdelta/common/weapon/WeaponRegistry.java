//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class WeaponRegistry {
  public static final WeaponDefinition W07;
  public static final WeaponDefinition W01;
  public static final WeaponDefinition W05;
  public static final WeaponDefinition W12;
  public static final WeaponDefinition W06;
  public static final WeaponDefinition W09;
  public static final WeaponDefinition W13;
  public static final WeaponDefinition W19;
  public static final WeaponDefinition W15;
  public static final WeaponDefinition W14;
  public static final WeaponDefinition W16;
  public static final List<WeaponDefinition> weapons;
  private static final Map<String, WeaponDefinition> weaponByName;
  public static final WeaponDefinition W17;
  public static final WeaponDefinition W18;
  public static final WeaponDefinition W08;
  public static final WeaponDefinition W04;
  public static final WeaponDefinition W03;
  public static final WeaponDefinition W11;
  public static final WeaponDefinition W10;
  public static final WeaponDefinition W02;
  public static final String MOD_ID = "blockdelta";

  public static List<WeaponDefinition> weapons() {
    return WeaponRegistry.weapons;
  }

  public static WeaponDefinition findWeapon(final String s) {
    return (WeaponRegistry.weaponByName).get(s);
  }

  static {
    W01 = new WeaponDefinition("w01", "w01");
    W02 = new WeaponDefinition("w02", "w02");
    W03 = new WeaponDefinition("w03", "w03");
    W04 = new WeaponDefinition("w04", "w04");
    W05 = new WeaponDefinition("w05", "w05");
    W06 = new WeaponDefinition("w06", "w06");
    W07 = new WeaponDefinition("w07", "w07");
    W08 = new WeaponDefinition("w08", "w08");
    W09 = new WeaponDefinition("w09", "w09");
    W10 = new WeaponDefinition("w10", "w10");
    W11 = new WeaponDefinition("w11", "w11");
    W12 = new WeaponDefinition("w12", "w12", 1);
    W13 = new WeaponDefinition("w13", "w13", 1);
    W14 = new WeaponDefinition("w14", "w14");
    W15 = new WeaponDefinition("w15", "w15");
    W16 = new WeaponDefinition("w16", "w16");
    W17 = new WeaponDefinition("w17", "w17");
    W18 = new WeaponDefinition("w18", "w18");
    W19 = new WeaponDefinition("w19", "w19");
    weapons =
        List.of(
            (WeaponDefinition[])
                (Object[])
                    new WeaponDefinition[] {
                      WeaponRegistry.W01,
                      WeaponRegistry.W02,
                      WeaponRegistry.W03,
                      WeaponRegistry.W04,
                      WeaponRegistry.W05,
                      WeaponRegistry.W06,
                      WeaponRegistry.W07,
                      WeaponRegistry.W08,
                      WeaponRegistry.W09,
                      WeaponRegistry.W10,
                      WeaponRegistry.W11,
                      WeaponRegistry.W12,
                      WeaponRegistry.W13,
                      WeaponRegistry.W14,
                      WeaponRegistry.W15,
                      WeaponRegistry.W16,
                      WeaponRegistry.W17,
                      WeaponRegistry.W18,
                      WeaponRegistry.W19
                    });
    weaponByName =
        weapons.stream()
            .collect(
                Collectors.toUnmodifiableMap(WeaponDefinition::identifier, Function.identity()));
  }

  private WeaponRegistry() {}
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class WeaponTooltipFormatter {
  private static final FontDescription fontDescription;

  public static List<Component> appendWeaponTooltip(
      final ItemStack itemStack, final List<Component> c) {
    if ((c).isEmpty() || (itemStack).isEmpty()) {
      return c;
    }
    final String string =
        (((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
            .toString();
    final MedicalItemType forIdentifier = MedicalItemType.forIdentifier(string);
    final WeaponDefinition weapon = WeaponRegistry.findWeapon(string);
    final int n =
        (forIdentifier != null)
            ? (forIdentifier).rarity()
            : ((weapon != null) ? (weapon).weaponIndex() : 0);
    final int n3 =
        switch (n) {
          case 3 -> 7057873;
          case 1 -> 16777215;
          case 5 -> 15772254;
          case 4 -> 11111635;
          default -> -1;
          case 2 -> 6800239;
        };
    if (n3 == -1) {
      return c;
    }
    final String string2 = ((c).get(0)).getString();
    if ((string2).length() >= 2
        && (string2).charAt(0) >= ''
        && (string2).charAt(0) <= ''
        && (string2).charAt(1) == ' ') {
      return c;
    }
    final MutableComponent withStyle =
        (Component.literal(String.valueOf((char) (57344 + n))))
            .withStyle(
                (((Style.EMPTY).withFont(WeaponTooltipFormatter.fontDescription)).withColor(n3))
                    .withItalic(Boolean.FALSE));
    final ArrayList list2;
    final ArrayList list = list2 = new ArrayList(c);
    ((List) list)
        .set(
            0,
            (((Component.empty()).append((Component) withStyle)).append(" ")).append((c).get(0)));
    return (List<Component>) list;
  }

  static {
    fontDescription =
        (FontDescription)
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("blockdelta", "quality"));
  }

  private WeaponTooltipFormatter() {}
}

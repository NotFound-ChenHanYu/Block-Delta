//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class WeaponItem extends Item {
  private final WeaponDefinition weapon;

  public Component getName(final ItemStack itemStack) {
    return (Component)
        ((super.getName(itemStack)).copy())
            .withStyle(
                (((this.weapon).weaponIndex() == 1) ? ChatFormatting.WHITE : ChatFormatting.GOLD));
  }

  public void appendHoverText(
      final ItemStack itemStack,
      final Item.TooltipContext tooltipContext,
      final TooltipDisplay tooltipDisplay,
      final Consumer<Component> consumer,
      final TooltipFlag tooltipFlag) {
    final WeaponGameplayDefinition gameplay = (this.weapon).gameplay();
    if (!((gameplay).lore()).isBlank()) {
      (consumer)
          .accept(
              (Component)
                  (Component.translatableWithFallback(
                          ("blockdelta.lore." + (this.weapon).weaponId()), (gameplay).lore()))
                      .withStyle(
                          new ChatFormatting[] {ChatFormatting.GRAY, ChatFormatting.ITALIC}));
    }
    (consumer)
        .accept(
            (Component)
                (Component.translatable(
                        "blockdelta.tooltip.damage", new Object[] {(gameplay).attackSummary()}))
                    .withStyle(ChatFormatting.GRAY));
    final MutableComponent empty = Component.empty();
    final Iterator<String> iterator = ((gameplay).attackSpeedLabels()).iterator();
    while ((iterator).hasNext()) {
      final String s = (iterator).next();
      if (!((List) (empty).getSiblings()).isEmpty()) {
        (empty).append("，");
      }
      (empty).append((Component) Component.translatable(s));
    }
    (consumer)
        .accept(
            (Component)
                (Component.translatable("blockdelta.tooltip.speed", new Object[] {empty}))
                    .withStyle(ChatFormatting.GRAY));
    final MutableComponent empty2 = Component.empty();
    final Iterator<String> iterator2 = ((gameplay).attackRangeLabels()).iterator();
    while ((iterator2).hasNext()) {
      final String s2 = (iterator2).next();
      if (!((List) (empty2).getSiblings()).isEmpty()) {
        (empty2).append("，");
      }
      (empty2).append((Component) Component.translatable(s2));
    }
    (consumer)
        .accept(
            (Component)
                (Component.translatable("blockdelta.tooltip.range", new Object[] {empty2}))
                    .withStyle(ChatFormatting.GRAY));
  }

  public WeaponItem(final WeaponDefinition weapon, final Item.Properties properties) {
    super(properties.stacksTo(1));
    this.weapon = weapon;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.WeaponTooltipFormatter;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemStack.class})
public abstract class ItemStackTooltipMixin {
  @Inject(
      method = {"getTooltipLines"},
      at = {@At("RETURN")},
      cancellable = true)
  private void appendWeaponTooltip(
      final Item.TooltipContext tooltipContext,
      final Player player,
      final TooltipFlag tooltipFlag,
      final CallbackInfoReturnable<List<Component>> callbackInfoReturnable) {
    callbackInfoReturnable.setReturnValue(
        WeaponTooltipFormatter.appendWeaponTooltip(
            (ItemStack) (Object) this,
            (List<Component>) (List) callbackInfoReturnable.getReturnValue()));
  }
}

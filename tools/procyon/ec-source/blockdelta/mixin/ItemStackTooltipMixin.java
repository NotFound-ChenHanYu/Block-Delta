// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.WeaponTooltipFormatter;
import net.minecraft.network.chat.Component;
import java.util.List;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ ItemStack.class })
public abstract class ItemStackTooltipMixin
{
    @Inject(method = { "getTooltipLines" }, at = { @At("RETURN") }, cancellable = true)
    private void IlI1ILilL1iLILLLlIIL(final Item.TooltipContext tooltipContext, final Player player, final TooltipFlag tooltipFlag, final CallbackInfoReturnable<List<Component>> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue((Object)WeaponTooltipFormatter.appendWeaponTooltip(this, (List<Component>)(List)callbackInfoReturnable.getReturnValue()));
    }
}

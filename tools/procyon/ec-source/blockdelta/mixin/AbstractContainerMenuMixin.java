// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.server.level.ServerPlayer;
import blockdelta.common.weapon.WeaponInventoryGuard;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ AbstractContainerMenu.class })
public abstract class AbstractContainerMenuMixin
{
    @Inject(method = { "clicked" }, at = { @At("HEAD") }, cancellable = true)
    private void protectWeaponInventoryAction(final int n, final int n2, final ContainerInput containerInput, final Player player, final CallbackInfo callbackInfo) {
        final AbstractContainerMenu abstractContainerMenu = (AbstractContainerMenu)this;
        if (!WeaponInventoryGuard.shouldBlockInventoryClick(abstractContainerMenu, n, n2, containerInput, player)) {
            return;
        }
        if (player instanceof ServerPlayer) {
            abstractContainerMenu.broadcastFullState();
        }
        callbackInfo.cancel();
    }
}

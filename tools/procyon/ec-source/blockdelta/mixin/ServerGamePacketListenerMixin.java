// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import blockdelta.common.weapon.WeaponInventoryGuard;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.common.weapon.ServerWeaponHooks;
import blockdelta.common.weapon.ServerMeleeCombat;
import blockdelta.common.weapon.WeaponItemIdentity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ ServerGamePacketListenerImpl.class })
public abstract class ServerGamePacketListenerMixin
{
    @Shadow
    public ServerPlayer player;
    
    @Inject(method = { "handleSetCarriedItem" }, at = { @At("TAIL") })
    private void onCarriedItemChanged(final ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket, final CallbackInfo callbackInfo) {
        WeaponItemIdentity.ll1I1I1lliIiIlllIL1i(this.player);
        ServerMeleeCombat.ILliILL1LlIiIL1L1L1L(this.player);
        ServerWeaponHooks.IilIlLiIllLIILiLliLI(this.player);
    }
    
    @Inject(method = { "handleSetCreativeModeSlot" }, at = { @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundSetCreativeModeSlotPacket;slotNum()S", ordinal = 0) }, cancellable = true)
    private void protectCreativeWeaponSlot(final ServerboundSetCreativeModeSlotPacket serverboundSetCreativeModeSlotPacket, final CallbackInfo callbackInfo) {
        if (WeaponInventoryGuard.shouldBlockSlotChange(this.player.inventoryMenu, (int)serverboundSetCreativeModeSlotPacket.slotNum(), (Player)this.player) && WeaponInventoryGuard.isProtectedWeapon(serverboundSetCreativeModeSlotPacket.itemStack())) {
            this.player.inventoryMenu.broadcastFullState();
            callbackInfo.cancel();
        }
    }
    
    @Inject(method = { "handlePlayerAction" }, at = { @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket;getAction()Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;", ordinal = 0) }, cancellable = true)
    private void protectOffhandSwap(final ServerboundPlayerActionPacket serverboundPlayerActionPacket, final CallbackInfo callbackInfo) {
        if (serverboundPlayerActionPacket.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND && WeaponInventoryGuard.isProtectedWeapon(this.player.getMainHandItem())) {
            this.player.containerMenu.broadcastFullState();
            if (this.player.containerMenu != this.player.inventoryMenu) {
                this.player.inventoryMenu.broadcastFullState();
            }
            callbackInfo.cancel();
        }
    }
    
    @Inject(method = { "handlePlayerAction" }, at = { @At("RETURN") })
    private void onPlayerAction(final ServerboundPlayerActionPacket serverboundPlayerActionPacket, final CallbackInfo callbackInfo) {
        WeaponItemIdentity.ll1I1I1lliIiIlllIL1i(this.player);
        ServerMeleeCombat.ILliILL1LlIiIL1L1L1L(this.player);
        ServerWeaponHooks.IilIlLiIllLIILiLliLI(this.player);
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.ClientPlayerHooks;
import blockdelta.client.BlockDeltaClient;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ Minecraft.class })
public abstract class MinecraftMixin
{
    @Shadow
    public MultiPlayerGameMode gameMode;
    
    @Inject(method = { "startAttack" }, at = { @At("HEAD") }, cancellable = true)
    private void handleWeaponAttack(final CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (!BlockDeltaClient.animationController.ll11IIIl1iLIiLILllII()) {
            ClientPlayerHooks.IiiI1lLiIi11iilII11I();
            return;
        }
        BlockDeltaClient.animationController.I1iIL1LLLLiiiIillIii();
        BlockDeltaClient.animationController.ILL1ilLl1lLLII1I1l1L();
        callbackInfoReturnable.setReturnValue((Object)Boolean.valueOf(false));
    }
    
    @Inject(method = { "continueAttack" }, at = { @At("HEAD") }, cancellable = true)
    private void suppressWeaponBlockBreaking(final boolean b, final CallbackInfo callbackInfo) {
        if (!BlockDeltaClient.animationController.ll11IIIl1iLIiLILllII()) {
            return;
        }
        if (this.gameMode != null) {
            this.gameMode.stopDestroyBlock();
        }
        callbackInfo.cancel();
    }
}

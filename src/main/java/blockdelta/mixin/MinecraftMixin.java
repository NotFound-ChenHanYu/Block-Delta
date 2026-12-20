//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.BlockDeltaClient;
import blockdelta.client.ClientPlayerHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Minecraft.class})
public abstract class MinecraftMixin {
  @Shadow public MultiPlayerGameMode gameMode;

  @Inject(
      method = {"startAttack"},
      at = {@At("HEAD")},
      cancellable = true)
  private void handleWeaponAttack(final CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
    if (!BlockDeltaClient.animationController.suppressVanillaAttack()) {
      ClientPlayerHooks.attack();
      return;
    }
    BlockDeltaClient.animationController.attack();
    BlockDeltaClient.animationController.hasActiveWeapon();
    callbackInfoReturnable.setReturnValue(false);
  }

  @Inject(
      method = {"continueAttack"},
      at = {@At("HEAD")},
      cancellable = true)
  private void suppressWeaponBlockBreaking(final boolean b, final CallbackInfo callbackInfo) {
    if (!BlockDeltaClient.animationController.suppressVanillaAttack()) {
      return;
    }
    if (this.gameMode != null) {
      this.gameMode.stopDestroyBlock();
    }
    callbackInfo.cancel();
  }
}

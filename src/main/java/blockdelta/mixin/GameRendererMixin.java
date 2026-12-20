//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.BlockDeltaClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
  @Shadow
  private void bobView(final CameraRenderState cameraRenderState, final PoseStack poseStack) {
    throw new AssertionError();
  }

  @Redirect(
      method = {"renderItemInHand"},
      at = {
        @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
      })
  private void suppressWeaponViewBobbing(
      final GameRenderer gameRenderer,
      final CameraRenderState cameraRenderState,
      final PoseStack poseStack) {
    if (BlockDeltaClient.animationController.animationTime() <= 0.0) {
      this.bobView(cameraRenderState, poseStack);
    }
  }
}

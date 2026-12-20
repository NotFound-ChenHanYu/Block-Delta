// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import blockdelta.client.BlockDeltaClient;
import org.spongepowered.asm.mixin.Shadow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ GameRenderer.class })
public abstract class GameRendererMixin
{
    @Shadow
    private void bobView(final CameraRenderState cameraRenderState, final PoseStack poseStack) {
        throw new AssertionError();
    }
    
    @Redirect(method = { "renderItemInHand" }, at = { @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V") })
    private void iIILIIi111iLLIl1l1ii(final GameRenderer gameRenderer, final CameraRenderState cameraRenderState, final PoseStack poseStack) {
        if (BlockDeltaClient.animationController.i1Li1lLI1i1iil1ll1IL() <= 0.0) {
            this.bobView(cameraRenderState, poseStack);
        }
    }
}

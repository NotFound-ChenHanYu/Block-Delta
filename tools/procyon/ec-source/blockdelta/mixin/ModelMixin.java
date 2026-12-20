// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.render.DeformedArmorModel;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ Model.class })
public abstract class ModelMixin
{
    @Inject(method = { "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V" }, at = { @At("HEAD") }, cancellable = true)
    private void renderDeformedArmor(final PoseStack poseStack, final VertexConsumer vertexConsumer, final int n, final int n2, final int n3, final CallbackInfo callbackInfo) {
        if (this instanceof final DeformedArmorModel deformedArmorModel) {
            deformedArmorModel.renderArmor(poseStack, vertexConsumer, n, n2, n3);
            callbackInfo.cancel();
        }
    }
}

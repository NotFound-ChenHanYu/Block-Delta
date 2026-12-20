//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.render.DeformedArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Model.class})
public abstract class ModelMixin {
  @Inject(
      method = {
        "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"
      },
      at = {@At("HEAD")},
      cancellable = true)
  private void renderDeformedArmor(
      final PoseStack poseStack,
      final VertexConsumer vertexConsumer,
      final int n,
      final int n2,
      final int n3,
      final CallbackInfo callbackInfo) {
    if ((Object) this instanceof final DeformedArmorModel deformedArmorModel) {
      deformedArmorModel.renderArmor(poseStack, vertexConsumer, n, n2, n3);
      callbackInfo.cancel();
    }
  }
}

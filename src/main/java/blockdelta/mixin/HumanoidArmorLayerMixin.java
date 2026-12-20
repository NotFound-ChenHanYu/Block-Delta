//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.render.DeformedArmorModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({HumanoidArmorLayer.class})
public abstract class HumanoidArmorLayerMixin {
  @Redirect(
      method = {"renderArmorPiece"},
      at = {
        @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;II)V")
      })
  private void renderCustomArmorModel(
      final EquipmentLayerRenderer equipmentLayerRenderer,
      final EquipmentClientInfo.LayerType layerType,
      final ResourceKey<EquipmentAsset> resourceKey,
      final Model model,
      final Object o,
      final ItemStack itemStack,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2) {
    equipmentLayerRenderer.renderLayers(
        layerType,
        (ResourceKey) resourceKey,
        (Model) DeformedArmorModel.adaptArmorModel((Model<?>) model, o, itemStack),
        o,
        itemStack,
        poseStack,
        submitNodeCollector,
        n,
        n2);
  }
}

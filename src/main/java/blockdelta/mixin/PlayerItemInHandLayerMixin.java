//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.animation.WeaponRenderStateAccess;
import blockdelta.client.render.PlayerWeaponRenderState;
import blockdelta.client.render.WeaponMeshRenderer;
import blockdelta.common.BlockDeltaMod;
import blockdelta.common.medical.MedicalItemType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerItemInHandLayer.class})
public abstract class PlayerItemInHandLayerMixin
    extends RenderLayer<AvatarRenderState, PlayerModel> {
  protected PlayerItemInHandLayerMixin(
      final RenderLayerParent<AvatarRenderState, PlayerModel> renderLayerParent) {
    super((RenderLayerParent) renderLayerParent);
  }

  @Inject(
      method = {"submitArmWithItem"},
      at = {@At("HEAD")},
      cancellable = true)
  private void renderAnimatedWeapon(
      final AvatarRenderState avatarRenderState,
      final ItemStackRenderState itemStackRenderState,
      final ItemStack itemStack,
      final HumanoidArm humanoidArm,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final CallbackInfo callbackInfo) {
    final PlayerWeaponRenderState blockdeltaWeaponRenderState =
        ((WeaponRenderStateAccess) avatarRenderState).blockdeltaWeaponRenderState();
    if (blockdeltaWeaponRenderState == null || !blockdeltaWeaponRenderState.overrideArms()) {
      return;
    }
    if (MedicalItemType.forIdentifier("blockdelta:" + blockdeltaWeaponRenderState.pose().weaponId())
            != null
        && humanoidArm == avatarRenderState.mainArm) {
      callbackInfo.cancel();
      return;
    }
    final boolean b =
        blockdeltaWeaponRenderState.weapon() != null
            && humanoidArm
                == (blockdeltaWeaponRenderState.offhand()
                    ? avatarRenderState.mainArm.getOpposite()
                    : avatarRenderState.mainArm)
            && itemStack.getItem()
                == BlockDeltaMod.itemByName.get(blockdeltaWeaponRenderState.weapon().identifier());
    poseStack.pushPose();
    try {
      if (b) {
        ((PlayerModel) (Object) this.getParentModel()).root().translateAndRotate(poseStack);
        poseStack.mulPose((Matrix4fc) blockdeltaWeaponRenderState.pose().weaponTransform());
        WeaponMeshRenderer.renderWeapon(
            blockdeltaWeaponRenderState.weapon(),
            blockdeltaWeaponRenderState.meshes(),
            blockdeltaWeaponRenderState.material(),
            poseStack,
            submitNodeCollector,
            n,
            OverlayTexture.NO_OVERLAY,
            avatarRenderState.outlineColor);
      } else if (!itemStackRenderState.isEmpty()) {
        ((PlayerModel) (Object) this.getParentModel())
            .translateToHand(avatarRenderState, humanoidArm, poseStack);
        poseStack.mulPose((Matrix4fc) new Matrix4f().rotateX(-1.5707964f).rotateY(3.1415927f));
        poseStack.translate(
            ((humanoidArm == HumanoidArm.RIGHT) ? 1.0f : -1.0f) / 16.0f, 0.125f, -0.625f);
        itemStackRenderState.submit(
            poseStack,
            submitNodeCollector,
            n,
            OverlayTexture.NO_OVERLAY,
            avatarRenderState.outlineColor);
      }
    } finally {
      poseStack.popPose();
    }
    callbackInfo.cancel();
  }
}

// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.render.PlayerWeaponRenderState;
import org.joml.Matrix4f;
import blockdelta.client.render.WeaponMeshRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4fc;
import blockdelta.common.BlockDeltaMod;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.client.animation.WeaponRenderStateAccess;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

@Mixin({ PlayerItemInHandLayer.class })
public abstract class PlayerItemInHandLayerMixin extends RenderLayer<AvatarRenderState, PlayerModel>
{
    protected PlayerItemInHandLayerMixin(final RenderLayerParent<AvatarRenderState, PlayerModel> renderLayerParent) {
        super((RenderLayerParent)renderLayerParent);
    }
    
    @Inject(method = { "submitArmWithItem" }, at = { @At("HEAD") }, cancellable = true)
    private void iLlLLiLII1iL1iiilill(final AvatarRenderState avatarRenderState, final ItemStackRenderState itemStackRenderState, final ItemStack itemStack, final HumanoidArm humanoidArm, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final CallbackInfo callbackInfo) {
        final PlayerWeaponRenderState blockdeltaWeaponRenderState = ((WeaponRenderStateAccess)avatarRenderState).blockdeltaWeaponRenderState();
        if (blockdeltaWeaponRenderState == null || !blockdeltaWeaponRenderState.overrideArms()) {
            return;
        }
        if (MedicalItemType.i1iIi1iLilIillLLIILl("blockdelta:" + blockdeltaWeaponRenderState.pose().IiLliILiil1LiLLiLl1L()) != null && humanoidArm == avatarRenderState.mainArm) {
            callbackInfo.cancel();
            return;
        }
        final boolean b = blockdeltaWeaponRenderState.weapon() != null && humanoidArm == (blockdeltaWeaponRenderState.offhand() ? avatarRenderState.mainArm.getOpposite() : avatarRenderState.mainArm) && itemStack.getItem() == BlockDeltaMod.itemByName.get(blockdeltaWeaponRenderState.weapon().defaultForm());
        poseStack.pushPose();
        try {
            if (b) {
                ((PlayerModel)this.getParentModel()).root().translateAndRotate(poseStack);
                poseStack.mulPose((Matrix4fc)blockdeltaWeaponRenderState.pose().iL111ilLiLLiIli1L1li());
                WeaponMeshRenderer.IlI1iI1IL11i1I1IiIi1(blockdeltaWeaponRenderState.weapon(), blockdeltaWeaponRenderState.meshes(), blockdeltaWeaponRenderState.material(), poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, avatarRenderState.outlineColor);
            }
            else if (!itemStackRenderState.isEmpty()) {
                ((PlayerModel)this.getParentModel()).translateToHand(avatarRenderState, humanoidArm, poseStack);
                poseStack.mulPose((Matrix4fc)new Matrix4f().rotateX(-1.5707964f).rotateY(3.1415927f));
                poseStack.translate(((humanoidArm == HumanoidArm.RIGHT) ? 1.0f : -1.0f) / 16.0f, 0.125f, -0.625f);
                itemStackRenderState.submit(poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, avatarRenderState.outlineColor);
            }
        }
        finally {
            poseStack.popPose();
        }
        callbackInfo.cancel();
    }
}

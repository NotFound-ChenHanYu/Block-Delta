// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.joml.Matrix4fc;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.render.PlayerWeaponRenderState;
import blockdelta.client.model.ModelPartMeshExtractor;
import blockdelta.client.animation.PronePoseTransform;
import blockdelta.client.animation.WeaponRenderStateAccess;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Vector3f;
import blockdelta.client.animation.PlayerPose;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.model.player.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import blockdelta.client.animation.PoseOverrideAccess;

@Mixin({ PlayerModel.class })
public abstract class PlayerModelMixin implements PoseOverrideAccess
{
    @Unique
    private boolean liIIllI1LLIiilILiL11;
    
    @Unique
    private static void applyPartTransform(final ModelPart modelPart, final PlayerPose.lLlLlLilii1ll1ILIiil lLlLlLilii1ll1ILIiil) {
        final Vector3f translation = lLlLlLilii1ll1ILIiil.translation();
        final Vector3f eulerAnglesZYX = lLlLlLilii1ll1ILIiil.rotation().getEulerAnglesZYX(new Vector3f());
        final Vector3f scale = lLlLlLilii1ll1ILIiil.scale();
        modelPart.setPos(translation.x, translation.y, translation.z);
        modelPart.setRotation(eulerAnglesZYX.x, eulerAnglesZYX.y, eulerAnglesZYX.z);
        modelPart.xScale = scale.x;
        modelPart.yScale = scale.y;
        modelPart.zScale = scale.z;
    }
    
    @Inject(method = { "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V" }, at = { @At("TAIL") })
    private void applyWeaponPose(final AvatarRenderState avatarRenderState, final CallbackInfo callbackInfo) {
        final PlayerModel playerModel = (PlayerModel)this;
        playerModel.rightArm.skipDraw = false;
        playerModel.leftArm.skipDraw = false;
        playerModel.rightLeg.skipDraw = false;
        playerModel.leftLeg.skipDraw = false;
        playerModel.rightSleeve.skipDraw = false;
        playerModel.leftSleeve.skipDraw = false;
        playerModel.rightPants.skipDraw = false;
        playerModel.leftPants.skipDraw = false;
        final PlayerWeaponRenderState blockdeltaWeaponRenderState = ((WeaponRenderStateAccess)avatarRenderState).blockdeltaWeaponRenderState();
        if (blockdeltaWeaponRenderState == null) {
            return;
        }
        final PlayerPose pose = blockdeltaWeaponRenderState.pose();
        applyPartTransform(playerModel.head, PronePoseTransform.applyProneRotation(pose.i1IiiliI1iL1LiLLlllI(), avatarRenderState.yRot, avatarRenderState.xRot));
        applyPartTransform(playerModel.body, pose.Il1ILLi1LLLlLll11iLl());
        applyPartTransform(playerModel.rightLeg, pose.I1lLiLI1l1LiiiilIiiI());
        applyPartTransform(playerModel.leftLeg, pose.IlILlIlLl111lIIIIl1I());
        applyPartTransform(playerModel.rightPants, pose.I1lLiLI1l1LiiiilIiiI());
        applyPartTransform(playerModel.leftPants, pose.IlILlIlLl111lIIIIl1I());
        if (blockdeltaWeaponRenderState.overrideArms()) {
            applyPartTransform(playerModel.rightArm, pose.iILliiLLl1lILIL11llI());
            applyPartTransform(playerModel.leftArm, pose.illLiLIlLlLLLi1liIIL());
        }
        if (this.liIIllI1LLIiilILiL11) {
            playerModel.rightArm.skipDraw = (blockdeltaWeaponRenderState.overrideArms() && ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightArm, true) != null);
            playerModel.leftArm.skipDraw = (blockdeltaWeaponRenderState.overrideArms() && ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftArm, true) != null);
            playerModel.rightSleeve.skipDraw = (blockdeltaWeaponRenderState.overrideArms() && ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightSleeve, true) != null);
            playerModel.leftSleeve.skipDraw = (blockdeltaWeaponRenderState.overrideArms() && ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftSleeve, true) != null);
            playerModel.rightLeg.skipDraw = (ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightLeg, false) != null);
            playerModel.leftLeg.skipDraw = (ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftLeg, false) != null);
            playerModel.rightPants.skipDraw = (ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightPants, false) != null);
            playerModel.leftPants.skipDraw = (ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftPants, false) != null);
        }
    }
    
    @Override
    public void restorePoseOverride() {
        this.liIIllI1LLIiilILiL11 = true;
    }
    
    @Inject(method = { "translateToHand" }, at = { @At("HEAD") }, cancellable = true)
    private void applyWeaponHandTransform(final AvatarRenderState avatarRenderState, final HumanoidArm humanoidArm, final PoseStack poseStack, final CallbackInfo callbackInfo) {
        final PlayerWeaponRenderState blockdeltaWeaponRenderState = ((WeaponRenderStateAccess)avatarRenderState).blockdeltaWeaponRenderState();
        if (blockdeltaWeaponRenderState != null && blockdeltaWeaponRenderState.overrideArms()) {
            ((PlayerModel)this).root().translateAndRotate(poseStack);
            poseStack.mulPose((Matrix4fc)blockdeltaWeaponRenderState.pose().lli1lLlIiilLIil1iLii((humanoidArm == HumanoidArm.RIGHT) ? PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_FOREARM : PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_FOREARM).lL11I1iI11i1Li1i1liI());
            poseStack.translate(((humanoidArm == HumanoidArm.RIGHT) ? 1.0f : -1.0f) / 16.0f, -0.25f, 0.125f);
            callbackInfo.cancel();
        }
    }
}

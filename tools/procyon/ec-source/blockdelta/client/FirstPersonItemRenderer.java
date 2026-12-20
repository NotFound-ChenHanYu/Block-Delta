// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client;

import blockdelta.common.medical.MedicalAnimationController;
import blockdelta.client.model.RenderMesh;
import java.util.List;
import blockdelta.client.render.MedicalSpecialModelRenderer;
import blockdelta.client.animation.MedicalAnimationAssets;
import net.minecraft.util.Util;
import blockdelta.client.render.PlayerArmRenderer;
import blockdelta.client.render.ItemDisplayTransforms;
import blockdelta.common.config.ConfigurationStore;
import org.joml.Matrix4f;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerModelType;
import blockdelta.client.render.WeaponRenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.player.AbstractClientPlayer;
import blockdelta.client.animation.WeaponAssets;
import blockdelta.client.render.WeaponMeshRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4fc;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import blockdelta.client.model.WeaponRenderData;
import net.minecraft.world.InteractionHand;

public final class FirstPersonItemRenderer
{
    public static void iiLIiI11LLiIIIl1iill(final FirstPersonItemRenderer.lI1LI1l1LLIi1ii11lL1 li1LI1l1LLIi1ii11lL1, final InteractionHand interactionHand, final WeaponRenderData weaponRenderData, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n) {
        if (weaponRenderData == null) {
            return;
        }
        final WeaponAssets.iI1I1lIiILi1ILii1lIi hands = weaponRenderData.hands();
        final HumanoidArm humanoidArm = (interactionHand == InteractionHand.MAIN_HAND) ? li1LI1l1LLIi1ii11lL1.mainArm : li1LI1l1LLIi1ii11lL1.mainArm.getOpposite();
        poseStack.pushPose();
        poseStack.scale(-1.0f, 1.0f, -1.0f);
        if (humanoidArm == HumanoidArm.LEFT) {
            poseStack.scale(-1.0f, 1.0f, 1.0f);
        }
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)hands.knife());
        WeaponMeshRenderer.iIIILLlLIIIi1iiLllL1(weaponRenderData.weapon(), weaponRenderData.meshes(), weaponRenderData.material(), poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, 0, true);
        poseStack.popPose();
        WeaponMeshRenderer.iIIILLlLIIIi1iiLllL1(weaponRenderData.weapon(), weaponRenderData.props(), weaponRenderData.material(), poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, 0, true);
        if (!li1LI1l1LLIi1ii11lL1.invisible) {
            li1L1liiI1llLiILIiLl(li1LI1l1LLIi1ii11lL1, humanoidArm, hands.rightWrist(), hands.rightForearm(), weaponRenderData.weapon().defaultAssets().palmLength(true), weaponRenderData.weapon().defaultAssets().palmRigSettings().I1ilI1lLi11iillIi1ii(true), poseStack, submitNodeCollector, n);
            if (interactionHand == InteractionHand.MAIN_HAND && li1LI1l1LLIi1ii11lL1.offhandEmpty) {
                li1L1liiI1llLiILIiLl(li1LI1l1LLIi1ii11lL1, humanoidArm.getOpposite(), hands.leftWrist(), hands.leftForearm(), weaponRenderData.weapon().defaultAssets().palmLength(false), weaponRenderData.weapon().defaultAssets().palmRigSettings().I1ilI1lLi11iillIi1ii(false), poseStack, submitNodeCollector, n);
            }
        }
        poseStack.popPose();
    }
    
    public static void l11li1IlLIlilLiilLI1(final AbstractClientPlayer abstractClientPlayer, final float n, final InteractionHand interactionHand, final ItemStack itemStack, final WeaponRenderData weaponRenderData, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n2) {
        if (weaponRenderData == null) {
            return;
        }
        iiLIiI11LLiIIIl1iill(new FirstPersonItemRenderer.lI1LI1l1LLIi1ii11lL1(WeaponRenderPipelines.iIilIIiiI1lL1LLi1Lii(abstractClientPlayer), abstractClientPlayer.getSkin().body().texturePath(), abstractClientPlayer.getMainArm(), abstractClientPlayer.getSkin().model() == PlayerModelType.SLIM, abstractClientPlayer.isInvisible(), abstractClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), abstractClientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), abstractClientPlayer.getOffhandItem().isEmpty()), interactionHand, weaponRenderData, poseStack, submitNodeCollector, n2);
    }
    
    private FirstPersonItemRenderer() {
    }
    
    private static void li1L1liiI1llLiILIiLl(final FirstPersonItemRenderer.lI1LI1l1LLIi1ii11lL1 li1LI1l1LLIi1ii11lL1, final HumanoidArm humanoidArm, final Matrix4f matrix4f, final Matrix4f matrix4f2, final float n, final float n2, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n3) {
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)ItemDisplayTransforms.Ili1Llli1i11iiL1Ili1(matrix4f, matrix4f2, humanoidArm == HumanoidArm.RIGHT, li1LI1l1LLIi1ii11lL1.slim, n2, n * (float)ConfigurationStore.load.handScale(), 0.125f));
        PlayerArmRenderer.iLliII1llliLLIII1LlI(li1LI1l1LLIi1ii11lL1.model, humanoidArm, (humanoidArm == HumanoidArm.RIGHT) ? li1LI1l1LLIi1ii11lL1.rightSleeve : li1LI1l1LLIi1ii11lL1.leftSleeve, li1LI1l1LLIi1ii11lL1.skin, poseStack, submitNodeCollector, n3);
        poseStack.popPose();
    }
    
    public static void Ili1Ii1i1LilllLiIiLi(final AbstractClientPlayer abstractClientPlayer, final float n, final InteractionHand interactionHand, final ItemStack itemStack, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n2) {
        final MedicalAnimationController medicalAnimationController = ClientPlayerHooks.medicalAnimationController;
        final double n3 = Util.getMillis() / 1000.0;
        if (!medicalAnimationController.IlLiLLLlL1LI1I1i1iiI(n3)) {
            return;
        }
        final MedicalAnimationController.iliIl1IlILiL1Ili11I1 iiiilLIiILILilIiiL11 = medicalAnimationController.IiiilLIiILILilIiiL11(n3);
        final MedicalAnimationAssets forMedicalItem = MedicalAnimationAssets.forMedicalItem(iiiilLIiILILilIiiL11.definition());
        final FirstPersonItemRenderer.lI1LI1l1LLIi1ii11lL1 li1LI1l1LLIi1ii11lL1 = new FirstPersonItemRenderer.lI1LI1l1LLIi1ii11lL1(WeaponRenderPipelines.iIilIIiiI1lL1LLi1Lii(abstractClientPlayer), abstractClientPlayer.getSkin().body().texturePath(), abstractClientPlayer.getMainArm(), abstractClientPlayer.getSkin().model() == PlayerModelType.SLIM, abstractClientPlayer.isInvisible(), abstractClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), abstractClientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), abstractClientPlayer.getOffhandItem().isEmpty());
        final WeaponAssets.iI1I1lIiILi1ILii1lIi hands = iiiilLIiILILilIiiL11.hands();
        final HumanoidArm humanoidArm = (interactionHand == InteractionHand.MAIN_HAND) ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
        poseStack.pushPose();
        poseStack.scale(-1.0f, 1.0f, -1.0f);
        if (humanoidArm == HumanoidArm.LEFT) {
            poseStack.scale(-1.0f, 1.0f, 1.0f);
        }
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)hands.knife());
        MedicalSpecialModelRenderer.Ii1liI1iLl1lllii1Lil(iiiilLIiILILilIiiL11.definition(), iiiilLIiILILilIiiL11.meshes(), poseStack, submitNodeCollector, n2, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        if (!abstractClientPlayer.isInvisible()) {
            li1L1liiI1llLiILIiLl(li1LI1l1LLIi1ii11lL1, humanoidArm, hands.rightWrist(), hands.rightForearm(), 1.0f, forMedicalItem.animationDuration(true), poseStack, submitNodeCollector, n2);
            if (interactionHand == InteractionHand.MAIN_HAND && abstractClientPlayer.getOffhandItem().isEmpty()) {
                li1L1liiI1llLiILIiLl(li1LI1l1LLIi1ii11lL1, humanoidArm.getOpposite(), hands.leftWrist(), hands.leftForearm(), 1.0f, forMedicalItem.animationDuration(false), poseStack, submitNodeCollector, n2);
            }
        }
        poseStack.popPose();
    }
}

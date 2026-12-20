//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.animation.FirstPersonHandPose;
import blockdelta.client.animation.MedicalAnimationAssets;
import blockdelta.client.model.MedicalRenderData;
import blockdelta.client.model.WeaponRenderData;
import blockdelta.client.render.ItemDisplayTransforms;
import blockdelta.client.render.MedicalSpecialModelRenderer;
import blockdelta.client.render.PlayerArmRenderer;
import blockdelta.client.render.PlayerSkinContext;
import blockdelta.client.render.WeaponMeshRenderer;
import blockdelta.client.render.WeaponRenderPipelines;
import blockdelta.common.config.ConfigurationStore;
import blockdelta.common.medical.MedicalAnimationController;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class FirstPersonItemRenderer {
  public static void renderWeapon(
      final PlayerSkinContext playerSkinContext,
      final InteractionHand interactionHand,
      final WeaponRenderData weaponRenderData,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n) {
    if (weaponRenderData == null) {
      return;
    }
    final FirstPersonHandPose hands = weaponRenderData.hands();
    final HumanoidArm humanoidArm =
        (interactionHand == InteractionHand.MAIN_HAND)
            ? playerSkinContext.mainArm()
            : playerSkinContext.mainArm().getOpposite();
    poseStack.pushPose();
    poseStack.scale(-1.0f, 1.0f, -1.0f);
    if (humanoidArm == HumanoidArm.LEFT) {
      poseStack.scale(-1.0f, 1.0f, 1.0f);
    }
    poseStack.pushPose();
    poseStack.mulPose((Matrix4fc) hands.knife());
    WeaponMeshRenderer.renderMeshes(
        weaponRenderData.weapon(),
        weaponRenderData.meshes(),
        weaponRenderData.material(),
        poseStack,
        submitNodeCollector,
        n,
        OverlayTexture.NO_OVERLAY,
        0,
        true);
    poseStack.popPose();
    WeaponMeshRenderer.renderMeshes(
        weaponRenderData.weapon(),
        weaponRenderData.props(),
        weaponRenderData.material(),
        poseStack,
        submitNodeCollector,
        n,
        OverlayTexture.NO_OVERLAY,
        0,
        true);
    if (!playerSkinContext.invisible()) {
      renderArm(
          playerSkinContext,
          humanoidArm,
          hands.rightWrist(),
          hands.rightForearm(),
          weaponRenderData.weapon().defaultAssets().palmLength(true),
          weaponRenderData.weapon().defaultAssets().palmRigSettings().palmLength(true),
          poseStack,
          submitNodeCollector,
          n);
      if (interactionHand == InteractionHand.MAIN_HAND && playerSkinContext.offhandEmpty()) {
        renderArm(
            playerSkinContext,
            humanoidArm.getOpposite(),
            hands.leftWrist(),
            hands.leftForearm(),
            weaponRenderData.weapon().defaultAssets().palmLength(false),
            weaponRenderData.weapon().defaultAssets().palmRigSettings().palmLength(false),
            poseStack,
            submitNodeCollector,
            n);
      }
    }
    poseStack.popPose();
  }

  public static void renderPlayerWeapon(
      final AbstractClientPlayer abstractClientPlayer,
      final float n,
      final InteractionHand interactionHand,
      final ItemStack itemStack,
      final WeaponRenderData weaponRenderData,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n2) {
    if (weaponRenderData == null) {
      return;
    }
    renderWeapon(
        new PlayerSkinContext(
            WeaponRenderPipelines.playerModel(abstractClientPlayer),
            abstractClientPlayer.getSkin().body().texturePath(),
            abstractClientPlayer.getMainArm(),
            abstractClientPlayer.getSkin().model() == PlayerModelType.SLIM,
            abstractClientPlayer.isInvisible(),
            abstractClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE),
            abstractClientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE),
            abstractClientPlayer.getOffhandItem().isEmpty()),
        interactionHand,
        weaponRenderData,
        poseStack,
        submitNodeCollector,
        n2);
  }

  private FirstPersonItemRenderer() {}

  private static void renderArm(
      final PlayerSkinContext playerSkinContext,
      final HumanoidArm humanoidArm,
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final float n,
      final float n2,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n3) {
    poseStack.pushPose();
    poseStack.mulPose(
        (Matrix4fc)
            ItemDisplayTransforms.applyDisplayTransform(
                matrix4f,
                matrix4f2,
                humanoidArm == HumanoidArm.RIGHT,
                playerSkinContext.slim(),
                n2,
                n * (float) ConfigurationStore.currentConfiguration.handScale(),
                0.125f));
    PlayerArmRenderer.renderArm(
        playerSkinContext.model(),
        humanoidArm,
        (humanoidArm == HumanoidArm.RIGHT)
            ? playerSkinContext.rightSleeve()
            : playerSkinContext.leftSleeve(),
        playerSkinContext.skin(),
        poseStack,
        submitNodeCollector,
        n3);
    poseStack.popPose();
  }

  public static void renderMedicalItem(
      final AbstractClientPlayer abstractClientPlayer,
      final float n,
      final InteractionHand interactionHand,
      final ItemStack itemStack,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n2) {
    final MedicalAnimationController medicalAnimationController =
        ClientPlayerHooks.medicalAnimationController;
    final double n3 = Util.getMillis() / 1000.0;
    if (!medicalAnimationController.isTreatmentActive(n3)) {
      return;
    }
    final MedicalRenderData sample = medicalAnimationController.sample(n3);
    final MedicalAnimationAssets forMedicalItem =
        MedicalAnimationAssets.forMedicalItem(sample.definition());
    final PlayerSkinContext playerSkinContext =
        new PlayerSkinContext(
            WeaponRenderPipelines.playerModel(abstractClientPlayer),
            abstractClientPlayer.getSkin().body().texturePath(),
            abstractClientPlayer.getMainArm(),
            abstractClientPlayer.getSkin().model() == PlayerModelType.SLIM,
            abstractClientPlayer.isInvisible(),
            abstractClientPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE),
            abstractClientPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE),
            abstractClientPlayer.getOffhandItem().isEmpty());
    final FirstPersonHandPose hands = sample.hands();
    final HumanoidArm humanoidArm =
        (interactionHand == InteractionHand.MAIN_HAND)
            ? abstractClientPlayer.getMainArm()
            : abstractClientPlayer.getMainArm().getOpposite();
    poseStack.pushPose();
    poseStack.scale(-1.0f, 1.0f, -1.0f);
    if (humanoidArm == HumanoidArm.LEFT) {
      poseStack.scale(-1.0f, 1.0f, 1.0f);
    }
    poseStack.pushPose();
    poseStack.mulPose((Matrix4fc) hands.knife());
    MedicalSpecialModelRenderer.renderMeshes(
        sample.definition(),
        sample.meshes(),
        poseStack,
        submitNodeCollector,
        n2,
        OverlayTexture.NO_OVERLAY);
    poseStack.popPose();
    if (!abstractClientPlayer.isInvisible()) {
      renderArm(
          playerSkinContext,
          humanoidArm,
          hands.rightWrist(),
          hands.rightForearm(),
          1.0f,
          forMedicalItem.animationDuration(true),
          poseStack,
          submitNodeCollector,
          n2);
      if (interactionHand == InteractionHand.MAIN_HAND
          && abstractClientPlayer.getOffhandItem().isEmpty()) {
        renderArm(
            playerSkinContext,
            humanoidArm.getOpposite(),
            hands.leftWrist(),
            hands.leftForearm(),
            1.0f,
            forMedicalItem.animationDuration(false),
            poseStack,
            submitNodeCollector,
            n2);
      }
    }
    poseStack.popPose();
  }
}

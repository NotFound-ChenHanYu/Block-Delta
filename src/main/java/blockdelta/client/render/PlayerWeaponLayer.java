//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.LimbBone;
import blockdelta.client.animation.LimbTrackPair;
import blockdelta.client.animation.PlayerPose;
import blockdelta.client.animation.WeaponRenderStateAccess;
import blockdelta.client.model.MeshVertexEmitter;
import blockdelta.client.model.ModelPartMeshExtractor;
import blockdelta.client.model.RenderMesh;
import blockdelta.common.medical.MedicalItemType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class PlayerWeaponLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
  public void submit(
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final AvatarRenderState avatarRenderState,
      final float n2,
      final float n3) {
    final PlayerWeaponRenderState blockdeltaWeaponRenderState =
        ((WeaponRenderStateAccess) avatarRenderState).blockdeltaWeaponRenderState();
    if (blockdeltaWeaponRenderState == null || avatarRenderState.isSpectator) {
      return;
    }
    final Identifier texturePath = avatarRenderState.skin.body().texturePath();
    final boolean b = avatarRenderState.isInvisible && !avatarRenderState.isInvisibleToPlayer;
    if (avatarRenderState.isInvisible && !b && avatarRenderState.outlineColor == 0) {
      return;
    }
    final RenderType renderType =
        (avatarRenderState.isInvisible && !b)
            ? RenderTypes.outline(texturePath)
            : (this.getParentModel()).renderType(texturePath);
    final int n4 = b ? 654311423 : -1;
    final int overlayCoords =
        LivingEntityRenderer.getOverlayCoords((LivingEntityRenderState) avatarRenderState, 0.0f);
    final PlayerModel playerModel = this.getParentModel();
    poseStack.pushPose();
    try {
      playerModel.root().translateAndRotate(poseStack);
      final MedicalItemType forIdentifier =
          MedicalItemType.forIdentifier(
              "blockdelta:" + blockdeltaWeaponRenderState.pose().weaponId());
      if (blockdeltaWeaponRenderState.overrideArms() && forIdentifier != null) {
        poseStack.pushPose();
        try {
          poseStack.mulPose((Matrix4fc) blockdeltaWeaponRenderState.pose().weaponTransform());
          MedicalSpecialModelRenderer.renderMeshes(
              forIdentifier,
              blockdeltaWeaponRenderState.meshes(),
              poseStack,
              submitNodeCollector,
              n,
              overlayCoords);
        } finally {
          poseStack.popPose();
        }
      }
      if (blockdeltaWeaponRenderState.overrideArms()) {
        renderDeformedLimb(
            playerModel.rightArm,
            true,
            blockdeltaWeaponRenderState.pose(),
            LimbBone.RIGHT_UPPER_ARM,
            LimbBone.RIGHT_FOREARM,
            poseStack,
            submitNodeCollector,
            renderType,
            n4,
            n,
            overlayCoords);
        renderDeformedLimb(
            playerModel.leftArm,
            true,
            blockdeltaWeaponRenderState.pose(),
            LimbBone.LEFT_UPPER_ARM,
            LimbBone.LEFT_FOREARM,
            poseStack,
            submitNodeCollector,
            renderType,
            n4,
            n,
            overlayCoords);
        if (avatarRenderState.showRightSleeve) {
          renderDeformedLimb(
              playerModel.rightSleeve,
              true,
              blockdeltaWeaponRenderState.pose(),
              LimbBone.RIGHT_UPPER_ARM,
              LimbBone.RIGHT_FOREARM,
              poseStack,
              submitNodeCollector,
              renderType,
              n4,
              n,
              overlayCoords);
        }
        if (avatarRenderState.showLeftSleeve) {
          renderDeformedLimb(
              playerModel.leftSleeve,
              true,
              blockdeltaWeaponRenderState.pose(),
              LimbBone.LEFT_UPPER_ARM,
              LimbBone.LEFT_FOREARM,
              poseStack,
              submitNodeCollector,
              renderType,
              n4,
              n,
              overlayCoords);
        }
      }
      renderDeformedLimb(
          playerModel.rightLeg,
          false,
          blockdeltaWeaponRenderState.pose(),
          LimbBone.RIGHT_THIGH,
          LimbBone.RIGHT_SHIN,
          poseStack,
          submitNodeCollector,
          renderType,
          n4,
          n,
          overlayCoords);
      renderDeformedLimb(
          playerModel.leftLeg,
          false,
          blockdeltaWeaponRenderState.pose(),
          LimbBone.LEFT_THIGH,
          LimbBone.LEFT_SHIN,
          poseStack,
          submitNodeCollector,
          renderType,
          n4,
          n,
          overlayCoords);
      if (avatarRenderState.showRightPants) {
        renderDeformedLimb(
            playerModel.rightPants,
            false,
            blockdeltaWeaponRenderState.pose(),
            LimbBone.RIGHT_THIGH,
            LimbBone.RIGHT_SHIN,
            poseStack,
            submitNodeCollector,
            renderType,
            n4,
            n,
            overlayCoords);
      }
      if (avatarRenderState.showLeftPants) {
        renderDeformedLimb(
            playerModel.leftPants,
            false,
            blockdeltaWeaponRenderState.pose(),
            LimbBone.LEFT_THIGH,
            LimbBone.LEFT_SHIN,
            poseStack,
            submitNodeCollector,
            renderType,
            n4,
            n,
            overlayCoords);
      }
    } finally {
      poseStack.popPose();
    }
  }

  private static void renderMesh(
      final RenderMesh renderMesh,
      final Matrix4f matrix4f,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final RenderType renderType,
      final int n,
      final int n2,
      final int n3) {
    poseStack.pushPose();
    try {
      poseStack.mulPose((Matrix4fc) matrix4f);
      submitNodeCollector.submitCustomGeometry(
          poseStack,
          renderType,
          (pose, vertices) ->
              MeshVertexEmitter.emitQuads(
                  renderMesh,
                  (x, y, z, nx, ny, nz, u, v) ->
                      vertices
                          .addVertex(pose, x, y, z)
                          .setColor(n)
                          .setUv(u, v)
                          .setLight(n2)
                          .setOverlay(n3)
                          .setNormal(pose, nx, ny, nz)));
    } finally {
      poseStack.popPose();
    }
  }

  public PlayerWeaponLayer(
      final RenderLayerParent<AvatarRenderState, PlayerModel> renderLayerParent) {
    super((RenderLayerParent) renderLayerParent);
  }

  private static void renderDeformedLimb(
      final ModelPart modelPart,
      final boolean b,
      final PlayerPose playerPose,
      final LimbBone limbBone,
      final LimbBone limbBone2,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final RenderType renderType,
      final int n,
      final int n2,
      final int n3) {
    final LimbTrackPair limbMeshes = ModelPartMeshExtractor.extractLimbMeshes(modelPart, b);
    if (limbMeshes == null) {
      return;
    }
    renderMesh(
        limbMeshes.upper(),
        (playerPose.transformComponentsByLimbBone().get(limbBone)).toMatrix(),
        poseStack,
        submitNodeCollector,
        renderType,
        n,
        n2,
        n3);
    renderMesh(
        limbMeshes.lower(),
        (playerPose.transformComponentsByLimbBone().get(limbBone2)).toMatrix(),
        poseStack,
        submitNodeCollector,
        renderType,
        n,
        n2,
        n3);
  }
}

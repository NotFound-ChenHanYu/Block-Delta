//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.animation.LimbBone;
import blockdelta.client.animation.PlayerPose;
import blockdelta.client.animation.PoseOverrideAccess;
import blockdelta.client.animation.PronePoseTransform;
import blockdelta.client.animation.TransformComponents;
import blockdelta.client.animation.WeaponRenderStateAccess;
import blockdelta.client.model.ModelPartMeshExtractor;
import blockdelta.client.render.PlayerWeaponRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerModel.class})
public abstract class PlayerModelMixin implements PoseOverrideAccess {
  @Unique private boolean poseInitialized;

  @Unique
  private static void applyPartTransform(
      final ModelPart modelPart, final TransformComponents transformComponents) {
    final Vector3f translation = transformComponents.translation();
    final Vector3f eulerAnglesZYX =
        transformComponents.rotation().getEulerAnglesZYX(new Vector3f());
    final Vector3f scale = transformComponents.scale();
    modelPart.setPos(translation.x, translation.y, translation.z);
    modelPart.setRotation(eulerAnglesZYX.x, eulerAnglesZYX.y, eulerAnglesZYX.z);
    modelPart.xScale = scale.x;
    modelPart.yScale = scale.y;
    modelPart.zScale = scale.z;
  }

  @Inject(
      method = {"setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V"},
      at = {@At("TAIL")})
  private void applyWeaponPose(
      final AvatarRenderState avatarRenderState, final CallbackInfo callbackInfo) {
    final PlayerModel playerModel = (PlayerModel) (Object) this;
    playerModel.rightArm.skipDraw = false;
    playerModel.leftArm.skipDraw = false;
    playerModel.rightLeg.skipDraw = false;
    playerModel.leftLeg.skipDraw = false;
    playerModel.rightSleeve.skipDraw = false;
    playerModel.leftSleeve.skipDraw = false;
    playerModel.rightPants.skipDraw = false;
    playerModel.leftPants.skipDraw = false;
    final PlayerWeaponRenderState blockdeltaWeaponRenderState =
        ((WeaponRenderStateAccess) avatarRenderState).blockdeltaWeaponRenderState();
    if (blockdeltaWeaponRenderState == null) {
      return;
    }
    final PlayerPose pose = blockdeltaWeaponRenderState.pose();
    applyPartTransform(
        playerModel.head,
        PronePoseTransform.applyProneRotation(
            pose.headTransform(), avatarRenderState.yRot, avatarRenderState.xRot));
    applyPartTransform(playerModel.body, pose.bodyTransform());
    applyPartTransform(playerModel.rightLeg, pose.rightLegTransform());
    applyPartTransform(playerModel.leftLeg, pose.leftLegTransform());
    applyPartTransform(playerModel.rightPants, pose.rightLegTransform());
    applyPartTransform(playerModel.leftPants, pose.leftLegTransform());
    if (blockdeltaWeaponRenderState.overrideArms()) {
      applyPartTransform(playerModel.rightArm, pose.leftArmTransform());
      applyPartTransform(playerModel.leftArm, pose.rightArmTransform());
    }
    if (this.poseInitialized) {
      playerModel.rightArm.skipDraw =
          (blockdeltaWeaponRenderState.overrideArms()
              && ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightArm, true) != null);
      playerModel.leftArm.skipDraw =
          (blockdeltaWeaponRenderState.overrideArms()
              && ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftArm, true) != null);
      playerModel.rightSleeve.skipDraw =
          (blockdeltaWeaponRenderState.overrideArms()
              && ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightSleeve, true) != null);
      playerModel.leftSleeve.skipDraw =
          (blockdeltaWeaponRenderState.overrideArms()
              && ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftSleeve, true) != null);
      playerModel.rightLeg.skipDraw =
          (ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightLeg, false) != null);
      playerModel.leftLeg.skipDraw =
          (ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftLeg, false) != null);
      playerModel.rightPants.skipDraw =
          (ModelPartMeshExtractor.extractLimbMeshes(playerModel.rightPants, false) != null);
      playerModel.leftPants.skipDraw =
          (ModelPartMeshExtractor.extractLimbMeshes(playerModel.leftPants, false) != null);
    }
  }

  @Override
  public void restorePoseOverride() {
    this.poseInitialized = true;
  }

  @Inject(
      method = {"translateToHand"},
      at = {@At("HEAD")},
      cancellable = true)
  private void applyWeaponHandTransform(
      final AvatarRenderState avatarRenderState,
      final HumanoidArm humanoidArm,
      final PoseStack poseStack,
      final CallbackInfo callbackInfo) {
    final PlayerWeaponRenderState blockdeltaWeaponRenderState =
        ((WeaponRenderStateAccess) avatarRenderState).blockdeltaWeaponRenderState();
    if (blockdeltaWeaponRenderState != null && blockdeltaWeaponRenderState.overrideArms()) {
      ((PlayerModel) (Object) this).root().translateAndRotate(poseStack);
      poseStack.mulPose(
          (Matrix4fc)
              blockdeltaWeaponRenderState
                  .pose()
                  .limbTransform(
                      (humanoidArm == HumanoidArm.RIGHT)
                          ? LimbBone.RIGHT_FOREARM
                          : LimbBone.LEFT_FOREARM)
                  .toMatrix());
      poseStack.translate(
          ((humanoidArm == HumanoidArm.RIGHT) ? 1.0f : -1.0f) / 16.0f, -0.25f, 0.125f);
      callbackInfo.cancel();
    }
  }
}

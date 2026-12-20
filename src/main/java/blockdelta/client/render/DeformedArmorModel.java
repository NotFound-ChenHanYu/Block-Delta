//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.LimbBone;
import blockdelta.client.animation.LimbTrackPair;
import blockdelta.client.animation.TransformComponents;
import blockdelta.client.animation.WeaponRenderStateAccess;
import blockdelta.client.model.MeshVertexEmitter;
import blockdelta.client.model.ModelPartMeshExtractor;
import blockdelta.client.model.RenderMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Objects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class DeformedArmorModel extends Model<HumanoidRenderState> {
  private final LimbTrackPair rightLegMesh;
  private final boolean slimModel;
  private final PlayerWeaponRenderState weaponRenderState;
  private final LimbTrackPair leftLegMesh;
  private final HumanoidModel<HumanoidRenderState> humanoidModel;

  private static void renderLimbMesh(
      final RenderMesh renderMesh,
      final TransformComponents transformComponents,
      final PoseStack poseStack2,
      final VertexConsumer vertexConsumer,
      final int n,
      final int n2,
      final int n3) {
    poseStack2.pushPose();
    try {
      poseStack2.mulPose((Matrix4fc) transformComponents.toMatrix());
      MeshVertexEmitter.emitQuads(
          renderMesh,
          (n9, n11, n13, n15, n16, n17, n18, n19) -> {
            final PoseStack.Pose pose = poseStack2.last();
            vertexConsumer
                .addVertex(pose, n9, n11, n13)
                .setColor(n3)
                .setUv(n18, n19)
                .setOverlay(n2)
                .setLight(n)
                .setNormal(pose, n15, n16, n17);
          });
    } finally {
      poseStack2.popPose();
    }
  }

  public void setupAnim(final HumanoidRenderState humanoidRenderState) {
    this.humanoidModel.setupAnim(humanoidRenderState);
    applyPartTransform(this.humanoidModel.body, this.weaponRenderState.pose().bodyTransform());
  }

  private static boolean isPartVisible(final ModelPart modelPart) {
    final PartPose initialPose = modelPart.getInitialPose();
    return initialPose.x() == 0.0f
        && initialPose.y() == 0.0f
        && initialPose.z() == 0.0f
        && initialPose.xRot() == 0.0f
        && initialPose.yRot() == 0.0f
        && initialPose.zRot() == 0.0f
        && initialPose.xScale() == 1.0f
        && initialPose.yScale() == 1.0f
        && initialPose.zScale() == 1.0f;
  }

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

  public void renderArmor(
      final PoseStack poseStack,
      final VertexConsumer vertexConsumer,
      final int n,
      final int n2,
      final int n3) {
    final boolean skipDraw = this.humanoidModel.rightLeg.skipDraw;
    final boolean skipDraw2 = this.humanoidModel.leftLeg.skipDraw;
    try {
      this.humanoidModel.rightLeg.skipDraw = true;
      this.humanoidModel.leftLeg.skipDraw = true;
      this.humanoidModel.renderToBuffer(poseStack, vertexConsumer, n, n2, n3);
    } finally {
      this.humanoidModel.rightLeg.skipDraw = skipDraw;
      this.humanoidModel.leftLeg.skipDraw = skipDraw2;
    }
    poseStack.pushPose();
    try {
      this.humanoidModel.root().translateAndRotate(poseStack);
      if (this.humanoidModel.rightLeg.visible && !skipDraw) {
        this.renderLimbPair(
            this.rightLegMesh,
            LimbBone.RIGHT_THIGH,
            LimbBone.RIGHT_SHIN,
            poseStack,
            vertexConsumer,
            n,
            n2,
            n3);
      }
      if (this.humanoidModel.leftLeg.visible && !skipDraw2) {
        this.renderLimbPair(
            this.leftLegMesh,
            LimbBone.LEFT_THIGH,
            LimbBone.LEFT_SHIN,
            poseStack,
            vertexConsumer,
            n,
            n2,
            n3);
      }
    } finally {
      poseStack.popPose();
    }
  }

  public static Model<?> adaptArmorModel(
      final Model<?> model, final Object o, final ItemStack itemStack) {
    if (model instanceof final HumanoidModel humanoidModel) {
      if ((((HumanoidModel) model).getClass() == HumanoidModel.class
              || ((HumanoidModel) model).getClass() == PlayerModel.class)
          && isPartVisible(humanoidModel.root())
          && shouldRenderPart(humanoidModel.rightLeg, true)
          && shouldRenderPart(humanoidModel.leftLeg, false)
          && o instanceof HumanoidRenderState
          && !((HumanoidRenderState) o).isBaby
          && o instanceof WeaponRenderStateAccess) {
        final PlayerWeaponRenderState blockdeltaWeaponRenderState =
            ((WeaponRenderStateAccess) o).blockdeltaWeaponRenderState();
        final Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
        if (blockdeltaWeaponRenderState == null
            || equippable == null
            || (equippable.slot() != EquipmentSlot.LEGS
                && equippable.slot() != EquipmentSlot.FEET)) {
          return model;
        }
        final LimbTrackPair limbMeshes =
            ModelPartMeshExtractor.extractLimbMeshes(humanoidModel.rightLeg);
        final LimbTrackPair limbMeshes2 =
            ModelPartMeshExtractor.extractLimbMeshes(humanoidModel.leftLeg);
        if (limbMeshes == null || limbMeshes2 == null) {
          return model;
        }
        return new DeformedArmorModel(
            (HumanoidModel<HumanoidRenderState>) humanoidModel,
            blockdeltaWeaponRenderState,
            equippable.slot() == EquipmentSlot.FEET,
            limbMeshes,
            limbMeshes2);
      }
    }
    return model;
  }

  private void renderLimbPair(
      final LimbTrackPair limbTrackPair,
      final LimbBone limbBone,
      final LimbBone limbBone2,
      final PoseStack poseStack,
      final VertexConsumer vertexConsumer,
      final int n,
      final int n2,
      final int n3) {
    if (!this.slimModel) {
      renderLimbMesh(
          limbTrackPair.upper(),
          this.weaponRenderState.pose().limbTransform(limbBone),
          poseStack,
          vertexConsumer,
          n,
          n2,
          n3);
    }
    renderLimbMesh(
        limbTrackPair.lower(),
        this.weaponRenderState.pose().limbTransform(limbBone2),
        poseStack,
        vertexConsumer,
        n,
        n2,
        n3);
  }

  private static boolean shouldRenderPart(final ModelPart modelPart, final boolean b) {
    final PartPose initialPose = modelPart.getInitialPose();
    return Math.abs(initialPose.x() - (b ? -1.9f : 1.9f)) < 1.0E-4f
        && Math.abs(initialPose.y() - 12.0f) < 1.0E-4f
        && initialPose.z() == 0.0f
        && initialPose.xRot() == 0.0f
        && initialPose.yRot() == 0.0f
        && initialPose.zRot() == 0.0f
        && initialPose.xScale() == 1.0f
        && initialPose.yScale() == 1.0f
        && initialPose.zScale() == 1.0f;
  }

  private DeformedArmorModel(
      final HumanoidModel<HumanoidRenderState> humanoidModel,
      final PlayerWeaponRenderState weaponRenderState,
      final boolean slimModel,
      final LimbTrackPair rightLegMesh,
      final LimbTrackPair leftLegMesh) {
    final ModelPart root = humanoidModel.root();
    Objects.requireNonNull(humanoidModel);
    super(root, humanoidModel::renderType);
    this.humanoidModel = humanoidModel;
    this.weaponRenderState = weaponRenderState;
    this.slimModel = slimModel;
    this.rightLegMesh = rightLegMesh;
    this.leftLegMesh = leftLegMesh;
  }
}

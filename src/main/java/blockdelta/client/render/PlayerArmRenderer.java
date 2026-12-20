//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.ModelPartSnapshot;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

public final class PlayerArmRenderer {
  public static void renderArm(
      final PlayerModel playerModel,
      final HumanoidArm humanoidArm,
      final boolean b,
      final Identifier identifier,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n) {
    final boolean b2 = humanoidArm == HumanoidArm.RIGHT;
    final ModelPart modelPart = b2 ? playerModel.rightArm : playerModel.leftArm;
    final ModelPart modelPart2 = b2 ? playerModel.rightSleeve : playerModel.leftSleeve;
    submitNodeCollector.submitCustomGeometry(
        poseStack,
        RenderTypes.entityTranslucent(identifier),
        (pose, vertexConsumer) -> {
          final List list =
              modelPart.getAllParts().stream()
                  .map(part ->
                      new ModelPartSnapshot(
                          part,
                          new PartPose(
                              part.x,
                              part.y,
                              part.z,
                              part.xRot,
                              part.yRot,
                              part.zRot,
                              part.xScale,
                              part.yScale,
                              part.zScale),
                          part.visible,
                          part.skipDraw))
                  .toList();
          try {
            final Iterator iterator = list.iterator();
            while (iterator.hasNext()) {
              ((ModelPartSnapshot) iterator.next()).part().resetPose();
            }
            modelPart.visible = true;
            modelPart.skipDraw = false;
            modelPart.zRot = (b2 ? 0.1f : -0.1f);
            modelPart2.visible = b;
            modelPart2.skipDraw = false;
            final PoseStack localPoseStack = new PoseStack();
            localPoseStack.last().set(pose);
            modelPart.render(localPoseStack, vertexConsumer, n, OverlayTexture.NO_OVERLAY, -1);
          } finally {
            final Iterator iterator2 = list.iterator();
            while (iterator2.hasNext()) {
              ((ModelPartSnapshot) iterator2.next()).restore();
            }
          }
        });
  }

  private PlayerArmRenderer() {}
}

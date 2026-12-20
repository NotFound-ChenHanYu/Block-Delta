//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.MedicalAnimationAssets;
import blockdelta.client.model.MeshVertexEmitter;
import blockdelta.client.model.RenderMesh;
import blockdelta.common.medical.MedicalItem;
import blockdelta.common.medical.MedicalItemType;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class MedicalSpecialModelRenderer implements SpecialModelRenderer<MedicalItemType> {
  public void getExtents(final Consumer<Vector3fc> consumer) {
    for (int i = 0; i < 8; ++i) {
      consumer.accept(
          (Vector3fc)
              new Vector3f((float) (i & 0x1), (float) (i >> 1 & 0x1), (float) (i >> 2 & 0x1)));
    }
  }

  public MedicalItemType extractArgument(final ItemStack itemStack) {
    final Item item = itemStack.getItem();
    return (item instanceof MedicalItem) ? ((MedicalItem) item).definition() : null;
  }

  public static void renderMeshes(
      final MedicalItemType medicalItemType,
      final List<RenderMesh> list,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2) {
    for (final RenderMesh renderMesh : list) {
      final Identifier parse =
          Identifier.parse(
              MedicalAnimationAssets.textureForClip(medicalItemType, renderMesh.material()));
      submitNodeCollector.submitCustomGeometry(
          poseStack,
          renderMesh.material().endsWith("glass")
              ? RenderTypes.entityTranslucent(parse)
              : RenderTypes.entityCutout(parse),
          (pose, vertices) ->
              MeshVertexEmitter.emitQuads(
                  renderMesh,
                  (x, y, z, nx, ny, nz, u, v) ->
                      vertices
                          .addVertex(pose, x, y, z)
                          .setColor(-1)
                          .setUv(u, v)
                          .setLight(n)
                          .setOverlay(n2)
                          .setNormal(pose, nx, ny, nz)));
    }
  }

  public void submit(
      final MedicalItemType medicalItemType,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final boolean b,
      final int n3) {
    if (medicalItemType == null) {
      return;
    }
    final MedicalAnimationAssets forMedicalItem =
        MedicalAnimationAssets.forMedicalItem(medicalItemType);
    poseStack.pushPose();
    poseStack.mulPose((Matrix4fc) forMedicalItem.displayTransform());
    renderMeshes(
        medicalItemType, forMedicalItem.staticMeshes(), poseStack, submitNodeCollector, n, n2);
    poseStack.popPose();
  }
}

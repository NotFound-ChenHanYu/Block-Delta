//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.model.MeshVertexEmitter;
import blockdelta.client.model.RenderMesh;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.weapon.WeaponDefinition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

public final class WeaponMeshRenderer {
  public static void renderMeshes(
      final WeaponDefinition weaponDefinition,
      final List<RenderMesh> list,
      final MaterialAnimationState materialAnimationState,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final int n3,
      final boolean b) {
    renderMaterialMeshes(
        weaponDefinition,
        list,
        materialAnimationState,
        poseStack,
        submitNodeCollector,
        n,
        n2,
        n3,
        b,
        false);
  }

  public static void renderMaterialMeshes(
      final WeaponDefinition weaponDefinition,
      final List<RenderMesh> list,
      final MaterialAnimationState materialAnimationState,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final int n3,
      final boolean b,
      final boolean b2) {
    if (list.isEmpty()) {
      return;
    }
    final Matrix4f matrix4f =
        b2
            ? new Matrix4f().set(materialAnimationState.effectUniformValues())
            : CelestialLightingSampler.sample().materialTransform(materialAnimationState);
    for (final RenderMesh renderMesh : list) {
      final boolean equals = renderMesh.material().equals("screen");
      submitMesh(
          renderMesh,
          WeaponRenderTypes.createMaterialRenderType(
              weaponDefinition, renderMesh.material(), materialAnimationState, b, matrix4f, b2),
          poseStack,
          submitNodeCollector,
          -1,
          n,
          n2);
      if (n3 != 0) {
        submitMesh(
            renderMesh,
            RenderTypes.outline(
                WeaponRenderTypes.textureIdentifier(
                    weaponDefinition,
                    equals
                        ? "screen"
                        : weaponDefinition
                            .materials()
                            .material(renderMesh.material())
                            .texture("blade", "blade"))),
            poseStack,
            submitNodeCollector,
            n3,
            n,
            n2);
      }
    }
    if (n3 != 0
        || !WeaponRenderTypes.usesShaderPack(b2)
        || !IrisShaderIntegration.isIrisAvailable()) {
      return;
    }
    final boolean usesDynamicTextures = RenderQuality.current().usesDynamicTextures();
    for (final RenderMesh renderMesh2 : list) {
      final String material = renderMesh2.material();
      final boolean equals2 = material.equals("screen");
      if (!equals2 && !usesDynamicTextures) {
        continue;
      }
      final String textureRoot = ShaderPackTextureGenerator.textureRoot(weaponDefinition, material);
      if (textureRoot == null) {
        continue;
      }
      final MaterialEffectTint sampleEffectTint =
          MaterialEffectRenderer.sampleEffectTint(
              weaponDefinition.materials().material(material), equals2, materialAnimationState);
      if (!sampleEffectTint.active()) {
        continue;
      }
      submitNodeCollector
          .order(1)
          .submitCustomGeometry(
              poseStack,
              RenderTypes.entityTranslucentEmissive(
                  Identifier.fromNamespaceAndPath("blockdelta", textureRoot)),
              (pose, vertexConsumer) ->
                  emitTintedVertices(renderMesh2, pose, vertexConsumer, sampleEffectTint, n, n2));
    }
  }

  private static void emitVertices(
      final RenderMesh renderMesh,
      final PoseStack.Pose pose,
      final VertexConsumer vertexConsumer,
      final boolean b,
      final int n,
      final int n2,
      final int n3) {
    MeshVertexEmitter.emit(
        renderMesh,
        b,
        (x, y, z, nx, ny, nz, u, v) ->
            vertexConsumer
                .addVertex(pose, x, y, z)
                .setColor(n)
                .setUv(u, v)
                .setLight(n2)
                .setOverlay(n3)
                .setNormal(pose, nx, ny, nz));
  }

  private static void emitTintedVertices(
      final RenderMesh renderMesh,
      final PoseStack.Pose pose,
      final VertexConsumer vertexConsumer,
      final MaterialEffectTint materialEffectTint,
      final int n,
      final int n2) {
    MeshVertexEmitter.emitQuads(
        renderMesh,
        (x, y, z, nx, ny, nz, u, v) ->
            vertexConsumer
                .addVertex(pose, x, y, z)
                .setColor(materialEffectTint.colorAt(u, v))
                .setUv(u, v)
                .setLight(n)
                .setOverlay(n2)
                .setNormal(pose, nx, ny, nz));
  }

  public static void renderWeapon(
      final WeaponDefinition weaponDefinition,
      final List<RenderMesh> list,
      final MaterialAnimationState materialAnimationState,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final int n3) {
    renderMeshes(
        weaponDefinition,
        list,
        materialAnimationState,
        poseStack,
        submitNodeCollector,
        n,
        n2,
        n3,
        false);
  }

  private static void submitMesh(
      final RenderMesh renderMesh,
      final RenderType renderType,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final int n3) {
    final boolean triangles = WeaponRenderPipelines.usesTriangles(renderType);
    submitNodeCollector.submitCustomGeometry(
        poseStack,
        renderType,
        (pose, vertexConsumer) ->
            emitVertices(renderMesh, pose, vertexConsumer, triangles, n, n2, n3));
  }

  private WeaponMeshRenderer() {}
}

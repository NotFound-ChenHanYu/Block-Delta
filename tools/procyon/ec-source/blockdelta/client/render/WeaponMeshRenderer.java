// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import net.minecraft.client.renderer.rendertype.RenderType;
import blockdelta.client.model.MeshVertexEmitter;
import java.util.Iterator;
import net.minecraft.resources.Identifier;
import blockdelta.common.config.RenderQuality;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.SubmitNodeCollector;
import java.util.List;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.client.model.RenderMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public final class WeaponMeshRenderer
{
    public static void iIIILLlLIIIi1iiLllL1(final WeaponDefinition weaponDefinition, final List<RenderMesh> list, final MaterialAnimationState materialAnimationState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final int n3, final boolean b) {
        lILi1lIlLliiL11iILli(weaponDefinition, list, materialAnimationState, poseStack, submitNodeCollector, n, n2, n3, b, false);
    }
    
    public static void lILi1lIlLliiL11iILli(final WeaponDefinition weaponDefinition, final List<RenderMesh> list, final MaterialAnimationState materialAnimationState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final int n3, final boolean b, final boolean b2) {
        if (list.isEmpty()) {
            return;
        }
        final Matrix4f matrix4f = b2 ? new Matrix4f().set(materialAnimationState.iLL1lli1L11l1iIILL11()) : CelestialLightingSampler.i1liiLLiIIlIIlLI1LLi().IiL1LLIilIIiliLLiLII(materialAnimationState);
        for (final RenderMesh renderMesh : list) {
            final boolean equals = renderMesh.material().equals("screen");
            I1IiiLLII1LlLIlLL1Il(renderMesh, WeaponRenderTypes.createMaterialRenderType(weaponDefinition, renderMesh.material(), materialAnimationState, b, matrix4f, b2), poseStack, submitNodeCollector, -1, n, n2);
            if (n3 != 0) {
                I1IiiLLII1LlLIlLL1Il(renderMesh, RenderTypes.outline(WeaponRenderTypes.textureIdentifier(weaponDefinition, equals ? ((String)"screen") : weaponDefinition.materials().material(renderMesh.material()).texture("blade", "blade"))), poseStack, submitNodeCollector, n3, n, n2);
            }
        }
        if (n3 != 0 || !WeaponRenderTypes.usesShaderPack(b2) || !IrisShaderIntegration.isIrisAvailable()) {
            return;
        }
        final boolean ilI11liILLIL1ii1iILL = RenderQuality.IL1Li1lLi1llIIlIiL1I().ilI11liILLIL1ii1iILL();
        for (final RenderMesh renderMesh2 : list) {
            final String material = renderMesh2.material();
            final boolean equals2 = material.equals("screen");
            if (!equals2 && !ilI11liILLIL1ii1iILL) {
                continue;
            }
            final String lIi11LLL1LLLlLLi11LI = ShaderPackTextureGenerator.lIi11LLL1LLLlLLi11LI(weaponDefinition, material);
            if (lIi11LLL1LLLlLLi11LI == null) {
                continue;
            }
            final MaterialEffectRenderer.lL1Ll1lLIiliiill1il1 ilLIillIiLLILiIiiIli = MaterialEffectRenderer.ilLIillIiLLILiIiiIli(weaponDefinition.materials().material(material), equals2, materialAnimationState);
            if (!ilLIillIiLLILiIiiIli.active()) {
                continue;
            }
            submitNodeCollector.order(1).submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(Identifier.fromNamespaceAndPath((String)"blockdelta", lIi11LLL1LLLlLLi11LI)), (pose, vertexConsumer) -> iLLLiilili1iLIllLlIL(renderMesh2, pose, vertexConsumer, ilLIillIiLLILiIiiIli, n, n2));
        }
    }
    
    private static void ilLILIlLIli1LLiLIiII(final RenderMesh renderMesh, final PoseStack.Pose pose, final VertexConsumer vertexConsumer, final boolean b, final int n, final int n2, final int n3) {
        MeshVertexEmitter.IiL1LiILiiLIiLIi1il1(renderMesh, b, (n9, n11, n13, n15, n16, n17, n18, n19) -> vertexConsumer2.addVertex(pose2, n9, n11, n13).setColor(color).setUv(n18, n19).setLight(light).setOverlay(overlay).setNormal(pose2, n15, n16, n17));
    }
    
    private static void iLLLiilili1iLIllLlIL(final RenderMesh renderMesh, final PoseStack.Pose pose, final VertexConsumer vertexConsumer, final MaterialEffectRenderer.lL1Ll1lLIiliiill1il1 ll1Ll1lLIiliiill1il1, final int n, final int n2) {
        MeshVertexEmitter.Il1ILLLLLll11LIIllLI(renderMesh, (n8, n10, n12, n14, n15, n16, n17, n18) -> vertexConsumer2.addVertex(pose2, n8, n10, n12).setColor(ll1Ll1lLIiliiill1il2.colorAt(n17, n18)).setUv(n17, n18).setLight(light).setOverlay(overlay).setNormal(pose2, n14, n15, n16));
    }
    
    public static void IlI1iI1IL11i1I1IiIi1(final WeaponDefinition weaponDefinition, final List<RenderMesh> list, final MaterialAnimationState materialAnimationState, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final int n3) {
        iIIILLlLIIIi1iiLllL1(weaponDefinition, list, materialAnimationState, poseStack, submitNodeCollector, n, n2, n3, false);
    }
    
    private static void I1IiiLLII1LlLIlLL1Il(final RenderMesh renderMesh, final RenderType renderType, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final int n3) {
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> ilLILIlLIli1LLiLIiII(renderMesh, pose, vertexConsumer, b, n, n2, n3));
    }
    
    private WeaponMeshRenderer() {
    }
}

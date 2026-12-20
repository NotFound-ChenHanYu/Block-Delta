// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import org.joml.Matrix4fc;
import java.util.Iterator;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import blockdelta.client.animation.MedicalAnimationAssets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import java.util.List;
import blockdelta.client.model.MeshVertexEmitter;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import blockdelta.client.model.RenderMesh;
import net.minecraft.world.item.Item;
import blockdelta.common.medical.MedicalItem;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import blockdelta.common.medical.MedicalItemType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

public final class MedicalSpecialModelRenderer implements SpecialModelRenderer<MedicalItemType>
{
    public void getExtents(final Consumer<Vector3fc> consumer) {
        for (int i = 0; i < 8; ++i) {
            consumer.accept((Vector3fc)new Vector3f((float)(i & 0x1), (float)(i >> 1 & 0x1), (float)(i >> 2 & 0x1)));
        }
    }
    
    public MedicalItemType extractArgument(final ItemStack itemStack) {
        final Item item = itemStack.getItem();
        return (item instanceof MedicalItem) ? ((MedicalItem)item).definition() : null;
    }
    
    public static void Ii1liI1iLl1lllii1Lil(final MedicalItemType medicalItemType, final List<RenderMesh> list, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2) {
        for (final RenderMesh renderMesh : list) {
            final Identifier parse = Identifier.parse(MedicalAnimationAssets.textureForClip(medicalItemType, renderMesh.material()));
            submitNodeCollector.submitCustomGeometry(poseStack, renderMesh.material().endsWith("glass") ? RenderTypes.entityTranslucent(parse) : RenderTypes.entityCutout(parse), (pose, vertexConsumer) -> MeshVertexEmitter.Il1ILLLLLll11LIIllLI(renderMesh, (n7, n9, n11, n13, n15, n16, n17, n18) -> vertexConsumer2.addVertex(pose2, n7, n9, n11).setColor(-1).setUv(n17, n18).setLight(light).setOverlay(overlay).setNormal(pose2, n13, n15, n16)));
        }
    }
    
    public void submit(final MedicalItemType medicalItemType, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final boolean b, final int n3) {
        if (medicalItemType == null) {
            return;
        }
        final MedicalAnimationAssets forMedicalItem = MedicalAnimationAssets.forMedicalItem(medicalItemType);
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)forMedicalItem.displayTransform());
        Ii1liI1iLl1lllii1Lil(medicalItemType, forMedicalItem.staticMeshes(), poseStack, submitNodeCollector, n, n2);
        poseStack.popPose();
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.texture.OverlayTexture;
import java.util.function.Function;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.model.player.PlayerModel;

public final class PlayerArmRenderer
{
    public static void iLliII1llliLLIII1LlI(final PlayerModel playerModel, final HumanoidArm humanoidArm, final boolean b, final Identifier identifier, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n) {
        final boolean b2 = humanoidArm == HumanoidArm.RIGHT;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(identifier), (pose, vertexConsumer) -> {
            final List list = modelPart.getAllParts().stream().map(PlayerArmRenderer.i1llliLl1LLiiillIili::IlilL1IilllLlIILllIi).toList();
            try {
                final Iterator iterator = list.iterator();
                while (iterator.hasNext()) {
                    ((PlayerArmRenderer.i1llliLl1LLiiillIili)iterator.next()).part.resetPose();
                }
                modelPart.b = true;
                modelPart.skipDraw = false;
                modelPart.zRot = (b2 ? 0.1f : -0.1f);
                modelPart2.b = b;
                modelPart2.skipDraw = false;
                final PoseStack poseStack = new PoseStack();
                poseStack.last().set(pose);
                modelPart.render(poseStack, vertexConsumer, n, OverlayTexture.NO_OVERLAY, -1);
            }
            finally {
                final Iterator iterator2 = list.iterator();
                while (iterator2.hasNext()) {
                    ((PlayerArmRenderer.i1llliLl1LLiiillIili)iterator2.next()).illlIILiILLi11l1IllL();
                }
            }
        });
    }
    
    private PlayerArmRenderer() {
    }
}

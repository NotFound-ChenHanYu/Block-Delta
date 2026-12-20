// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import blockdelta.client.model.LimbMeshSplitter;
import blockdelta.client.model.ModelPartMeshExtractor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import org.joml.Matrix4f;
import blockdelta.client.model.MeshVertexEmitter;
import com.mojang.blaze3d.vertex.VertexConsumer;
import blockdelta.client.model.RenderMesh;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import blockdelta.client.animation.PlayerPose;
import org.joml.Matrix4fc;
import blockdelta.common.medical.MedicalItemType;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import blockdelta.client.animation.WeaponRenderStateAccess;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

public final class PlayerWeaponLayer extends RenderLayer<AvatarRenderState, PlayerModel>
{
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final AvatarRenderState avatarRenderState, final float n2, final float n3) {
        final PlayerWeaponRenderState blockdeltaWeaponRenderState = ((WeaponRenderStateAccess)avatarRenderState).blockdeltaWeaponRenderState();
        if (blockdeltaWeaponRenderState == null || avatarRenderState.isSpectator) {
            return;
        }
        final Identifier texturePath = avatarRenderState.skin.body().texturePath();
        final boolean b = avatarRenderState.isInvisible && !avatarRenderState.isInvisibleToPlayer;
        if (avatarRenderState.isInvisible && !b && avatarRenderState.outlineColor == 0) {
            return;
        }
        final RenderType renderType = (avatarRenderState.isInvisible && !b) ? RenderTypes.outline(texturePath) : ((PlayerModel)this.getParentModel()).renderType(texturePath);
        final int n4 = b ? 654311423 : -1;
        final int overlayCoords = LivingEntityRenderer.getOverlayCoords((LivingEntityRenderState)avatarRenderState, 0.0f);
        final PlayerModel playerModel = (PlayerModel)this.getParentModel();
        poseStack.pushPose();
        try {
            playerModel.root().translateAndRotate(poseStack);
            final MedicalItemType i1iIi1iLilIillLLIILl = MedicalItemType.i1iIi1iLilIillLLIILl("blockdelta:" + blockdeltaWeaponRenderState.pose().IiLliILiil1LiLLiLl1L());
            if (blockdeltaWeaponRenderState.overrideArms() && i1iIi1iLilIillLLIILl != null) {
                poseStack.pushPose();
                try {
                    poseStack.mulPose((Matrix4fc)blockdeltaWeaponRenderState.pose().iL111ilLiLLiIli1L1li());
                    MedicalSpecialModelRenderer.Ii1liI1iLl1lllii1Lil(i1iIi1iLilIillLLIILl, blockdeltaWeaponRenderState.meshes(), poseStack, submitNodeCollector, n, overlayCoords);
                }
                finally {
                    poseStack.popPose();
                }
            }
            if (blockdeltaWeaponRenderState.overrideArms()) {
                IilIiiLLlLILllI1LlLL(playerModel.rightArm, true, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_UPPER_ARM, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_FOREARM, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
                IilIiiLLlLILllI1LlLL(playerModel.leftArm, true, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_UPPER_ARM, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_FOREARM, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
                if (avatarRenderState.showRightSleeve) {
                    IilIiiLLlLILllI1LlLL(playerModel.rightSleeve, true, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_UPPER_ARM, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_FOREARM, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
                }
                if (avatarRenderState.showLeftSleeve) {
                    IilIiiLLlLILllI1LlLL(playerModel.leftSleeve, true, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_UPPER_ARM, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_FOREARM, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
                }
            }
            IilIiiLLlLILllI1LlLL(playerModel.rightLeg, false, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_SHIN, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
            IilIiiLLlLILllI1LlLL(playerModel.leftLeg, false, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_SHIN, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
            if (avatarRenderState.showRightPants) {
                IilIiiLLlLILllI1LlLL(playerModel.rightPants, false, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_SHIN, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
            }
            if (avatarRenderState.showLeftPants) {
                IilIiiLLlLILllI1LlLL(playerModel.leftPants, false, blockdeltaWeaponRenderState.pose(), PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_SHIN, poseStack, submitNodeCollector, renderType, n4, n, overlayCoords);
            }
        }
        finally {
            poseStack.popPose();
        }
    }
    
    private static void llLllL1IlliLiIlIl1i1(final RenderMesh renderMesh, final Matrix4f matrix4f, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final RenderType renderType, final int n, final int n2, final int n3) {
        poseStack.pushPose();
        try {
            poseStack.mulPose((Matrix4fc)matrix4f);
            submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> MeshVertexEmitter.Il1ILLLLLll11LIIllLI(renderMesh, (n9, n11, n13, n15, n16, n17, n18, n19) -> vertexConsumer2.addVertex(pose2, n9, n11, n13).setColor(color).setUv(n18, n19).setLight(light).setOverlay(overlay).setNormal(pose2, n15, n16, n17)));
        }
        finally {
            poseStack.popPose();
        }
    }
    
    public PlayerWeaponLayer(final RenderLayerParent<AvatarRenderState, PlayerModel> renderLayerParent) {
        super((RenderLayerParent)renderLayerParent);
    }
    
    private static void IilIiiLLlLILllI1LlLL(final ModelPart modelPart, final boolean b, final PlayerPose playerPose, final PlayerPose.IIiIl1ii1lLi1llI1Lil iiIl1ii1lLi1llI1Lil, final PlayerPose.IIiIl1ii1lLi1llI1Lil iiIl1ii1lLi1llI1Lil2, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final RenderType renderType, final int n, final int n2, final int n3) {
        final LimbMeshSplitter.iLliiilIIli11LlILLIL limbMeshes = ModelPartMeshExtractor.extractLimbMeshes(modelPart, b);
        if (limbMeshes == null) {
            return;
        }
        llLllL1IlliLiIlIl1i1(((LimbMeshSplitter.iLliiilIIli11LlILLIL)limbMeshes).upper(), ((PlayerPose.lLlLlLilii1ll1ILIiil)playerPose.transformComponentsByLimbBone().get(iiIl1ii1lLi1llI1Lil)).lL11I1iI11i1Li1i1liI(), poseStack, submitNodeCollector, renderType, n, n2, n3);
        llLllL1IlliLiIlIl1i1(((LimbMeshSplitter.iLliiilIIli11LlILLIL)limbMeshes).lower(), ((PlayerPose.lLlLlLilii1ll1ILIiil)playerPose.transformComponentsByLimbBone().get(iiIl1ii1lLi1llI1Lil2)).lL11I1iI11i1Li1i1liI(), poseStack, submitNodeCollector, renderType, n, n2, n3);
    }
}

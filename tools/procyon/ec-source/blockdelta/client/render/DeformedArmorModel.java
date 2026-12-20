// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import java.util.function.Function;
import java.util.Objects;
import blockdelta.client.model.ModelPartMeshExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import blockdelta.client.animation.WeaponRenderStateAccess;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import blockdelta.client.model.MeshVertexEmitter;
import org.joml.Matrix4fc;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import blockdelta.client.animation.PlayerPose;
import blockdelta.client.model.RenderMesh;
import net.minecraft.client.model.HumanoidModel;
import blockdelta.client.model.LimbMeshSplitter;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.Model;

public final class DeformedArmorModel extends Model<HumanoidRenderState>
{
    private final LimbMeshSplitter.iLliiilIIli11LlILLIL ilILlI1L11Ii1IlLiiIL;
    private final boolean iiLIiIi1lLLLILLil1Ii;
    private final PlayerWeaponRenderState weaponRenderState;
    private final LimbMeshSplitter.iLliiilIIli11LlILLIL l1IIliLiiIil1Ll1LIiL;
    private final HumanoidModel<HumanoidRenderState> humanoidModel;
    
    private static void lill1LIil1IL1LlIiiiI(final RenderMesh renderMesh, final PlayerPose.lLlLlLilii1ll1ILIiil lLlLlLilii1ll1ILIiil, final PoseStack poseStack2, final VertexConsumer vertexConsumer, final int n, final int n2, final int n3) {
        poseStack2.pushPose();
        try {
            poseStack2.mulPose((Matrix4fc)lLlLlLilii1ll1ILIiil.lL11I1iI11i1Li1i1liI());
            MeshVertexEmitter.Il1ILLLLLll11LIIllLI(renderMesh, (n9, n11, n13, n15, n16, n17, n18, n19) -> {
                poseStack2.last();
                vertexConsumer2.addVertex(pose, n9, n11, n13).setColor(color).setUv(n18, n19).setOverlay(overlay).setLight(light).setNormal(pose, n15, n16, n17);
            });
        }
        finally {
            poseStack2.popPose();
        }
    }
    
    public void setupAnim(final HumanoidRenderState humanoidRenderState) {
        this.humanoidModel.setupAnim(humanoidRenderState);
        applyPartTransform(this.humanoidModel.body, this.weaponRenderState.pose().Il1ILLi1LLLlLll11iLl());
    }
    
    private static boolean isPartVisible(final ModelPart modelPart) {
        final PartPose initialPose = modelPart.getInitialPose();
        return initialPose.x() == 0.0f && initialPose.y() == 0.0f && initialPose.z() == 0.0f && initialPose.xRot() == 0.0f && initialPose.yRot() == 0.0f && initialPose.zRot() == 0.0f && initialPose.xScale() == 1.0f && initialPose.yScale() == 1.0f && initialPose.zScale() == 1.0f;
    }
    
    private static void applyPartTransform(final ModelPart modelPart, final PlayerPose.lLlLlLilii1ll1ILIiil lLlLlLilii1ll1ILIiil) {
        final Vector3f translation = lLlLlLilii1ll1ILIiil.translation();
        final Vector3f eulerAnglesZYX = lLlLlLilii1ll1ILIiil.rotation().getEulerAnglesZYX(new Vector3f());
        final Vector3f scale = lLlLlLilii1ll1ILIiil.scale();
        modelPart.setPos(translation.x, translation.y, translation.z);
        modelPart.setRotation(eulerAnglesZYX.x, eulerAnglesZYX.y, eulerAnglesZYX.z);
        modelPart.xScale = scale.x;
        modelPart.yScale = scale.y;
        modelPart.zScale = scale.z;
    }
    
    public void renderArmor(final PoseStack poseStack, final VertexConsumer vertexConsumer, final int n, final int n2, final int n3) {
        final boolean skipDraw = this.humanoidModel.rightLeg.skipDraw;
        final boolean skipDraw2 = this.humanoidModel.leftLeg.skipDraw;
        try {
            this.humanoidModel.rightLeg.skipDraw = true;
            this.humanoidModel.leftLeg.skipDraw = true;
            this.humanoidModel.renderToBuffer(poseStack, vertexConsumer, n, n2, n3);
        }
        finally {
            this.humanoidModel.rightLeg.skipDraw = skipDraw;
            this.humanoidModel.leftLeg.skipDraw = skipDraw2;
        }
        poseStack.pushPose();
        try {
            this.humanoidModel.root().translateAndRotate(poseStack);
            if (this.humanoidModel.rightLeg.visible && !skipDraw) {
                this.I1il1II1LL1lilLI1iIL(this.ilILlI1L11Ii1IlLiiIL, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.RIGHT_SHIN, poseStack, vertexConsumer, n, n2, n3);
            }
            if (this.humanoidModel.leftLeg.visible && !skipDraw2) {
                this.I1il1II1LL1lilLI1iIL(this.l1IIliLiiIil1Ll1LIiL, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_THIGH, PlayerPose.IIiIl1ii1lLi1llI1Lil.LEFT_SHIN, poseStack, vertexConsumer, n, n2, n3);
            }
        }
        finally {
            poseStack.popPose();
        }
    }
    
    public static Model<?> adaptArmorModel(final Model<?> model, final Object o, final ItemStack itemStack) {
        if (model instanceof final HumanoidModel humanoidModel) {
            if ((((HumanoidModel)model).getClass() == HumanoidModel.class || ((HumanoidModel)model).getClass() == PlayerModel.class) && isPartVisible(humanoidModel.root()) && shouldRenderPart(humanoidModel.rightLeg, true) && shouldRenderPart(humanoidModel.leftLeg, false) && o instanceof HumanoidRenderState && !((HumanoidRenderState)o).isBaby && o instanceof WeaponRenderStateAccess) {
                final PlayerWeaponRenderState blockdeltaWeaponRenderState = ((WeaponRenderStateAccess)o).blockdeltaWeaponRenderState();
                final Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
                if (blockdeltaWeaponRenderState == null || equippable == null || (equippable.slot() != EquipmentSlot.LEGS && equippable.slot() != EquipmentSlot.FEET)) {
                    return model;
                }
                final LimbMeshSplitter.iLliiilIIli11LlILLIL limbMeshes = ModelPartMeshExtractor.extractLimbMeshes(humanoidModel.rightLeg);
                final LimbMeshSplitter.iLliiilIIli11LlILLIL limbMeshes2 = ModelPartMeshExtractor.extractLimbMeshes(humanoidModel.leftLeg);
                if (limbMeshes == null || limbMeshes2 == null) {
                    return model;
                }
                return new DeformedArmorModel((HumanoidModel<HumanoidRenderState>)humanoidModel, blockdeltaWeaponRenderState, equippable.slot() == EquipmentSlot.FEET, limbMeshes, limbMeshes2);
            }
        }
        return model;
    }
    
    private void I1il1II1LL1lilLI1iIL(final LimbMeshSplitter.iLliiilIIli11LlILLIL iLliiilIIli11LlILLIL, final PlayerPose.IIiIl1ii1lLi1llI1Lil iiIl1ii1lLi1llI1Lil, final PlayerPose.IIiIl1ii1lLi1llI1Lil iiIl1ii1lLi1llI1Lil2, final PoseStack poseStack, final VertexConsumer vertexConsumer, final int n, final int n2, final int n3) {
        if (!this.iiLIiIi1lLLLILLil1Ii) {
            lill1LIil1IL1LlIiiiI(iLliiilIIli11LlILLIL.upper(), this.weaponRenderState.pose().lli1lLlIiilLIil1iLii(iiIl1ii1lLi1llI1Lil), poseStack, vertexConsumer, n, n2, n3);
        }
        lill1LIil1IL1LlIiiiI(iLliiilIIli11LlILLIL.lower(), this.weaponRenderState.pose().lli1lLlIiilLIil1iLii(iiIl1ii1lLi1llI1Lil2), poseStack, vertexConsumer, n, n2, n3);
    }
    
    private static boolean shouldRenderPart(final ModelPart modelPart, final boolean b) {
        final PartPose initialPose = modelPart.getInitialPose();
        return Math.abs(initialPose.x() - (b ? -1.9f : 1.9f)) < 1.0E-4f && Math.abs(initialPose.y() - 12.0f) < 1.0E-4f && initialPose.z() == 0.0f && initialPose.xRot() == 0.0f && initialPose.yRot() == 0.0f && initialPose.zRot() == 0.0f && initialPose.xScale() == 1.0f && initialPose.yScale() == 1.0f && initialPose.zScale() == 1.0f;
    }
    
    private DeformedArmorModel(final HumanoidModel<HumanoidRenderState> humanoidModel, final PlayerWeaponRenderState weaponRenderState, final boolean iiLIiIi1lLLLILLil1Ii, final LimbMeshSplitter.iLliiilIIli11LlILLIL ilILlI1L11Ii1IlLiiIL, final LimbMeshSplitter.iLliiilIIli11LlILLIL l1IIliLiiIil1Ll1LIiL) {
        final ModelPart root = humanoidModel.root();
        Objects.requireNonNull(humanoidModel);
        super(root, (Function)humanoidModel::renderType);
        this.humanoidModel = humanoidModel;
        this.weaponRenderState = weaponRenderState;
        this.iiLIiIi1lLLLILLil1Ii = iiLIiIi1lLLLILLil1Ii;
        this.ilILlI1L11Ii1IlLiiIL = ilILlI1L11Ii1IlLiiIL;
        this.l1IIliLiiIil1Ll1LIiL = l1IIliLiiIil1Ll1LIiL;
    }
}

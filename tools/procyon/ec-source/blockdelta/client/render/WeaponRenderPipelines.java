// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import com.mojang.renderpearl.api.pipeline.UniformType;
import java.util.Iterator;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import java.util.HashMap;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import java.util.Objects;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.Map;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import net.minecraft.resources.Identifier;

public final class WeaponRenderPipelines
{
    private static final Identifier identifier;
    private static final BindGroupLayout IlIll1iiL1iLllL11l1I;
    private static final BindGroupLayout llIlLLLI1LiL1l1lll1l;
    private static final Map<lLLlLLi11l1I1Ii1Iiil, lIiiIiLilLILI1lIiLLl> pipelinesByWeaponMaterialKey;
    
    private WeaponRenderPipelines() {
    }
    
    public static RenderPipeline iLii1LlLILLii11L11LI(final WeaponDefinition weaponDefinition, final String s, final boolean b) {
        final boolean equals = s.equals("screen");
        final boolean translucent = weaponDefinition.materials().material(s).translucent();
        final RenderPipeline.Builder withColorTargetState = RenderPipeline.builder(new RenderPipeline.Snippet[] { RenderPipelines.ENTITY_SNIPPET }).withLocation(Identifier.fromNamespaceAndPath((String)"blockdelta", "pipeline/weapon/" + weaponDefinition.itemIdentifier() + (b ? ((String)"/hand") : ((String)"")) + "/" + s)).withVertexShader(WeaponRenderPipelines.identifier).withFragmentShader(WeaponRenderPipelines.identifier).withBindGroupLayout(BindGroupLayouts.SAMPLER1).withBindGroupLayout(equals ? WeaponRenderPipelines.llIlLLLI1LiL1l1lll1l : WeaponRenderPipelines.IlIll1iiL1iLllL11l1I).withShaderDefine((String)"ALPHA_CUTOUT", translucent ? 0.001f : weaponDefinition.materials().material(s).alphaCutout()).withCull(false).withColorTargetState(ColorTargetState.DEFAULT);
        if (equals) {
            withColorTargetState.withShaderDefine((String)"BD_SCREEN");
        }
        final RenderPipeline.Builder obj = withColorTargetState;
        Objects.requireNonNull(obj);
        ShaderMaterialUniforms.emitMaterialUniforms(weaponDefinition, s, obj::withShaderDefine);
        if (translucent) {
            withColorTargetState.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
        }
        final RenderPipeline build = withColorTargetState.build();
        IrisShaderIntegration.setActiveEntity(build, b);
        return build;
    }
    
    public static RenderType lL1IiIliiIL1Iili1i1i(final Identifier identifier, final boolean b, final boolean b2) {
        return b2 ? RenderTypes.entityTranslucent(identifier) : RenderTypes.entityCutout(identifier);
    }
    
    static {
        identifier = Identifier.fromNamespaceAndPath((String)"blockdelta", (String)"core/weapon_renderpearl");
        IlIll1iiL1iLllL11l1I = Iil1iLiiiLiiLLiL1Ill("NormalSampler", "MraSampler", "MaskSampler", "PatternSampler", "FlowSampler", "NoiseSampler");
        llIlLLLI1LiL1l1lll1l = Iil1iLiiiLiiLLiL1Ill("Screen01Sampler", "Screen02Sampler", "CircuitSampler", "SpaceSampler");
        pipelinesByWeaponMaterialKey = new HashMap<lLLlLLi11l1I1Ii1Iiil, lIiiIiLilLILI1lIiLLl>();
    }
    
    private static lIiiIiLilLILI1lIiLLl iiL1LilIIil11llll11l(final WeaponDefinition weaponDefinition, final String s) {
        return WeaponRenderPipelines.pipelinesByWeaponMaterialKey.computeIfAbsent(new lLLlLLi11l1I1Ii1Iiil(weaponDefinition, s), llLlLLi11l1I1Ii1Iiil -> new lIiiIiLilLILI1lIiLLl(iLii1LlLILLii11L11LI(llLlLLi11l1I1Ii1Iiil.weapon, llLlLLi11l1I1Ii1Iiil.material, false), iLii1LlLILLii11L11LI(llLlLLi11l1I1Ii1Iiil.weapon, llLlLLi11l1I1Ii1Iiil.material, true)));
    }
    
    public static RenderSetup.RenderSetupBuilder iLl11IiIlLILL1LILIii(final WeaponDefinition weaponDefinition, final boolean b) {
        return IlLii1il1iillLi1lL1i(weaponDefinition, b, false);
    }
    
    public static RenderSetup.RenderSetupBuilder i1Ll1LL1iilLllLl1IIL(final WeaponDefinition weaponDefinition, final String s, final boolean b) {
        final lIiiIiLilLILI1lIiLLl iiL1LilIIil11llll11l = iiL1LilIIil11llll11l(weaponDefinition, s);
        final RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(b ? iiL1LilIIil11llll11l.hand : iiL1LilIIil11llll11l.world);
        return weaponDefinition.materials().material(s).translucent() ? builder.sortOnUpload() : builder;
    }
    
    public static PlayerModel iIilIIiiI1lL1LLi1Lii(final AbstractClientPlayer abstractClientPlayer) {
        return (PlayerModel)((AvatarRenderer)Minecraft.getInstance().getEntityRenderDispatcher().getRenderer((Entity)abstractClientPlayer)).getModel();
    }
    
    public static boolean ilLIl1i1lliliILL11Il(final RenderType renderType) {
        return renderType.primitiveTopology() == PrimitiveTopology.TRIANGLES;
    }
    
    public static void l11LIlIl1i1iILllI1lL(final WeaponDefinition weaponDefinition) {
        final Iterator<String> iterator = weaponDefinition.materials().materials().keySet().iterator();
        while (iterator.hasNext()) {
            iiL1LilIIil11llll11l(weaponDefinition, iterator.next());
        }
    }
    
    public static RenderSetup.RenderSetupBuilder IlLii1il1iillLi1lL1i(final WeaponDefinition weaponDefinition, final boolean b, final boolean b2) {
        return i1Ll1LL1iilLllLl1IIL(weaponDefinition, b ? ((String)"screen") : ((String)"blade"), b2);
    }
    
    public static RenderPipeline ilIil1ililLLiI1LilLI(final WeaponDefinition weaponDefinition, final boolean b, final boolean b2) {
        return iLii1LlLILLii11L11LI(weaponDefinition, b ? ((String)"screen") : ((String)"blade"), b2);
    }
    
    public static void illiilIILii11LLILilI(final RenderSetup.RenderSetupBuilder renderSetupBuilder, final String s, final Identifier identifier) {
        renderSetupBuilder.withTexture(s, identifier, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
    }
    
    private static BindGroupLayout Iil1iLiiiLiiLLiL1Ill(final String... array) {
        final BindGroupLayout.Builder builder = BindGroupLayout.builder();
        for (int length = array.length, i = 0; i < length; ++i) {
            builder.withUniform(array[i], UniformType.COMBINED_IMAGE_SAMPLER);
        }
        return builder.build();
    }
    
    record lIiiIiLilLILI1lIiLLl(RenderPipeline world, RenderPipeline hand) {}
    
    record lLLlLLi11l1I1Ii1Iiil(WeaponDefinition weapon, String material) {}
}

// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import java.util.Objects;
import org.joml.Matrix4fc;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.rendertype.RenderType;
import blockdelta.common.weapon.WeaponDefinition;

public final class WeaponRenderTypes
{
    public static RenderType weaponRenderType(final WeaponDefinition weaponDefinition, final MaterialAnimationState materialAnimationState) {
        return weaponRenderType(weaponDefinition, materialAnimationState, false);
    }
    
    private static RenderType screenRenderType(final WeaponDefinition weaponDefinition, final Matrix4f matrix4f, final boolean b) {
        final RenderSetup.RenderSetupBuilder renderSetup = createRenderSetup(weaponDefinition, "screen", matrix4f, b);
        bindTexture(renderSetup, weaponDefinition, "Sampler0", "screen");
        bindTexture(renderSetup, weaponDefinition, "Screen01Sampler", "screen01");
        bindTexture(renderSetup, weaponDefinition, "Screen02Sampler", "screen02");
        bindTexture(renderSetup, weaponDefinition, "CircuitSampler", "circuit");
        bindTexture(renderSetup, weaponDefinition, "SpaceSampler", "space");
        return RenderType.create((String)"blockdelta_weapon_screen", renderSetup.createRenderSetup());
    }
    
    private static RenderSetup.RenderSetupBuilder createRenderSetup(final WeaponDefinition weaponDefinition, final String s, final Matrix4f matrix4f, final boolean b) {
        return WeaponRenderPipelines.i1Ll1LL1iilLllLl1IIL(weaponDefinition, s, b).useLightmap().useOverlay().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).affectsCrumbling().setTextureTransform(new TextureTransform((String)"blockdelta_weapon_frame", () -> {
            final Object o = new Matrix4f((Matrix4fc)Objects.requireNonNull(obj, "材质帧不能为空"));
            return matrix4f2;
        }));
    }
    
    public static RenderType weaponRenderType(final WeaponDefinition weaponDefinition, final MaterialAnimationState materialAnimationState, final boolean b) {
        return materialRenderType(weaponDefinition, "blade", materialAnimationState, b);
    }
    
    private WeaponRenderTypes() {
    }
    
    public static RenderType materialRenderType(final WeaponDefinition weaponDefinition, final String s, final MaterialAnimationState materialAnimationState, final boolean b, final Matrix4f matrix4f) {
        return createMaterialRenderType(weaponDefinition, s, materialAnimationState, b, matrix4f, false);
    }
    
    public static boolean usesShaderPack(final boolean b) {
        return !b && IrisShaderIntegration.shadersEnabled() && !IrisShaderIntegration.isShadowPass();
    }
    
    public static RenderType screenRenderType(final WeaponDefinition weaponDefinition, final MaterialAnimationState materialAnimationState, final boolean b) {
        return screenRenderType(weaponDefinition, new Matrix4f().set(materialAnimationState.IlilI11ili1ILi11lILI()), b);
    }
    
    public static RenderType screenRenderType(final WeaponDefinition weaponDefinition, final MaterialAnimationState materialAnimationState) {
        return screenRenderType(weaponDefinition, materialAnimationState, false);
    }
    
    public static RenderType createMaterialRenderType(final WeaponDefinition weaponDefinition, final String s, final MaterialAnimationState materialAnimationState, final boolean b, final Matrix4f matrix4f, final boolean b2) {
        if (usesShaderPack(b2)) {
            return WeaponRenderPipelines.lL1IiIliiIL1Iili1i1i(Identifier.fromNamespaceAndPath((String)"blockdelta", ShaderPackTextureGenerator.il1LL1Ii1I1L1iLIiiII(weaponDefinition, s)), b, weaponDefinition.materials().material(s).translucent());
        }
        if (s.equals("screen")) {
            return screenRenderType(weaponDefinition, matrix4f, b);
        }
        final RenderSetup.RenderSetupBuilder renderSetup = createRenderSetup(weaponDefinition, s, matrix4f, b);
        final MaterialProperties material = weaponDefinition.materials().material(s);
        bindTexture(renderSetup, weaponDefinition, "Sampler0", material.texture((String)"blade", (String)"blade"));
        bindTexture(renderSetup, weaponDefinition, "NormalSampler", material.texture((String)"normal", (String)"normal"));
        bindTexture(renderSetup, weaponDefinition, "MraSampler", material.texture((String)"mra", (String)"mra"));
        bindTexture(renderSetup, weaponDefinition, "MaskSampler", material.texture((String)"special_mask", (String)"special_mask"));
        bindTexture(renderSetup, weaponDefinition, "PatternSampler", material.texture((String)"energy_pattern", (String)"energy_pattern"));
        bindTexture(renderSetup, weaponDefinition, "FlowSampler", material.texture((String)"flow_pattern", (String)"energy_pattern"));
        bindTexture(renderSetup, weaponDefinition, "NoiseSampler", material.texture((String)"noise_pattern", (String)"energy_pattern"));
        return RenderType.create("blockdelta_weapon_" + s, renderSetup.createRenderSetup());
    }
    
    public static Identifier textureIdentifier(final WeaponDefinition weaponDefinition, final String s) {
        return Identifier.fromNamespaceAndPath((String)"blockdelta", "textures/weapon/" + weaponDefinition.weaponId() + "/" + s + ".png");
    }
    
    private static void bindTexture(final RenderSetup.RenderSetupBuilder renderSetupBuilder, final WeaponDefinition weaponDefinition, final String s, final String s2) {
        WeaponRenderPipelines.illiilIILii11LLILilI(renderSetupBuilder, s, textureIdentifier(weaponDefinition, s2));
    }
    
    public static RenderType materialRenderType(final WeaponDefinition weaponDefinition, final String s, final MaterialAnimationState materialAnimationState, final boolean b) {
        return materialRenderType(weaponDefinition, s, materialAnimationState, b, CelestialLightingSampler.i1liiLLiIIlIIlLI1LLi().IiL1LLIilIIiliLLiLII(materialAnimationState));
    }
}

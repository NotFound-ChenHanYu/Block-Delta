//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.weapon.WeaponDefinition;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public final class WeaponRenderPipelines {
  private static final Identifier identifier;
  private static final BindGroupLayout MATERIAL_SAMPLER_LAYOUT;
  private static final BindGroupLayout SCREEN_SAMPLER_LAYOUT;
  private static final Map<WeaponMaterialKey, PipelinePair> pipelinesByWeaponMaterialKey;

  private WeaponRenderPipelines() {}

  public static RenderPipeline createPipeline(
      final WeaponDefinition weaponDefinition, final String s, final boolean b) {
    final boolean equals = s.equals("screen");
    final boolean translucent = weaponDefinition.materials().material(s).translucent();
    final RenderPipeline.Builder withColorTargetState =
        RenderPipeline.builder(new RenderPipeline.Snippet[] {RenderPipelines.ENTITY_SNIPPET})
            .withLocation(
                Identifier.fromNamespaceAndPath(
                    "blockdelta",
                    "pipeline/weapon/"
                        + weaponDefinition.itemIdentifier()
                        + (b ? "/hand" : "")
                        + "/"
                        + s))
            .withVertexShader(WeaponRenderPipelines.identifier)
            .withFragmentShader(WeaponRenderPipelines.identifier)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withBindGroupLayout(
                equals
                    ? WeaponRenderPipelines.SCREEN_SAMPLER_LAYOUT
                    : WeaponRenderPipelines.MATERIAL_SAMPLER_LAYOUT)
            .withShaderDefine(
                "ALPHA_CUTOUT",
                translucent ? 0.001f : weaponDefinition.materials().material(s).alphaCutout())
            .withCull(false)
            .withColorTargetState(ColorTargetState.DEFAULT);
    if (equals) {
      withColorTargetState.withShaderDefine("BD_SCREEN");
    }
    final RenderPipeline.Builder obj = withColorTargetState;
    Objects.requireNonNull(obj);
    ShaderMaterialUniforms.emitMaterialUniforms(weaponDefinition, s, obj::withShaderDefine);
    if (translucent) {
      withColorTargetState
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
          .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
    }
    final RenderPipeline build = withColorTargetState.build();
    IrisShaderIntegration.setActiveEntity(build, b);
    return build;
  }

  public static RenderType compatibleRenderType(
      final Identifier identifier, final boolean b, final boolean b2) {
    return b2 ? RenderTypes.entityTranslucent(identifier) : RenderTypes.entityCutout(identifier);
  }

  static {
    identifier = Identifier.fromNamespaceAndPath("blockdelta", "core/weapon_renderpearl");
    MATERIAL_SAMPLER_LAYOUT =
        samplerLayout(
            "NormalSampler",
            "MraSampler",
            "MaskSampler",
            "PatternSampler",
            "FlowSampler",
            "NoiseSampler");
    SCREEN_SAMPLER_LAYOUT =
        samplerLayout("Screen01Sampler", "Screen02Sampler", "CircuitSampler", "SpaceSampler");
    pipelinesByWeaponMaterialKey = new HashMap<WeaponMaterialKey, PipelinePair>();
  }

  private static PipelinePair pipelinesForMaterial(
      final WeaponDefinition weapon, final String material) {
    return WeaponRenderPipelines.pipelinesByWeaponMaterialKey.computeIfAbsent(
        new WeaponMaterialKey(weapon, material),
        weaponMaterialKey ->
            new PipelinePair(
                createPipeline(weaponMaterialKey.weapon(), weaponMaterialKey.material(), false),
                createPipeline(weaponMaterialKey.weapon(), weaponMaterialKey.material(), true)));
  }

  public static RenderSetup.RenderSetupBuilder weaponRenderSetup(
      final WeaponDefinition weaponDefinition, final boolean b) {
    return specialRenderSetup(weaponDefinition, b, false);
  }

  public static RenderSetup.RenderSetupBuilder materialRenderSetup(
      final WeaponDefinition weaponDefinition, final String s, final boolean b) {
    final PipelinePair pipelinesForMaterial = pipelinesForMaterial(weaponDefinition, s);
    final RenderSetup.RenderSetupBuilder builder =
        RenderSetup.builder(b ? pipelinesForMaterial.hand() : pipelinesForMaterial.world());
    return weaponDefinition.materials().material(s).translucent()
        ? builder.sortOnUpload()
        : builder;
  }

  public static PlayerModel playerModel(final AbstractClientPlayer abstractClientPlayer) {
    return (PlayerModel)
        ((AvatarRenderer)
                Minecraft.getInstance()
                    .getEntityRenderDispatcher()
                    .getRenderer((Entity) abstractClientPlayer))
            .getModel();
  }

  public static boolean usesTriangles(final RenderType renderType) {
    return renderType.primitiveTopology() == PrimitiveTopology.TRIANGLES;
  }

  public static void preloadWeaponPipelines(final WeaponDefinition weaponDefinition) {
    final Iterator<String> iterator = weaponDefinition.materials().materials().keySet().iterator();
    while (iterator.hasNext()) {
      pipelinesForMaterial(weaponDefinition, iterator.next());
    }
  }

  public static RenderSetup.RenderSetupBuilder specialRenderSetup(
      final WeaponDefinition weaponDefinition, final boolean b, final boolean b2) {
    return materialRenderSetup(weaponDefinition, b ? "screen" : "blade", b2);
  }

  public static RenderPipeline specialPipeline(
      final WeaponDefinition weaponDefinition, final boolean b, final boolean b2) {
    return createPipeline(weaponDefinition, b ? "screen" : "blade", b2);
  }

  public static void bindTexture(
      final RenderSetup.RenderSetupBuilder renderSetupBuilder,
      final String s,
      final Identifier identifier) {
    renderSetupBuilder.withTexture(
        s, identifier, () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
  }

  private static BindGroupLayout samplerLayout(final String... array) {
    final BindGroupLayout.Builder builder = BindGroupLayout.builder();
    for (int length = array.length, i = 0; i < length; ++i) {
      builder.withUniform(array[i], UniformType.COMBINED_IMAGE_SAMPLER);
    }
    return builder.build();
  }
}

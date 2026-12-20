//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.resources.ShaderPackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({FallbackResourceManager.class})
public abstract class ShaderResourceFallbackMixin {
  @Shadow @Final private PackType type;
  @Shadow @Final private String namespace;

  @ModifyVariable(
      method = {"pushInternal"},
      at = {@At("HEAD")},
      argsOnly = true)
  private PackResources wrapShaderPack(final PackResources packResources) {
    return (this.type == PackType.CLIENT_RESOURCES && "blockdelta".equals(this.namespace))
        ? ShaderPackResources.wrap(packResources)
        : packResources;
  }
}

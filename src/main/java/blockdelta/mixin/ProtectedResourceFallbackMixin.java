//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.resources.ProtectedPackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({FallbackResourceManager.class})
public abstract class ProtectedResourceFallbackMixin {
  @Shadow @Final private PackType type;
  @Shadow @Final private String namespace;

  @ModifyVariable(
      method = {"pushInternal"},
      at = {@At("HEAD")},
      argsOnly = true)
  private PackResources wrapProtectedPack(final PackResources packResources) {
    return (this.type == PackType.CLIENT_RESOURCES && "blockdelta".equals(this.namespace))
        ? ProtectedPackResources.wrap(packResources, (ResourceProvider) (Object) this)
        : packResources;
  }
}

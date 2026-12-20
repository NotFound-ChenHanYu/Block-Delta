// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import blockdelta.resources.ProtectedPackResources;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.PackResources;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ FallbackResourceManager.class })
public abstract class ProtectedResourceFallbackMixin
{
    @Shadow
    @Final
    private PackType type;
    @Shadow
    @Final
    private String namespace;
    
    @ModifyVariable(method = { "pushInternal" }, at = { @At("HEAD") }, argsOnly = true)
    private PackResources wrapProtectedPack(final PackResources packResources) {
        return (this.type == PackType.CLIENT_RESOURCES && ((String)"blockdelta").equals(this.namespace)) ? ProtectedPackResources.II1LiiI1I1L1lLIiLii1(packResources, (ResourceProvider)this) : packResources;
    }
}

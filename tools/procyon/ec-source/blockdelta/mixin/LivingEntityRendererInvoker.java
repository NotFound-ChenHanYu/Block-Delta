// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ LivingEntityRenderer.class })
public interface LivingEntityRendererInvoker
{
    @Invoker("addLayer")
    boolean blockdelta$addLayer(final RenderLayer<?, ?> p0);
}

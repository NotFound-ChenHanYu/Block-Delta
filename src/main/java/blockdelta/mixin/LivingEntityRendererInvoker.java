//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({LivingEntityRenderer.class})
public interface LivingEntityRendererInvoker {
  @Invoker("addLayer")
  boolean blockdelta$addLayer(final RenderLayer<?, ?> p0);
}

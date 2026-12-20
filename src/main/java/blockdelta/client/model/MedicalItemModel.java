//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.render.MedicalSpecialModelRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class MedicalItemModel implements ItemModel {
  private final ItemModel delegate;
  private final MedicalSpecialModelRenderer renderer;
  private static final Vector3fc[] vectors;

  public MedicalItemModel(final ItemModel delegate) {
    this.renderer = new MedicalSpecialModelRenderer();
    this.delegate = delegate;
  }

  public void update(
      final ItemStackRenderState itemStackRenderState,
      final ItemStack itemStack,
      final ItemModelResolver itemModelResolver,
      final ItemDisplayContext itemDisplayContext,
      final ClientLevel clientLevel,
      final ItemOwner itemOwner,
      final int n) {
    if (itemDisplayContext == ItemDisplayContext.GUI) {
      this.delegate.update(
          itemStackRenderState,
          itemStack,
          itemModelResolver,
          itemDisplayContext,
          clientLevel,
          itemOwner,
          n);
      return;
    }
    itemStackRenderState.appendModelIdentityElement((Object) this);
    final ItemStackRenderState.LayerRenderState layer = itemStackRenderState.newLayer();
    layer.setExtents(() -> MedicalItemModel.vectors);
    layer.setupSpecialModel(
        (SpecialModelRenderer) this.renderer, (Object) this.renderer.extractArgument(itemStack));
  }

  static {
    vectors = new Vector3fc[] {(Vector3fc) new Vector3f(), (Vector3fc) new Vector3f(1.0f)};
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.render.ItemRenderContext;
import blockdelta.client.render.WeaponSpecialModelRenderer;
import blockdelta.common.weapon.WeaponDefinition;
import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class WeaponItemModel implements ItemModel {
  private final Matrix4fc transform;
  private final WeaponSpecialModelRenderer renderer;
  private final Supplier<Vector3fc[]> thirdPersonExtents;
  private final Supplier<Vector3fc[]> firstPersonExtents;
  private final Supplier<Vector3fc[]> inventoryExtents;
  private final ModelRenderProperties renderProperties;

  public void update(
      final ItemStackRenderState itemStackRenderState,
      final ItemStack itemStack,
      final ItemModelResolver itemModelResolver,
      final ItemDisplayContext itemDisplayContext,
      final ClientLevel clientLevel,
      final ItemOwner itemOwner,
      final int n) {
    itemStackRenderState.appendModelIdentityElement((Object) this);
    itemStackRenderState.appendModelIdentityElement((Object) itemDisplayContext);
    itemStackRenderState.setAnimated();
    final ItemStackRenderState.LayerRenderState layer = itemStackRenderState.newLayer();
    final boolean b =
        itemDisplayContext == ItemDisplayContext.GUI
            || itemDisplayContext == ItemDisplayContext.FIXED;
    final boolean b2 =
        itemDisplayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
            || itemDisplayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
    layer.setExtents(
        (Supplier)
            (b ? this.inventoryExtents : (b2 ? this.thirdPersonExtents : this.firstPersonExtents)));
    layer.setLocalTransform(this.transform);
    final ItemRenderContext argument =
        this.renderer.argument(itemStack, b, itemDisplayContext == ItemDisplayContext.GUI, b2);
    itemStackRenderState.appendModelIdentityElement((Object) argument);
    layer.setupSpecialModel((SpecialModelRenderer) this.renderer, (Object) argument);
    this.renderProperties.applyToLayer(layer, itemDisplayContext);
    if (itemStack.hasFoil()) {
      layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
      itemStackRenderState.appendModelIdentityElement(
          (Object) ItemStackRenderState.FoilType.STANDARD);
    }
  }

  public static WeaponItemModel bake(
      final WeaponDefinition weaponDefinition,
      final ItemModel.BakingContext bakingContext,
      final Identifier identifier,
      final Matrix4fc matrix4fc) {
    final ModelBaker blockModelBaker = bakingContext.blockModelBaker();
    final ResolvedModel model = blockModelBaker.getModel(identifier);
    return new WeaponItemModel(
        weaponDefinition,
        ModelRenderProperties.fromResolvedModel(blockModelBaker, model, model.getTopTextureSlots()),
        matrix4fc);
  }

  private WeaponItemModel(
      final WeaponDefinition weaponDefinition,
      final ModelRenderProperties renderProperties,
      final Matrix4fc matrix4fc) {
    this.renderProperties = renderProperties;
    this.transform = (Matrix4fc) new Matrix4f(matrix4fc);
    this.renderer = new WeaponSpecialModelRenderer(weaponDefinition);
    this.firstPersonExtents =
        Suppliers.memoize(() -> {
          final ArrayList list = new ArrayList();
          this.renderer.getExtents(vector3fc -> list.add(new Vector3f(vector3fc)));
          return (Vector3fc[]) list.toArray(Vector3fc[]::new);
        });
    this.inventoryExtents =
        Suppliers.memoize(() -> {
          final ArrayList list = new ArrayList();
          this.renderer.getExtents(true, vector3fc -> list.add(new Vector3f(vector3fc)));
          return (Vector3fc[]) list.toArray(Vector3fc[]::new);
        });
    this.thirdPersonExtents =
        Suppliers.memoize(() -> {
          final ArrayList list = new ArrayList();
          this.renderer.getExtents(false, true, vector3fc -> list.add(new Vector3f(vector3fc)));
          return (Vector3fc[]) list.toArray(Vector3fc[]::new);
        });
  }
}

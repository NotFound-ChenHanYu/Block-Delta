//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.FirstPersonPoseSampler;
import blockdelta.client.model.RenderMesh;
import blockdelta.client.model.WeaponFormGeometry;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponItemIdentity;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class WeaponSpecialModelRenderer implements SpecialModelRenderer<ItemRenderContext> {
  private static final Matrix4f matrix;
  private final WeaponDefinition weapon;

  public void getExtents(final Consumer<Vector3fc> consumer) {
    this.getExtents(false, consumer);
  }

  public ItemRenderContext extractArgument(final ItemStack itemStack) {
    return this.argument(itemStack, false);
  }

  public ItemRenderContext argument(
      final ItemStack itemStack, final boolean b, final boolean gui, final boolean held) {
    return new ItemRenderContext(
        WeaponFormGeometry.displayState(this.weapon, WeaponItemIdentity.form(itemStack), b),
        gui,
        held);
  }

  public ItemRenderContext argument(final ItemStack itemStack, final boolean b, final boolean b2) {
    return this.argument(itemStack, b, b2, false);
  }

  public ItemRenderContext argument(final ItemStack itemStack, final boolean b) {
    return this.argument(itemStack, b, false);
  }

  public void submit(
      final ItemRenderContext itemRenderContext,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final int n2,
      final boolean b,
      final int n3) {
    final WeaponDisplayState weaponDisplayState =
        (itemRenderContext == null)
            ? WeaponFormGeometry.displayState(this.weapon, null, false)
            : itemRenderContext.display();
    final List<RenderMesh> list =
        weaponDisplayState.presentation()
            ? WeaponFormGeometry.meshesForForm(this.weapon, weaponDisplayState.form())
            : FirstPersonPoseSampler.meshesForForm(this.weapon, weaponDisplayState.form());
    poseStack.pushPose();
    poseStack.mulPose(
        (Matrix4fc)
            ((itemRenderContext != null && itemRenderContext.held())
                ? WeaponFormGeometry.formTransform(this.weapon, weaponDisplayState.form())
                : WeaponSpecialModelRenderer.matrix));
    final Minecraft instance = Minecraft.getInstance();
    WeaponMeshRenderer.renderMaterialMeshes(
        this.weapon,
        list,
        this.weapon
            .materials()
            .sampleAnimation(
                this.weapon.clipAlias(weaponDisplayState.form(), "idle"),
                0.0,
                (instance.level == null)
                    ? (Util.getMillis() / 1000.0)
                    : (instance.level.getGameTime() / 20.0)),
        poseStack,
        submitNodeCollector,
        n,
        n2,
        n3,
        false,
        itemRenderContext != null && itemRenderContext.gui());
    poseStack.popPose();
  }

  public void getExtents(final boolean b, final Consumer<Vector3fc> consumer) {
    this.getExtents(b, false, consumer);
  }

  static {
    matrix = WeaponFormGeometry.identityTransform();
  }

  public void getExtents(final boolean b, final boolean b2, final Consumer<Vector3fc> consumer) {
    final Vector3f vector3f = new Vector3f(Float.POSITIVE_INFINITY);
    final Vector3f vector3f2 = new Vector3f(Float.NEGATIVE_INFINITY);
    final Vector3f vector3f3 = new Vector3f();
    for (final String s : this.weapon.forms()) {
      final Matrix4f matrix4f =
          b2 ? WeaponFormGeometry.formTransform(this.weapon, s) : WeaponSpecialModelRenderer.matrix;
      final Iterator<RenderMesh> iterator2 =
          (b
                  ? WeaponFormGeometry.meshesForForm(this.weapon, s)
                  : FirstPersonPoseSampler.meshesForClip(this.weapon, s))
              .iterator();
      while (iterator2.hasNext()) {
        final float[] normals = (iterator2.next()).positions();
        for (int i = 0; i < normals.length; i += 3) {
          matrix4f.transformPosition(vector3f3.set(normals[i], normals[i + 1], normals[i + 2]));
          vector3f.min((Vector3fc) vector3f3);
          vector3f2.max((Vector3fc) vector3f3);
        }
      }
    }
    for (int j = 0; j < 8; ++j) {
      consumer.accept(
          (Vector3fc)
              new Vector3f(
                  ((j & 0x1) == 0x0) ? vector3f.x : vector3f2.x,
                  ((j & 0x2) == 0x0) ? vector3f.y : vector3f2.y,
                  ((j & 0x4) == 0x0) ? vector3f.z : vector3f2.z));
    }
  }

  public WeaponSpecialModelRenderer(final WeaponDefinition weapon) {
    this.weapon = weapon;
  }
}

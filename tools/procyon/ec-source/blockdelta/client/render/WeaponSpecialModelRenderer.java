// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import java.util.Iterator;
import org.joml.Vector3f;
import blockdelta.client.model.RenderMesh;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4fc;
import blockdelta.client.animation.FirstPersonPoseSampler;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import blockdelta.client.model.WeaponFormGeometry;
import blockdelta.common.weapon.WeaponItemIdentity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import java.util.function.Consumer;
import blockdelta.common.weapon.WeaponDefinition;
import org.joml.Matrix4f;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

public final class WeaponSpecialModelRenderer implements SpecialModelRenderer<iLIillii1Iii1IIi1II1>
{
    private static final Matrix4f matrix;
    private final WeaponDefinition weapon;
    
    public void getExtents(final Consumer<Vector3fc> consumer) {
        this.getExtents(false, consumer);
    }
    
    public iLIillii1Iii1IIi1II1 extractArgument(final ItemStack itemStack) {
        return this.argument(itemStack, false);
    }
    
    public iLIillii1Iii1IIi1II1 argument(final ItemStack itemStack, final boolean b, final boolean b2, final boolean b3) {
        return new iLIillii1Iii1IIi1II1(WeaponFormGeometry.displayState(this.weapon, WeaponItemIdentity.l11IIliiIL1IlLiiiii1(itemStack), b), b2, b3);
    }
    
    public iLIillii1Iii1IIi1II1 argument(final ItemStack itemStack, final boolean b, final boolean b2) {
        return this.argument(itemStack, b, b2, false);
    }
    
    public iLIillii1Iii1IIi1II1 argument(final ItemStack itemStack, final boolean b) {
        return this.argument(itemStack, b, false);
    }
    
    public void submit(final iLIillii1Iii1IIi1II1 ilIillii1Iii1IIi1II1, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int n, final int n2, final boolean b, final int n3) {
        final WeaponFormGeometry.iIiiI1IILillIIiIiLII iIiiI1IILillIIiIiLII = (ilIillii1Iii1IIi1II1 == null) ? WeaponFormGeometry.displayState(this.weapon, null, false) : ilIillii1Iii1IIi1II1.display();
        final List<RenderMesh> list = iIiiI1IILillIIiIiLII.presentation() ? WeaponFormGeometry.meshesForForm(this.weapon, iIiiI1IILillIIiIiLII.form()) : FirstPersonPoseSampler.meshesForForm(this.weapon, iIiiI1IILillIIiIiLII.form());
        poseStack.pushPose();
        poseStack.mulPose((Matrix4fc)((ilIillii1Iii1IIi1II1 != null && ilIillii1Iii1IIi1II1.held()) ? WeaponFormGeometry.formTransform(this.weapon, iIiiI1IILillIIiIiLII.form()) : WeaponSpecialModelRenderer.matrix));
        final Minecraft instance = Minecraft.getInstance();
        WeaponMeshRenderer.lILi1lIlLliiL11iILli(this.weapon, list, this.weapon.materials().sampleAnimation(this.weapon.soundForClip(iIiiI1IILillIIiIiLII.form(), (String)"idle"), 0.0, (instance.level == null) ? (Util.getMillis() / 1000.0) : (instance.level.getGameTime() / 20.0)), poseStack, submitNodeCollector, n, n2, n3, false, ilIillii1Iii1IIi1II1 != null && ilIillii1Iii1IIi1II1.gui());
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
        for (final String s : this.weapon.soundEvents()) {
            final Matrix4f matrix4f = b2 ? WeaponFormGeometry.formTransform(this.weapon, s) : WeaponSpecialModelRenderer.matrix;
            final Iterator<RenderMesh> iterator2 = (b ? WeaponFormGeometry.meshesForForm(this.weapon, s) : FirstPersonPoseSampler.meshesForClip(this.weapon, s)).iterator();
            while (iterator2.hasNext()) {
                final float[] normals = ((RenderMesh)iterator2.next()).normals();
                for (int i = 0; i < normals.length; i += 3) {
                    matrix4f.transformPosition(vector3f3.set(normals[i], normals[i + 1], normals[i + 2]));
                    vector3f.min((Vector3fc)vector3f3);
                    vector3f2.max((Vector3fc)vector3f3);
                }
            }
        }
        for (int j = 0; j < 8; ++j) {
            consumer.accept((Vector3fc)new Vector3f(((j & 0x1) == 0x0) ? vector3f.x : vector3f2.x, ((j & 0x2) == 0x0) ? vector3f.y : vector3f2.y, ((j & 0x4) == 0x0) ? vector3f.z : vector3f2.z));
        }
    }
    
    public WeaponSpecialModelRenderer(final WeaponDefinition weapon) {
        this.weapon = weapon;
    }
    
    record iLIillii1Iii1IIi1II1(WeaponFormGeometry.iIiiI1IILillIIiIiLII display, boolean gui, boolean held) {
        public iLIillii1Iii1IIi1II1(final WeaponFormGeometry.iIiiI1IILillIIiIiLII iIiiI1IILillIIiIiLII, final boolean b) {
            this(iIiiI1IILillIIiIiLII, b, false);
        }
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.animation.CameraAnimationLibrary;
import org.joml.Quaternionfc;
import net.minecraft.util.Util;
import blockdelta.client.BlockDeltaClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.joml.Quaternionf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.joml.Vector3f;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ Camera.class })
public abstract class CameraMixin
{
    @Shadow
    @Final
    private Vector3f up;
    @Shadow
    private int matrixPropertiesDirty;
    @Shadow
    private Vec3 position;
    @Shadow
    private Entity entity;
    @Shadow
    @Final
    private Quaternionf rotation;
    @Shadow
    @Final
    private Vector3f forwards;
    @Shadow
    private boolean detached;
    @Shadow
    @Final
    private Vector3f left;
    
    @Inject(method = { "alignWithEntity" }, at = { @At("TAIL") })
    private void llL1Li1I1I1illiLI1I1(final float n, final CallbackInfo callbackInfo) {
        final Minecraft instance = Minecraft.getInstance();
        if (!this.detached && this.entity != null && this.entity == instance.player && !instance.player.isScoping() && !instance.player.isSleeping() && !instance.player.isSpectator()) {
            final CameraAnimationLibrary.ii1Lil11Ll11lI11iiii li1lliIllI1iII1lIlli = BlockDeltaClient.animationController.li1lliIllI1iII1lIlli((double)Util.getMillis() / 1000.0);
            final Vector3f rotate = li1lliIllI1iII1lIlli.position().rotate((Quaternionfc)this.rotation);
            this.position = this.position.add((double)rotate.x, (double)rotate.y, (double)rotate.z);
            this.rotation.mul((Quaternionfc)li1lliIllI1iII1lIlli.rotation()).normalize();
            this.forwards.set(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)this.rotation);
            this.up.set(0.0f, 1.0f, 0.0f).rotate((Quaternionfc)this.rotation);
            this.left.set(-1.0f, 0.0f, 0.0f).rotate((Quaternionfc)this.rotation);
            this.matrixPropertiesDirty |= 0x3;
        }
    }
}

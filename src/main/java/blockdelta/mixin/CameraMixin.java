//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.BlockDeltaClient;
import blockdelta.client.animation.CameraPose;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Camera.class})
public abstract class CameraMixin {
  @Shadow @Final private Vector3f up;
  @Shadow private int matrixPropertiesDirty;
  @Shadow private Vec3 position;
  @Shadow private Entity entity;
  @Shadow @Final private Quaternionf rotation;
  @Shadow @Final private Vector3f forwards;
  @Shadow private boolean detached;
  @Shadow @Final private Vector3f left;

  @Inject(
      method = {"alignWithEntity"},
      at = {@At("TAIL")})
  private void applyAnimatedCamera(final float n, final CallbackInfo callbackInfo) {
    final Minecraft instance = Minecraft.getInstance();
    if (!this.detached
        && this.entity != null
        && this.entity == instance.player
        && !instance.player.isScoping()
        && !instance.player.isSleeping()
        && !instance.player.isSpectator()) {
      final CameraPose sampleCamera =
          BlockDeltaClient.animationController.sampleCamera((double) Util.getMillis() / 1000.0);
      final Vector3f rotate = sampleCamera.position().rotate((Quaternionfc) (Object) this.rotation);
      this.position = this.position.add((double) rotate.x, (double) rotate.y, (double) rotate.z);
      this.rotation.mul((Quaternionfc) sampleCamera.rotation()).normalize();
      this.forwards.set(0.0f, 0.0f, -1.0f).rotate((Quaternionfc) (Object) this.rotation);
      this.up.set(0.0f, 1.0f, 0.0f).rotate((Quaternionfc) (Object) this.rotation);
      this.left.set(-1.0f, 0.0f, 0.0f).rotate((Quaternionfc) (Object) this.rotation);
      this.matrixPropertiesDirty |= 0x3;
    }
  }
}

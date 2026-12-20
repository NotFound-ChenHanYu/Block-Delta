//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.animation.CrawlingStateAccess;
import blockdelta.common.weapon.WeaponRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Player.class})
public abstract class PlayerCrawlingMixin implements CrawlingStateAccess {
  @Unique private boolean crawling;
  @Unique private Object lastLevel;

  @Inject(
      method = {"updatePlayerPose"},
      at = {@At("HEAD")},
      cancellable = true)
  private void updateCrawlingPose(final CallbackInfo callbackInfo) {
    final Player player = (Player) (Object) this;
    if (this.lastLevel != player.level()
        || !player.isAlive()
        || player.isSpectator()
        || player.isPassenger()
        || player.isSleeping()
        || player.isFallFlying()
        || player.isAutoSpinAttack()
        || player.isInWater()
        || player.getAbilities().flying) {
      this.crawling = false;
    }
    if (this.crawling
        && player
            .level()
            .noCollision(
                (Entity) player,
                player
                    .getDimensions(Pose.SWIMMING)
                    .makeBoundingBox(player.position())
                    .deflate(1.0E-7))) {
      player.setSprinting(false);
      player.setPose(Pose.SWIMMING);
      callbackInfo.cancel();
    }
  }

  @Override
  public void setCrawling(final boolean crawling) {
    this.crawling = crawling;
    this.lastLevel = ((Player) (Object) this).level();
  }

  @Override
  public boolean isCrawling() {
    return this.crawling;
  }

  @Inject(
      method = {"attack"},
      at = {@At("HEAD")},
      cancellable = true)
  private void stopCrawlingOnWeaponAction(final Entity entity, final CallbackInfo callbackInfo) {
    if (WeaponRegistry.findWeapon(
            BuiltInRegistries.ITEM
                .getKey(((Player) (Object) this).getMainHandItem().getItem())
                .toString())
        != null) {
      callbackInfo.cancel();
    }
  }
}

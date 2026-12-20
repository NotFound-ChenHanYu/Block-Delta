//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.common.weapon.ServerMeleeCombat;
import blockdelta.common.weapon.ServerWeaponHooks;
import blockdelta.common.weapon.WeaponInventoryGuard;
import blockdelta.common.weapon.WeaponItemIdentity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ServerPlayer.class})
public abstract class ServerPlayerMixin {
  @Inject(
      method = {"tick"},
      at = {@At("TAIL")})
  private void updateWeaponState(final CallbackInfo callbackInfo) {
    WeaponInventoryGuard.synchronizeInventory((ServerPlayer) (Object) this);
    WeaponItemIdentity.updatePlayer((ServerPlayer) (Object) this);
    ServerMeleeCombat.tickPlayer((ServerPlayer) (Object) this);
    ServerWeaponHooks.tickPlayer((ServerPlayer) (Object) this);
  }

  @Inject(
      method = {"awardKillScore"},
      at = {@At("TAIL")})
  private void handleWeaponMeleeDamage(
      final Entity entity, final DamageSource damageSource, final CallbackInfo callbackInfo) {
    if (entity != (Object) this && entity instanceof LivingEntity) {
      WeaponItemIdentity.removePlayer((ServerPlayer) (Object) this);
    }
  }
}

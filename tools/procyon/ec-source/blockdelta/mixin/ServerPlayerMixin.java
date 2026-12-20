// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.common.weapon.ServerWeaponHooks;
import blockdelta.common.weapon.ServerMeleeCombat;
import blockdelta.common.weapon.WeaponItemIdentity;
import blockdelta.common.weapon.WeaponInventoryGuard;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ ServerPlayer.class })
public abstract class ServerPlayerMixin
{
    @Inject(method = { "tick" }, at = { @At("TAIL") })
    private void updateWeaponState(final CallbackInfo callbackInfo) {
        WeaponInventoryGuard.synchronizeInventory((ServerPlayer)this);
        WeaponItemIdentity.ll1I1I1lliIiIlllIL1i((ServerPlayer)this);
        ServerMeleeCombat.ILliILL1LlIiIL1L1L1L((ServerPlayer)this);
        ServerWeaponHooks.IilIlLiIllLIILiLliLI((ServerPlayer)this);
    }
    
    @Inject(method = { "awardKillScore" }, at = { @At("TAIL") })
    private void handleWeaponMeleeDamage(final Entity entity, final DamageSource damageSource, final CallbackInfo callbackInfo) {
        if (entity != this && entity instanceof LivingEntity) {
            WeaponItemIdentity.IL1I1li1lLil1liilLIL((ServerPlayer)this);
        }
    }
}

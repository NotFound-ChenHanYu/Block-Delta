// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import blockdelta.common.weapon.WeaponRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import blockdelta.client.animation.CrawlingStateAccess;

@Mixin({ Player.class })
public abstract class PlayerCrawlingMixin implements CrawlingStateAccess
{
    @Unique
    private boolean iiiILlIi1Il1LLL1llIL;
    @Unique
    private Object iIl1illlLlI1lIiILlll;
    
    @Inject(method = { "updatePlayerPose" }, at = { @At("HEAD") }, cancellable = true)
    private void ilIIlLIlIIlIil1lLLIL(final CallbackInfo callbackInfo) {
        final Player player = (Player)this;
        if (this.iIl1illlLlI1lIiILlll != player.level() || !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isSleeping() || player.isFallFlying() || player.isAutoSpinAttack() || player.isInWater() || player.getAbilities().flying) {
            this.iiiILlIi1Il1LLL1llIL = false;
        }
        if (this.iiiILlIi1Il1LLL1llIL && player.level().noCollision((Entity)player, player.getDimensions(Pose.SWIMMING).makeBoundingBox(player.position()).deflate(1.0E-7))) {
            player.setSprinting(false);
            player.setPose(Pose.SWIMMING);
            callbackInfo.cancel();
        }
    }
    
    @Override
    public void l1iiL11ilI1ll11l1Ll1(final boolean iiiILlIi1Il1LLL1llIL) {
        this.iiiILlIi1Il1LLL1llIL = iiiILlIi1Il1LLL1llIL;
        this.iIl1illlLlI1lIiILlll = ((Player)this).level();
    }
    
    @Override
    public boolean i1IiiIllLIi1lI1LLLLI() {
        return this.iiiILlIi1Il1LLL1llIL;
    }
    
    @Inject(method = { "attack" }, at = { @At("HEAD") }, cancellable = true)
    private void I1ilLl1I111iiLLl11ll(final Entity entity, final CallbackInfo callbackInfo) {
        if (WeaponRegistry.findWeapon(BuiltInRegistries.ITEM.getKey((Object)((Player)this).getMainHandItem().getItem()).toString()) != null) {
            callbackInfo.cancel();
        }
    }
}

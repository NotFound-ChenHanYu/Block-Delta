// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.Unique;
import blockdelta.client.render.PlayerWeaponRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import blockdelta.client.animation.WeaponRenderStateAccess;

@Mixin({ AvatarRenderState.class })
public abstract class AvatarRenderStateMixin implements WeaponRenderStateAccess
{
    @Unique
    private PlayerWeaponRenderState blockdeltaWeaponRenderState;
    
    @Override
    public PlayerWeaponRenderState blockdeltaWeaponRenderState() {
        return this.blockdeltaWeaponRenderState;
    }
    
    @Override
    public void setBlockdeltaWeaponRenderState(final PlayerWeaponRenderState blockdeltaWeaponRenderState) {
        this.blockdeltaWeaponRenderState = blockdeltaWeaponRenderState;
    }
}

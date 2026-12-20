// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.WeaponHudRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import blockdelta.client.BlockDeltaClient;
import net.minecraft.client.AttackIndicatorStatus;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ Hud.class })
public abstract class HudMixin
{
    @Shadow
    private boolean isHidden;
    
    @ModifyExpressionValue(method = { "extractCrosshair", "extractItemHotbar" }, at = { @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;") })
    private Object hideAttackIndicator(final Object o) {
        return (o instanceof AttackIndicatorStatus && BlockDeltaClient.animationController.ll11IIIl1iLIiLILllII()) ? AttackIndicatorStatus.OFF : o;
    }
    
    @Inject(method = { "extractCrosshair" }, at = { @At("TAIL") })
    private void renderWeaponHud(final GuiGraphicsExtractor guiGraphicsExtractor, final DeltaTracker deltaTracker, final CallbackInfo callbackInfo) {
        WeaponHudRenderer.renderHud(guiGraphicsExtractor);
    }
    
    @Inject(method = { "extractRenderState" }, at = { @At("TAIL") })
    private void renderWeaponCrosshair(final GuiGraphicsExtractor guiGraphicsExtractor, final DeltaTracker deltaTracker, final CallbackInfo callbackInfo) {
        WeaponHudRenderer.renderCrosshair(guiGraphicsExtractor, deltaTracker.getGameTimeDeltaPartialTick(false), this.isHidden || Minecraft.getInstance().gui.screen() != null);
    }
}

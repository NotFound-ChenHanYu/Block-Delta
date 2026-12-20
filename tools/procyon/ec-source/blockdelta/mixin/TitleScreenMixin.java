// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.client.gui.screens.Screen;
import blockdelta.client.screen.DisclaimerScreen;
import net.minecraft.client.Minecraft;
import blockdelta.client.screen.DisclaimerAcceptance;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ TitleScreen.class })
public abstract class TitleScreenMixin
{
    @Unique
    private static boolean IiLiLiI11Li1llILIILi;
    
    @Inject(method = { "init" }, at = { @At("TAIL") })
    private void showDisclaimer(final CallbackInfo callbackInfo) {
        final boolean b = FabricLoader.getInstance().isDevelopmentEnvironment() && Boolean.getBoolean("blockdelta.debug.disclaimerPreview") && !TitleScreenMixin.IiLiLiI11Li1llILIILi;
        if (DisclaimerAcceptance.accepted && !b) {
            return;
        }
        if (b) {
            TitleScreenMixin.IiLiLiI11Li1llILIILi = true;
        }
        Minecraft.getInstance().setScreenAndShow((Screen)new DisclaimerScreen((Screen)this, b));
    }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.screen.DisclaimerAcceptance;
import blockdelta.client.screen.DisclaimerScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public abstract class TitleScreenMixin {
  @Unique private static boolean disclaimerShown;

  @Inject(
      method = {"init"},
      at = {@At("TAIL")})
  private void showDisclaimer(final CallbackInfo callbackInfo) {
    final boolean b =
        FabricLoader.getInstance().isDevelopmentEnvironment()
            && Boolean.getBoolean("blockdelta.debug.disclaimerPreview")
            && !disclaimerShown;
    if (DisclaimerAcceptance.accepted && !b) {
      return;
    }
    if (b) {
      TitleScreenMixin.disclaimerShown = true;
    }
    Minecraft.getInstance()
        .setScreenAndShow((Screen) new DisclaimerScreen((Screen) (Object) this, b));
  }
}

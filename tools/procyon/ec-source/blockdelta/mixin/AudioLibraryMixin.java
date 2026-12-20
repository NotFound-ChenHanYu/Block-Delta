// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import blockdelta.client.sound.OpenAlEnvironmentalEffects;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.audio.Library;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ Library.class })
public abstract class AudioLibraryMixin
{
    @Inject(method = { "cleanup" }, at = { @At("HEAD") })
    private void releaseEnvironmentalEffects(final CallbackInfo callbackInfo) {
        OpenAlEnvironmentalEffects.llIlIi11L1lLIii1I11L();
    }
}

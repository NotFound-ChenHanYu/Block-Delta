// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import blockdelta.client.sound.ReverbEstimator;
import org.spongepowered.asm.mixin.Unique;
import blockdelta.client.sound.OpenAlEnvironmentalEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Mixin;
import blockdelta.client.sound.EnvironmentalAudioChannel;

@Mixin({ Channel.class })
public abstract class AudioChannelMixin implements EnvironmentalAudioChannel
{
    @Shadow
    @Final
    private int source;
    @Unique
    private OpenAlEnvironmentalEffects environmentalEffects;
    
    @Override
    public void applyEnvironment(final ReverbEstimator.ll11l11liLLLII1L1lII ll11l11liLLLII1L1lII) {
        if (this.environmentalEffects == null) {
            this.environmentalEffects = new OpenAlEnvironmentalEffects();
        }
        this.environmentalEffects.Ilil1l1Ii1I11IIIlll1(this.source, ll11l11liLLLII1L1lII);
    }
    
    @Inject(method = { "destroy" }, at = { @At("HEAD") })
    private void releaseEnvironmentalEffects(final CallbackInfo callbackInfo) {
        if (this.environmentalEffects != null) {
            this.environmentalEffects.IL1lli1LiIL11iiIiIll(this.source);
        }
    }
}

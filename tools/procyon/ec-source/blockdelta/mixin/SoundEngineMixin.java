// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.mixin;

import java.util.function.BiConsumer;
import org.spongepowered.asm.mixin.Unique;
import blockdelta.client.sound.SpatialAudioRuntime;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import blockdelta.client.sound.OpenAlEnvironmentalEffects;
import java.util.stream.Stream;
import blockdelta.client.sound.EnvironmentalAudioChannel;
import com.mojang.blaze3d.audio.Channel;
import blockdelta.client.sound.ReverbEstimator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.resources.sounds.SoundInstance;
import java.util.Map;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ SoundEngine.class })
public abstract class SoundEngineMixin
{
    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
    @Shadow
    @Final
    private ChannelAccess channelAccess;
    
    @Inject(method = { "play" }, at = { @At("RETURN") })
    private void applyEnvironmentOnPlay(final SoundInstance soundInstance, final CallbackInfoReturnable<SoundEngine.PlayResult> callbackInfoReturnable) {
        this.applySoundEnvironment(soundInstance, this.instanceToChannel.get(soundInstance));
    }
    
    @Inject(method = { "stopAll" }, at = { @At("RETURN") })
    private void updateChannelEnvironment(final CallbackInfo callbackInfo) {
        this.channelAccess.executeOnChannels(p0 -> OpenAlEnvironmentalEffects.llIlIi11L1lLIii1I11L());
    }
    
    @Unique
    private void applySoundEnvironment(final SoundInstance soundInstance, final ChannelAccess.ChannelHandle channelHandle) {
        if (channelHandle != null && soundInstance instanceof SpatialAudioRuntime.liliI1LIllllIIILilll && ((SpatialAudioRuntime.liliI1LIllllIIILilll)soundInstance).independentEnvironment()) {
            channelHandle.execute(channel -> {
                final SpatialAudioRuntime.liliI1LIllllIIILilll liliI1LIllllIIILilll;
                liliI1LIllllIIILilll.environment();
                ((EnvironmentalAudioChannel)channel).applyEnvironment(ll11l11liLLLII1L1lII);
            });
        }
    }
    
    @Inject(method = { "tick" }, at = { @At("RETURN") })
    private void pauseEnvironmentalSounds(final boolean b, final CallbackInfo callbackInfo) {
        if (!b) {
            this.instanceToChannel.forEach(this::applySoundEnvironment);
        }
        this.channelAccess.executeOnChannels(p0 -> OpenAlEnvironmentalEffects.l1LLIl11Lli11liliilI());
    }
}

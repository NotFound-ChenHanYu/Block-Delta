//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.sound.EnvironmentalAudioChannel;
import blockdelta.client.sound.FollowingSoundInstance;
import blockdelta.client.sound.OpenAlEnvironmentalEffects;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SoundEngine.class})
public abstract class SoundEngineMixin {
  @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;
  @Shadow @Final private ChannelAccess channelAccess;

  @Inject(
      method = {"play"},
      at = {@At("RETURN")})
  private void applyEnvironmentOnPlay(
      final SoundInstance soundInstance,
      final CallbackInfoReturnable<SoundEngine.PlayResult> callbackInfoReturnable) {
    this.applySoundEnvironment(soundInstance, this.instanceToChannel.get(soundInstance));
  }

  @Inject(
      method = {"stopAll"},
      at = {@At("RETURN")})
  private void updateChannelEnvironment(final CallbackInfo callbackInfo) {
    this.channelAccess.executeOnChannels(p0 -> OpenAlEnvironmentalEffects.reset());
  }

  @Unique
  private void applySoundEnvironment(
      final SoundInstance soundInstance, final ChannelAccess.ChannelHandle channelHandle) {
    if (channelHandle != null
        && soundInstance instanceof FollowingSoundInstance
        && ((FollowingSoundInstance) soundInstance).independentEnvironment()) {
      channelHandle.execute(channel ->
          ((EnvironmentalAudioChannel) channel)
              .applyEnvironment(((FollowingSoundInstance) soundInstance).environment()));
    }
  }

  @Inject(
      method = {"tick"},
      at = {@At("RETURN")})
  private void pauseEnvironmentalSounds(final boolean b, final CallbackInfo callbackInfo) {
    if (!b) {
      this.instanceToChannel.forEach(this::applySoundEnvironment);
    }
    this.channelAccess.executeOnChannels(p0 -> OpenAlEnvironmentalEffects.releaseAll());
  }
}

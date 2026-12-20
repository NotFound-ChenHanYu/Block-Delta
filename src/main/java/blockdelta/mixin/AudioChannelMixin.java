//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.sound.AcousticFilterParameters;
import blockdelta.client.sound.EnvironmentalAudioChannel;
import blockdelta.client.sound.OpenAlEnvironmentalEffects;
import com.mojang.blaze3d.audio.Channel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Channel.class})
public abstract class AudioChannelMixin implements EnvironmentalAudioChannel {
  @Shadow @Final private int source;
  @Unique private OpenAlEnvironmentalEffects environmentalEffects;

  @Override
  public void applyEnvironment(final AcousticFilterParameters acousticFilterParameters) {
    if (this.environmentalEffects == null) {
      this.environmentalEffects = new OpenAlEnvironmentalEffects();
    }
    this.environmentalEffects.applyEnvironment(this.source, acousticFilterParameters);
  }

  @Inject(
      method = {"destroy"},
      at = {@At("HEAD")})
  private void releaseEnvironmentalEffects(final CallbackInfo callbackInfo) {
    if (this.environmentalEffects != null) {
      this.environmentalEffects.releaseSource(this.source);
    }
  }
}

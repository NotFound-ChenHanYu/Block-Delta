//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.ArrayList;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

public final class OpenAlEnvironmentalEffects {
  private boolean failed;
  private static final ArrayList<OpenAlEffectLease> openAlEffectLeases;
  private int auxiliaryEffectSlot;
  private long audioContext;
  private int reverbEffect;
  private int lowPassFilter;
  private float reverbDecaySeconds;
  private boolean reverbLeaseAcquired;
  private boolean auxiliarySendsAvailable;
  private static final blockdelta.client.sound.OpenAlEffectBudget replayWindow;

  private static void deleteEffect(final long n, final int n2, final int n3) {
    EXTEfx.alAuxiliaryEffectSloti(n2, 1, 0);
    EXTEfx.alDeleteAuxiliaryEffectSlots(n2);
    if (n3 != 0) {
      EXTEfx.alDeleteEffects(n3);
    }
    (OpenAlEnvironmentalEffects.replayWindow).release(n);
  }

  static {
    replayWindow = new blockdelta.client.sound.OpenAlEffectBudget();
    openAlEffectLeases = new ArrayList<OpenAlEffectLease>();
  }

  private void checkAlError(final int n) {
    try {
      this.detachSource(n, false);
      AL10.alGetError();
    } catch (final IllegalStateException | LinkageError illegalStateException) {
      if (this.reverbLeaseAcquired) {
        (OpenAlEnvironmentalEffects.replayWindow).release(this.audioContext);
      }
      this.reverbLeaseAcquired = false;
      final int lowPassFilter = 0;
      this.auxiliaryEffectSlot = lowPassFilter;
      this.reverbEffect = lowPassFilter;
      this.lowPassFilter = lowPassFilter;
    }
    this.failed = true;
  }

  public void releaseSource(final int n) {
    this.detachSource(n, true);
  }

  public static void releaseAll() {
    updateEffects(false);
  }

  public static void reset() {
    updateEffects(true);
  }

  public void applyEnvironment(
      final int n, final AcousticFilterParameters acousticFilterParameters) {
    final long alcGetCurrentContext = ALC10.alcGetCurrentContext();
    if (alcGetCurrentContext == 0L) {
      return;
    }
    if (this.audioContext != alcGetCurrentContext) {
      this.audioContext = alcGetCurrentContext;
      final int lowPassFilter = 0;
      this.auxiliaryEffectSlot = lowPassFilter;
      this.reverbEffect = lowPassFilter;
      this.lowPassFilter = lowPassFilter;
      this.reverbLeaseAcquired = false;
      this.failed = false;
      this.auxiliarySendsAvailable =
          ((ALC.getCapabilities()).ALC_EXT_EFX
              && ALC10.alcGetInteger(ALC10.alcGetContextsDevice(alcGetCurrentContext), 131075) > 0);
    }
    if (this.failed || !(ALC.getCapabilities()).ALC_EXT_EFX) {
      return;
    }
    try {
      boolean b = false;
      if ((acousticFilterParameters).highFrequency() < 0.999f || this.lowPassFilter != 0) {
        b = true;
        if (this.lowPassFilter == 0) {
          this.lowPassFilter = EXTEfx.alGenFilters();
          if (this.lowPassFilter == 0 || !EXTEfx.alIsFilter(this.lowPassFilter)) {
            this.checkAlError(n);
            return;
          }
          EXTEfx.alFilteri(this.lowPassFilter, 32769, 1);
        }
        EXTEfx.alFilterf(this.lowPassFilter, 1, 1.0f);
        EXTEfx.alFilterf(this.lowPassFilter, 2, (acousticFilterParameters).highFrequency());
        AL10.alSourcei(n, 131077, this.lowPassFilter);
      }
      if ((acousticFilterParameters).wetGain() > 0.001f
          && this.auxiliaryEffectSlot == 0
          && this.auxiliarySendsAvailable
          && (OpenAlEnvironmentalEffects.replayWindow).reserve(this.audioContext)) {
        b = true;
        this.reverbLeaseAcquired = true;
        this.reverbEffect = EXTEfx.alGenEffects();
        if (this.reverbEffect == 0 || !EXTEfx.alIsEffect(this.reverbEffect)) {
          this.checkAlError(n);
          return;
        }
        EXTEfx.alEffecti(this.reverbEffect, 32769, 1);
        EXTEfx.alEffectf(this.reverbEffect, 1, 0.8f);
        EXTEfx.alEffectf(this.reverbEffect, 2, 0.9f);
        EXTEfx.alEffectf(this.reverbEffect, 4, 0.65f);
        EXTEfx.alEffectf(this.reverbEffect, 7, 0.2f);
        EXTEfx.alEffectf(this.reverbEffect, 8, 0.012f);
        EXTEfx.alEffectf(this.reverbEffect, 9, 1.1f);
        EXTEfx.alEffectf(this.reverbEffect, 10, 0.022f);
        this.auxiliaryEffectSlot = EXTEfx.alGenAuxiliaryEffectSlots();
        if (this.auxiliaryEffectSlot == 0
            || !EXTEfx.alIsAuxiliaryEffectSlot(this.auxiliaryEffectSlot)) {
          this.checkAlError(n);
          return;
        }
      }
      if (this.auxiliaryEffectSlot != 0) {
        b = true;
        EXTEfx.alEffectf(this.reverbEffect, 3, (acousticFilterParameters).wetGain());
        EXTEfx.alEffectf(this.reverbEffect, 5, (acousticFilterParameters).decaySeconds());
        EXTEfx.alAuxiliaryEffectSloti(this.auxiliaryEffectSlot, 1, this.reverbEffect);
        AL11.alSource3i(n, 131078, this.auxiliaryEffectSlot, 0, 0);
        this.reverbDecaySeconds = (acousticFilterParameters).decaySeconds();
      }
      if (b && AL10.alGetError() != 0) {
        this.checkAlError(n);
      }
    } catch (final IllegalStateException | LinkageError illegalStateException) {
      this.checkAlError(n);
    }
  }

  private static void updateEffects(final boolean b) {
    synchronized (OpenAlEnvironmentalEffects.openAlEffectLeases) {
      if (OpenAlEnvironmentalEffects.openAlEffectLeases.isEmpty()) {
        return;
      }
      final long context = ALC10.alcGetCurrentContext();
      final long now = System.nanoTime();
      final boolean[] array = {false};
      OpenAlEnvironmentalEffects.openAlEffectLeases.removeIf(openAlEffectLease -> {
        if (!b && openAlEffectLease.context() == context && now < openAlEffectLease.until()) {
          return false;
        } else {
          if (context != 0L && openAlEffectLease.context() == context) {
            deleteEffect(context, openAlEffectLease.slot(), openAlEffectLease.effect());
            array[0] = true;
          } else {
            (OpenAlEnvironmentalEffects.replayWindow).release((openAlEffectLease).context());
          }
          return true;
        }
      });
      if (array[0]) {
        AL10.alGetError();
      }
    }
  }

  private void detachSource(final int n, final boolean b) {
    if (this.audioContext != 0L && this.audioContext == ALC10.alcGetCurrentContext()) {
      final boolean b2 =
          this.lowPassFilter != 0 || this.auxiliaryEffectSlot != 0 || this.reverbEffect != 0;
      if (this.lowPassFilter != 0) {
        AL10.alSourcei(n, 131077, 0);
        EXTEfx.alDeleteFilters(this.lowPassFilter);
      }
      if (this.auxiliaryEffectSlot != 0) {
        AL11.alSource3i(n, 131078, 0, 0, 0);
        if (b) {
          synchronized (OpenAlEnvironmentalEffects.openAlEffectLeases) {
            OpenAlEnvironmentalEffects.openAlEffectLeases.add(
                new OpenAlEffectLease(
                    this.audioContext,
                    this.auxiliaryEffectSlot,
                    this.reverbEffect,
                    System.nanoTime() + (long) (this.reverbDecaySeconds * 2.5E9)));
          }
          this.reverbLeaseAcquired = false;
          final int n2 = 0;
          this.reverbEffect = n2;
          this.auxiliaryEffectSlot = n2;
        } else {
          deleteEffect(this.audioContext, this.auxiliaryEffectSlot, this.reverbEffect);
          this.reverbLeaseAcquired = false;
        }
      } else if (this.reverbEffect != 0) {
        EXTEfx.alDeleteEffects(this.reverbEffect);
      }
      if (b2) {
        AL10.alGetError();
      }
    }
    if (this.reverbLeaseAcquired) {
      (OpenAlEnvironmentalEffects.replayWindow).release(this.audioContext);
    }
    this.reverbLeaseAcquired = false;
    final int lowPassFilter = 0;
    this.auxiliaryEffectSlot = lowPassFilter;
    this.reverbEffect = lowPassFilter;
    this.lowPassFilter = lowPassFilter;
  }

  public OpenAlEnvironmentalEffects() {
    this.reverbDecaySeconds = 0.2f;
  }
}

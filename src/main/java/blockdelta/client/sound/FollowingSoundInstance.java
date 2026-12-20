//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FollowingSoundInstance extends AbstractTickableSoundInstance {
  private AcousticFilterParameters targetAcoustics;
  private int nextFilterUpdateTick;
  private final Object levelIdentity;
  private final UUID playerId;
  private final boolean spatialAudioEnabled;
  private AcousticFilterParameters currentAcoustics;
  private final float baseVolume;
  public int ageTicks;
  private static final int MAX_SOUND_AGE_TICKS = 2400;

  public void tick() {
    ++this.ageTicks;
    if (this.hasTrackedPlayer() && this.ageTicks <= MAX_SOUND_AGE_TICKS) {
      if (this.spatialAudioEnabled) {
        if (this.ageTicks >= this.nextFilterUpdateTick) {
          final AcousticFilterParameters filterForSound =
              SpatialAudioRuntime.filterForSound(this, new Vec3(this.x, this.y, this.z));
          if (filterForSound != null) {
            this.targetAcoustics = filterForSound;
            this.nextFilterUpdateTick = this.ageTicks + 4;
          } else {
            this.nextFilterUpdateTick = this.ageTicks + 1;
          }
        }
        this.currentAcoustics = (this.currentAcoustics).interpolate(this.targetAcoustics, 0.35f);
        this.volume = this.baseVolume * (this.currentAcoustics).gain();
      }
      return;
    }
    this.updatePosition();
  }

  public void updatePosition() {
    (SpatialAudioRuntime.attackRequestGate).forgetSource(this);
    this.stop();
  }

  public boolean independentEnvironment() {
    return this.spatialAudioEnabled;
  }

  public FollowingSoundInstance(
      final SoundEvent soundEvent,
      final UUID uuid,
      final boolean looping,
      final float baseVolume,
      final Object levelIdentity,
      final boolean b) {
    super(soundEvent, SoundSource.PLAYERS, RandomSource.create());
    this.currentAcoustics = AcousticFilterParameters.acousticFilterParameters;
    this.targetAcoustics = AcousticFilterParameters.acousticFilterParameters;
    this.playerId = uuid;
    this.levelIdentity = levelIdentity;
    this.looping = looping;
    this.baseVolume = baseVolume;
    this.spatialAudioEnabled = (b && !(SpatialAudioRuntime.disabledSupplier).getAsBoolean());
    this.attenuation = (b ? SoundInstance.Attenuation.LINEAR : SoundInstance.Attenuation.NONE);
    this.hasTrackedPlayer();
    if (this.spatialAudioEnabled) {
      final AcousticFilterParameters filterForSound =
          SpatialAudioRuntime.filterForSound(this, new Vec3(this.x, this.y, this.z));
      if (filterForSound != null) {
        final AcousticFilterParameters acousticFilterParameters = filterForSound;
        this.targetAcoustics = acousticFilterParameters;
        this.currentAcoustics = acousticFilterParameters;
      }
    }
    this.volume = baseVolume * (this.currentAcoustics).gain();
  }

  public boolean canPlaySound() {
    return !this.isStopped();
  }

  public boolean canStartSilent() {
    return true;
  }

  public AcousticFilterParameters environment() {
    return this.currentAcoustics;
  }

  private boolean hasTrackedPlayer() {
    final Minecraft instance = Minecraft.getInstance();
    if ((instance).level != this.levelIdentity) {
      return false;
    }
    final Player playerByUUID = ((instance).level).getPlayerByUUID(this.playerId);
    if (playerByUUID != null
        && (playerByUUID).isAlive()
        && !(playerByUUID).isRemoved()
        && !(playerByUUID).isSpectator()) {
      final Vec3 add = ((playerByUUID).getEyePosition()).add(0.0, -0.25, 0.0);
      this.x = (add).x;
      this.y = (add).y;
      this.z = (add).z;
      return true;
    }
    return false;
  }
}

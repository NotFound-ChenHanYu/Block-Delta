//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.client.animation.ClipTiming;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class RemoteWeaponAudio {
  private final SpatialAudioBackend spatialAudioBackend;
  private final Map<UUID, RemoteAudioState> remoteAudioStateByUUID;
  private UUID uUID;
  private Object currentLevel;
  private String currentDimension;
  private static final double SOUND_EVENT_GRACE_SECONDS = 0.15;

  private void updateActiveSounds(final RemoteAudioState remoteAudioState) {
    final Iterator<ArrayList<TimedWeaponSound>> iterator =
        List.of((remoteAudioState).activeClipSounds, (remoteAudioState).fadingSounds).iterator();
    while (iterator.hasNext()) {
      final ArrayList list;
      ((list = iterator.next()))
          .removeIf(timedWeaponSound -> {
            if (!((TimedWeaponSound) timedWeaponSound).weapon()) {
              return false;
            } else {
              (this.spatialAudioBackend).stop(((TimedWeaponSound) timedWeaponSound).instance());
              return true;
            }
          });
    }
  }

  private void expirePlayerSounds(final RemoteAudioState remoteAudioState, final double n) {
    final Iterator<TimedWeaponSound> iterator = (remoteAudioState).activeClipSounds.iterator();
    while (iterator.hasNext()) {
      final TimedWeaponSound e = iterator.next();
      if (!(e).stopOnExit() && n < (e).until()) {
        (remoteAudioState).fadingSounds.add(e);
      } else {
        (this.spatialAudioBackend).stop((e).instance());
      }
    }
    (remoteAudioState).activeClipSounds.clear();
    while ((remoteAudioState).fadingSounds.size() > 32) {
      (this.spatialAudioBackend).stop(((remoteAudioState).fadingSounds.remove(0)).instance());
    }
  }

  private void stopPlayerSounds(final RemoteAudioState remoteAudioState) {
    (remoteAudioState)
        .activeClipSounds.forEach(
            timedWeaponSound -> (this.spatialAudioBackend).stop((timedWeaponSound).instance()));
    (remoteAudioState)
        .fadingSounds.forEach(
            timedWeaponSound2 -> (this.spatialAudioBackend).stop((timedWeaponSound2).instance()));
    if ((remoteAudioState).loopingSound != null) {
      (this.spatialAudioBackend).stop((remoteAudioState).loopingSound);
    }
    (remoteAudioState).activeClipSounds.clear();
    (remoteAudioState).fadingSounds.clear();
    (remoteAudioState).loopingSound = null;
  }

  private void updateWeaponSounds(
      final UUID uuid,
      final RemoteAudioState remoteAudioState,
      final WeaponDefinition weaponDefinition,
      final double n) {
    if ((remoteAudioState).weapon != null && (remoteAudioState).weapon != weaponDefinition) {
      if (!(remoteAudioState).equipSoundPlayed && n - (remoteAudioState).lastUpdateTime < 0.15) {
        return;
      }
      this.updateActiveSounds(remoteAudioState);
      (remoteAudioState).weapon = null;
      (remoteAudioState).previousClipName = "idle";
    } else {
      if ((remoteAudioState).weapon != null) {
        (remoteAudioState).equipSoundPlayed = true;
      }
      if ((remoteAudioState).weapon == null
          || (!((remoteAudioState).previousClipName).startsWith("equip")
              && !((remoteAudioState).previousClipName).startsWith("attack"))) {
        if (!(remoteAudioState).activeClipSounds.isEmpty()
            && !((remoteAudioState).previousClipName).equals("punch")) {
          this.expirePlayerSounds(remoteAudioState, n);
        }
        return;
      }
      final ClipTiming clipTiming =
          (((remoteAudioState).weapon).animationForForm((remoteAudioState).clipName))
              .clips()
              .get((remoteAudioState).previousClipName);
      final double max = Math.max(0.0, n - (remoteAudioState).clipStartTime);
      if (clipTiming != null && max < (clipTiming).duration()) {
        for (int i = 0; i < (clipTiming).sounds().size(); ++i) {
          final SoundEventWindow soundEventWindow = (clipTiming).sounds().get(i);
          if (max >= (soundEventWindow).start()) {
            if ((remoteAudioState).playedSoundEventIndices.add(Integer.valueOf(i))) {
              if ((soundEventWindow).start() + 0.15 >= (remoteAudioState).serverElapsed
                  && max - (soundEventWindow).start() <= 0.15) {
                if ((soundEventWindow).end() <= (soundEventWindow).start()
                    || max < (soundEventWindow).end()) {
                  final Object play =
                      (this.spatialAudioBackend)
                          .play(
                              uuid,
                              ((remoteAudioState).weapon)
                                  .remoteSoundEvent((soundEventWindow).event()),
                              false,
                              ((remoteAudioState).previousClipName).startsWith("equip")
                                  ? 0.8f
                                  : 1.0f);
                  if (play != null) {
                    (remoteAudioState)
                        .activeClipSounds.add(
                            new TimedWeaponSound(
                                play,
                                n
                                    + Math.max(
                                        0.0,
                                        ((soundEventWindow).end() > (soundEventWindow).start())
                                            ? ((soundEventWindow).end() - max)
                                            : (((soundEventWindow).duration() > 0.0)
                                                ? (soundEventWindow).duration()
                                                : 30.0)),
                                (soundEventWindow).stopOnSequenceExit(),
                                true));
                  }
                }
              }
            }
          }
        }
        return;
      }
      this.expirePlayerSounds(remoteAudioState, n);
      (remoteAudioState).previousClipName = "idle";
    }
  }

  public void resetWorld(final Object currentLevel, final String anObject, final UUID uuid) {
    if (this.currentLevel != currentLevel || !(this.currentDimension).equals(anObject)) {
      this.remoteAudioStateByUUID.values().forEach(this::stopPlayerSounds);
      this.remoteAudioStateByUUID.clear();
    }
    this.currentLevel = currentLevel;
    this.currentDimension = anObject;
    this.uUID = uuid;
  }

  public void applyAnimationState(
      final PlayerAnimationState playerAnimationState, final double lastUpdateTime) {
    requireFiniteTime(lastUpdateTime);
    if (this.currentLevel == null
        || !(this.currentDimension).equals((playerAnimationState).dimension())) {
      return;
    }
    if (((playerAnimationState).player()).equals(this.uUID)
        && !((playerAnimationState).clip()).equals("punch")) {
      return;
    }
    final RemoteAudioState remoteAudioState =
        this.remoteAudioStateByUUID.computeIfAbsent(
            (playerAnimationState).player(), p0 -> new RemoteAudioState());
    if ((playerAnimationState).revision() <= (remoteAudioState).lastRevision) {
      return;
    }
    final WeaponDefinition weapon = WeaponRegistry.findWeapon((playerAnimationState).weapon());
    final String s =
        (weapon == null) ? "default" : (weapon).displayForm((playerAnimationState).form());
    if ((remoteAudioState).lastRevision >= 0L
        && (remoteAudioState).weapon == weapon
        && ((remoteAudioState).previousClipName).equals((playerAnimationState).clip())
        && ((remoteAudioState).clipName).equals(s)
        && Math.abs(
                lastUpdateTime
                    - (playerAnimationState).elapsed()
                    - (remoteAudioState).clipStartTime)
            < 0.05) {
      (remoteAudioState).lastRevision = (playerAnimationState).revision();
      return;
    }
    if (((playerAnimationState).clip()).equals("idle")
        && (remoteAudioState).weapon != null
        && ((playerAnimationState).weapon()).equals(((remoteAudioState).weapon).identifier())
        && (((remoteAudioState).previousClipName).startsWith("equip")
            || ((remoteAudioState).previousClipName).startsWith("attack"))) {
      final ClipTiming clipTiming =
          (((remoteAudioState).weapon).animationForForm((remoteAudioState).clipName))
              .clips()
              .get((remoteAudioState).previousClipName);
      if (clipTiming != null
          && lastUpdateTime - (remoteAudioState).clipStartTime < (clipTiming).duration()) {
        (remoteAudioState).lastRevision = (playerAnimationState).revision();
        return;
      }
    }
    if ((remoteAudioState).weapon != weapon
        || ((playerAnimationState).clip()).startsWith("equip")) {
      this.updateActiveSounds(remoteAudioState);
    }
    this.expirePlayerSounds(remoteAudioState, lastUpdateTime);
    final RemoteAudioState remoteAudioState2 = remoteAudioState;
    (remoteAudioState2).equipSoundPlayed &= ((remoteAudioState).weapon == weapon);
    (remoteAudioState).lastRevision = (playerAnimationState).revision();
    (remoteAudioState).weapon = weapon;
    (remoteAudioState).previousClipName = (playerAnimationState).clip();
    (remoteAudioState).clipStartTime = lastUpdateTime - (playerAnimationState).elapsed();
    (remoteAudioState).serverElapsed = (playerAnimationState).elapsed();
    (remoteAudioState).lastUpdateTime = lastUpdateTime;
    (remoteAudioState).clipName = s;
    (remoteAudioState).playedSoundEventIndices.clear();
    if (((remoteAudioState).previousClipName).equals("punch")
        && (playerAnimationState).elapsed() <= 0.15) {
      final Object play =
          (this.spatialAudioBackend)
              .play(
                  (playerAnimationState).player(),
                  ((playerAnimationState).player()).equals(this.uUID)
                      ? "blockdelta:player.punch"
                      : "blockdelta:player.punch.remote",
                  false,
                  0.7f);
      if (play != null) {
        (remoteAudioState)
            .activeClipSounds.add(new TimedWeaponSound(play, lastUpdateTime + 1.0, false, false));
      }
    }
  }

  private void updateMedicalSounds(
      final UUID uuid,
      final RemoteAudioState remoteAudioState,
      final MedicalItemType medicalItem,
      final boolean b,
      final double medicalStartTime,
      final int n,
      final double n2) {
    final boolean medicalActive = b & medicalItem != null;
    final boolean b2 =
        medicalActive
            && ((remoteAudioState).medicalItem != medicalItem
                || !(remoteAudioState).medicalActive
                || medicalStartTime + 0.1 < (remoteAudioState).medicalStartTime);
    if ((remoteAudioState).medicalActive
        && (!medicalActive || (remoteAudioState).medicalItem != medicalItem || b2)) {
      if ((remoteAudioState).loopingSound != null) {
        (this.spatialAudioBackend).stop((remoteAudioState).loopingSound);
      }
      final Object play =
          (this.spatialAudioBackend)
              .play(uuid, (((remoteAudioState).medicalItem).identifier() + ".end"), false, 0.65f);
      if (play != null) {
        (remoteAudioState).fadingSounds.add(new TimedWeaponSound(play, n2 + 10.0, false, false));
      }
      (remoteAudioState).loopingSound = null;
      (remoteAudioState).medicalClipName = "";
    }
    if (medicalActive) {
      final String medicalClipName = (medicalStartTime < n / 20.0) ? "start" : "loop";
      if (b2 || !(medicalClipName).equals((remoteAudioState).medicalClipName)) {
        if ((remoteAudioState).loopingSound != null) {
          (this.spatialAudioBackend).stop((remoteAudioState).loopingSound);
        }
        (remoteAudioState).loopingSound =
            (((medicalClipName).equals("start") && medicalStartTime > 0.15)
                ? null
                : (this.spatialAudioBackend)
                    .play(
                        uuid,
                        ((medicalItem).identifier() + "." + medicalClipName),
                        (medicalClipName).equals((Object) "loop"),
                        0.65f));
        (remoteAudioState).medicalClipName = medicalClipName;
      }
    }
    (remoteAudioState).medicalItem = medicalItem;
    (remoteAudioState).medicalActive = medicalActive;
    (remoteAudioState).medicalStartTime = medicalStartTime;
    while ((remoteAudioState).fadingSounds.size() > 32) {
      (this.spatialAudioBackend).stop(((remoteAudioState).fadingSounds.remove(0)).instance());
    }
  }

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("Invalid sound clock");
    }
  }

  public void applyMedicalState(
      final UUID uuid,
      final WeaponDefinition weaponDefinition,
      final MedicalItemType medicalItemType,
      final boolean b,
      final double d,
      final int n,
      final boolean b2,
      final double n2) {
    requireFiniteTime(n2);
    if (!Double.isFinite(d) || d < 0.0 || n < 0 || n > 1200) {
      throw new IllegalArgumentException("Invalid medical sound timing");
    }
    RemoteAudioState remoteAudioState = this.remoteAudioStateByUUID.get(uuid);
    final boolean equals = (uuid).equals(this.uUID);
    if (!b2) {
      if (remoteAudioState != null) {
        this.stopPlayerSounds(remoteAudioState);
      }
      this.remoteAudioStateByUUID.remove(uuid);
      return;
    }
    if (remoteAudioState == null) {
      if (equals || medicalItemType == null || !b) {
        return;
      }
      remoteAudioState = new RemoteAudioState();
      this.remoteAudioStateByUUID.put(uuid, remoteAudioState);
    }
    this.expireWeaponSounds((remoteAudioState).activeClipSounds, n2);
    this.expireWeaponSounds((remoteAudioState).fadingSounds, n2);
    if (!equals) {
      this.updateWeaponSounds(uuid, remoteAudioState, weaponDefinition, n2);
      this.updateMedicalSounds(uuid, remoteAudioState, medicalItemType, b, d, n, n2);
    }
  }

  public void retainPlayers(final Set<UUID> set) {
    this.remoteAudioStateByUUID
        .entrySet()
        .removeIf(entry -> {
          if (set.contains(entry.getKey())) {
            return false;
          } else {
            this.stopPlayerSounds(entry.getValue());
            return true;
          }
        });
  }

  private void expireWeaponSounds(final ArrayList<TimedWeaponSound> list, final double n) {
    list.removeIf(timedWeaponSound -> {
      if (n < timedWeaponSound.until()) {
        return false;
      } else {
        (this.spatialAudioBackend).stop((timedWeaponSound).instance());
        return true;
      }
    });
  }

  public RemoteWeaponAudio(final SpatialAudioBackend obj) {
    this.remoteAudioStateByUUID = new HashMap<UUID, RemoteAudioState>();
    this.currentDimension = "";
    this.spatialAudioBackend = Objects.requireNonNull(obj);
  }
}

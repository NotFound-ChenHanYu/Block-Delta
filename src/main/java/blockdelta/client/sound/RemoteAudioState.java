//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public final class RemoteAudioState {
  public long lastRevision;
  public MedicalItemType medicalItem;
  public boolean equipSoundPlayed;
  public Object loopingSound;
  public double serverElapsed;
  public String clipName;
  public double clipStartTime;
  public final ArrayList<TimedWeaponSound> activeClipSounds;
  public final Set<Integer> playedSoundEventIndices;
  public double medicalStartTime;
  public WeaponDefinition weapon;
  public String previousClipName;
  public final ArrayList<TimedWeaponSound> fadingSounds;
  public double lastUpdateTime;
  public String medicalClipName;
  public boolean medicalActive;
  private static final long NO_REVISION = -1L;

  public RemoteAudioState() {
    this.lastRevision = RemoteAudioState.NO_REVISION;
    this.clipName = "default";
    this.previousClipName = "idle";
    this.playedSoundEventIndices = new HashSet<Integer>();
    this.activeClipSounds = new ArrayList<TimedWeaponSound>();
    this.fadingSounds = new ArrayList<TimedWeaponSound>();
    this.medicalClipName = "";
  }
}

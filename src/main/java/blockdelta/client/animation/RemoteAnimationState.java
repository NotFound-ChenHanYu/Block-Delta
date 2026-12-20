//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.weapon.WeaponDefinition;

public final class RemoteAnimationState {
  public String pendingClip;
  public double medicalEquipStartTime;
  public MedicalItemType sampledMedicalItem;
  public String pendingForm;
  public final PlayerPoseController playerPoseController;
  public boolean animationEnabled;
  public double medicalElapsedOffset;
  public boolean pendingOffhand;
  public int medicalDurationTicks;
  public double lastMedicalElapsed;
  public String lastMedicalClip;
  public MedicalItemType exitMedicalItem;
  public double medicalExitStartTime;
  public double medicalClipStartTime;
  public MedicalItemType usingMedicalItem;
  public String displayForm;
  public boolean lastMedicalProne;
  public long lastRevision;
  public PlayerAnimationState playerAnimationState;
  public int selectedSlot;
  public double lastServerTime;
  public String pendingWeaponId;
  public boolean pendingAnimation;
  public MedicalItemType selectedMedicalItem;
  public boolean wasUsingMedicalItem;
  public boolean offhand;
  public double pendingClipStartTime;
  public WeaponDefinition weapon;
  private static final long NO_REVISION = -1L;

  public RemoteAnimationState() {
    this.playerPoseController = new PlayerPoseController();
    this.lastRevision = RemoteAnimationState.NO_REVISION;
    this.displayForm = "default";
    this.pendingWeaponId = "";
    this.pendingForm = "default";
    this.selectedSlot = -1;
    this.lastMedicalClip = "";
    this.medicalDurationTicks = -1;
    this.lastServerTime = Double.NaN;
    this.medicalExitStartTime = Double.NEGATIVE_INFINITY;
  }
}

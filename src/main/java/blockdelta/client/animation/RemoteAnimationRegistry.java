//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.RenderMesh;
import blockdelta.client.render.MaterialAnimationState;
import blockdelta.client.render.PlayerWeaponRenderState;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntSupplier;

public final class RemoteAnimationRegistry {
  private final Map<UUID, RemoteAnimationState> remoteAnimationByUUID;
  private final IntSupplier localPlayerIdSupplier;
  private Object currentLevel;
  private String currentDimension;

  public RemoteAnimationRegistry() {
    this(() -> -1);
  }

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效玩家动作时钟");
    }
  }

  public void updatePlayerMedicalPose(
      final UUID uuid,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weaponDefinition,
      final String s,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double n,
      final MedicalItemType medicalItemType,
      final boolean b4,
      final double n2) {
    dispatchPlayerStateWithPreparation(
        this,
        uuid,
        locomotionInput,
        weaponDefinition,
        s,
        b,
        b2,
        b3,
        n,
        medicalItemType,
        b4,
        n2,
        (medicalItemType == null) ? 0 : (medicalItemType).preparationTicks());
  }

  public void updatePlayerPose(
      final UUID uuid,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weaponDefinition,
      final String s,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double n) {
    dispatchPlayerMedicalPose(
        this, uuid, locomotionInput, weaponDefinition, s, b, b2, b3, n, null, false, 0.0);
  }

  public void removePlayer(final Object currentLevel, final String anObject) {
    if (this.currentLevel != currentLevel || !(this.currentDimension).equals(anObject)) {
      (this.remoteAnimationByUUID).clear();
    }
    this.currentLevel = currentLevel;
    this.currentDimension = anObject;
  }

  public void setPlayerAnimation(
      final UUID key,
      final String pendingWeaponId,
      final String pendingForm,
      final boolean pendingOffhand,
      final String pendingClip,
      final double pendingClipStartTime) {
    requireFiniteTime(pendingClipStartTime);
    if (this.currentLevel == null) {
      return;
    }
    final RemoteAnimationState remoteAnimationState =
        (this.remoteAnimationByUUID).computeIfAbsent(key, p0 -> new RemoteAnimationState());
    (remoteAnimationState).pendingWeaponId = pendingWeaponId;
    (remoteAnimationState).pendingForm = pendingForm;
    (remoteAnimationState).pendingOffhand = pendingOffhand;
    (remoteAnimationState).pendingClip = pendingClip;
    (remoteAnimationState).pendingClipStartTime = pendingClipStartTime;
    (remoteAnimationState).pendingAnimation = true;
  }

  public PlayerWeaponRenderState samplePlayer(
      final UUID uuid, final double n, final boolean b, final boolean overrideArms) {
    requireFiniteTime(n);
    final RemoteAnimationState remoteAnimationState = (this.remoteAnimationByUUID).get(uuid);
    if (remoteAnimationState != null && (remoteAnimationState).animationEnabled) {
      PlayerPose pose = ((remoteAnimationState).playerPoseController).samplePlayerPose(n);
      if (b) {
        pose = (pose).mirrored();
      }
      final WeaponDefinition weapon = (remoteAnimationState).weapon;
      Object meshes = List.of();
      MaterialAnimationState sampleAnimation =
          new MaterialAnimationState((float) n, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.01f);
      final String form = (weapon == null) ? "default" : (weapon).displayForm((pose).formId());
      final MedicalItemType forIdentifier =
          MedicalItemType.forIdentifier(("blockdelta:" + (pose).weaponId()));
      if (forIdentifier != null) {
        meshes =
            (MedicalAnimationAssets.forMedicalItem(forIdentifier))
                .meshesAt((pose).clipName(), (pose).elapsedSeconds());
      } else if (weapon != null) {
        final WeaponAssets assetsForForm = (weapon).assetsForForm(form);
        meshes =
            PropPoseSampler.propMeshes(
                weapon,
                assetsForForm,
                (assetsForForm)
                    .sampleHandBones(
                        (pose).clipName(),
                        (pose).elapsedSeconds(),
                        !((pose).clipName()).startsWith("attack")
                            && !((pose).clipName()).startsWith("equip")
                            && !((pose).clipName()).startsWith("inspect")),
                pose);
        sampleAnimation =
            ((weapon).materials())
                .sampleAnimation(
                    (weapon).clipAlias(form, (pose).clipName()), (pose).elapsedSeconds(), n);
      }
      return new PlayerWeaponRenderState(
          pose,
          weapon,
          form,
          (pose).clipName(),
          (pose).elapsedSeconds(),
          (List<RenderMesh>) meshes,
          sampleAnimation,
          overrideArms,
          (remoteAnimationState).offhand);
    }
    return null;
  }

  public void updatePlayerState(
      final UUID key,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weapon,
      final String s,
      final boolean offhand,
      final boolean b,
      final boolean b2,
      final double n,
      final MedicalItemType medicalItemType,
      final boolean b3,
      final double n2,
      final int medicalDurationTicks) {
    requireFiniteTime(n);
    if (!Double.isFinite(n2) || n2 < 0.0) {
      throw new IllegalArgumentException("无效医疗动作时间");
    }
    if (medicalDurationTicks < 0 || medicalDurationTicks > 1200) {
      throw new IllegalArgumentException("无效医疗准备时长");
    }
    final boolean wasUsingMedicalItem = b3 & medicalItemType != null;
    final RemoteAnimationState remoteAnimationState =
        (this.remoteAnimationByUUID).computeIfAbsent(key, p0 -> new RemoteAnimationState());
    final int selectedSlot = b ? (this.localPlayerIdSupplier).getAsInt() : -1;
    final boolean b4 =
        medicalItemType != null
            && (remoteAnimationState).selectedMedicalItem == medicalItemType
            && (remoteAnimationState).selectedSlot != selectedSlot;
    (remoteAnimationState).selectedSlot = selectedSlot;
    final boolean b5 =
        !Double.isFinite((remoteAnimationState).lastServerTime)
            || n < (remoteAnimationState).lastServerTime
            || n - (remoteAnimationState).lastServerTime > 2.0;
    (remoteAnimationState).lastServerTime = n;
    final String s2 = (weapon == null) ? "" : (weapon).identifier();
    final boolean b6 =
        (remoteAnimationState).playerAnimationState != null
            && (((remoteAnimationState).playerAnimationState).weapon()).equals(s2)
            && ((remoteAnimationState).playerAnimationState).offhand() == offhand;
    final boolean b7 =
        b
            && (remoteAnimationState).pendingAnimation
            && ((remoteAnimationState).pendingWeaponId).equals(s2)
            && (remoteAnimationState).pendingOffhand == offhand;
    (remoteAnimationState).animationEnabled =
        (b ? b2 : (b6 && ((remoteAnimationState).playerAnimationState).enabled()));
    if ((remoteAnimationState).weapon != weapon || (remoteAnimationState).offhand != offhand) {
      ((remoteAnimationState).playerPoseController).reset();
      (remoteAnimationState).lastMedicalClip = "";
    }
    (remoteAnimationState).weapon = weapon;
    (remoteAnimationState).offhand = offhand;
    String displayForm = (weapon == null) ? "default" : (weapon).displayForm(s);
    if (b7 && weapon != null) {
      displayForm = (weapon).displayForm((remoteAnimationState).pendingForm);
    } else if (b6 && !(((remoteAnimationState).playerAnimationState).clip()).equals("idle")) {
      displayForm =
          ((weapon == null)
              ? "default"
              : (weapon).displayForm(((remoteAnimationState).playerAnimationState).form()));
    }
    (remoteAnimationState).displayForm = displayForm;
    if (!(remoteAnimationState).animationEnabled) {
      ((remoteAnimationState).playerPoseController).reset();
      (remoteAnimationState).wasUsingMedicalItem = false;
      (remoteAnimationState).medicalExitStartTime = Double.NEGATIVE_INFINITY;
      (remoteAnimationState).lastMedicalClip = "";
      (remoteAnimationState).selectedMedicalItem = null;
      (remoteAnimationState).usingMedicalItem = null;
      (remoteAnimationState).exitMedicalItem = null;
      (remoteAnimationState).sampledMedicalItem = null;
      return;
    }
    final MedicalItemType medicalItemType2 =
        ((remoteAnimationState).selectedMedicalItem != null)
            ? (remoteAnimationState).selectedMedicalItem
            : (remoteAnimationState).exitMedicalItem;
    if ((remoteAnimationState).wasUsingMedicalItem
        && (!wasUsingMedicalItem || (remoteAnimationState).usingMedicalItem != medicalItemType)) {
      (remoteAnimationState).exitMedicalItem = (remoteAnimationState).usingMedicalItem;
      (remoteAnimationState).medicalExitStartTime = n;
    }
    if (wasUsingMedicalItem
        && (!(remoteAnimationState).wasUsingMedicalItem
            || (remoteAnimationState).usingMedicalItem != medicalItemType)) {
      (remoteAnimationState).medicalElapsedOffset =
          ((medicalItemType2 != null && medicalItemType2 != medicalItemType) ? n2 : 0.0);
      (remoteAnimationState).usingMedicalItem = medicalItemType;
      (remoteAnimationState).exitMedicalItem = null;
      (remoteAnimationState).medicalExitStartTime = Double.NEGATIVE_INFINITY;
      (remoteAnimationState).lastMedicalClip = "";
    } else if (wasUsingMedicalItem && n2 < (remoteAnimationState).lastMedicalElapsed) {
      (remoteAnimationState).medicalElapsedOffset = 0.0;
    }
    final boolean b8 =
        (remoteAnimationState).exitMedicalItem != null
            && n >= (remoteAnimationState).medicalExitStartTime
            && n - (remoteAnimationState).medicalExitStartTime < 1.0;
    if (!b8) {
      (remoteAnimationState).exitMedicalItem = null;
    }
    final MedicalItemType sampledMedicalItem =
        wasUsingMedicalItem
            ? (remoteAnimationState).usingMedicalItem
            : (b8 ? (remoteAnimationState).exitMedicalItem : medicalItemType);
    if ((remoteAnimationState).sampledMedicalItem != sampledMedicalItem || b4) {
      (remoteAnimationState).lastMedicalClip = "";
      (remoteAnimationState).medicalEquipStartTime =
          (b8 ? ((remoteAnimationState).medicalExitStartTime + 1.0) : n);
    }
    final String s3 =
        (sampledMedicalItem != null)
            ? (sampledMedicalItem).itemId()
            : ((weapon == null) ? "" : (weapon).weaponId());
    ((remoteAnimationState).playerPoseController)
        .updateLocomotion(
            locomotionInput, s3, (sampledMedicalItem != null) ? "normal" : displayForm, n);
    if (sampledMedicalItem != null) {
      (remoteAnimationState).pendingClip = null;
      (remoteAnimationState).pendingAnimation = false;
      final double n3 = medicalDurationTicks / 20.0;
      final double max = Math.max(0.0, n2 - (remoteAnimationState).medicalElapsedOffset);
      final double max2 = Math.max(0.0, n - (remoteAnimationState).medicalEquipStartTime);
      final String lastMedicalClip =
          b8
              ? "medical_end"
              : (wasUsingMedicalItem
                  ? ((max < n3) ? "medical_start" : "medical_loop")
                  : ((max2 < 0.6) ? "medical_equip" : "medical_idle"));
      if (!(lastMedicalClip).isEmpty()) {
        final double n4 =
            b8
                ? (n - (remoteAnimationState).medicalExitStartTime)
                : (wasUsingMedicalItem
                    ? ((max < n3) ? max : (max - n3))
                    : ((lastMedicalClip).equals("medical_equip") ? max2 : 0.0));
        final double medicalClipStartTime =
            n - ((lastMedicalClip).equals("medical_loop") ? (n4 % 1.0) : n4);
        if (!(lastMedicalClip).equals((remoteAnimationState).lastMedicalClip)
            || (((lastMedicalClip).equals("medical_loop")
                    && medicalClipStartTime > (remoteAnimationState).medicalClipStartTime + 0.5)
                || (((lastMedicalClip).equals("medical_start")
                        && medicalClipStartTime > (remoteAnimationState).medicalClipStartTime + 0.1)
                    || ((locomotionInput).prone() != (remoteAnimationState).lastMedicalProne
                        || b5)))
            || medicalDurationTicks != (remoteAnimationState).medicalDurationTicks) {
          ((remoteAnimationState).playerPoseController)
              .setAnimation(
                  s3,
                  "normal",
                  lastMedicalClip,
                  medicalClipStartTime,
                  (lastMedicalClip).equals("medical_start") ? n3 : 0.0,
                  (lastMedicalClip).equals("medical_start")
                      ? ((sampledMedicalItem).preparationTicks() / (double) medicalDurationTicks)
                      : 1.0);
          (remoteAnimationState).medicalClipStartTime = medicalClipStartTime;
        }
      }
      (remoteAnimationState).lastMedicalClip = lastMedicalClip;
      (remoteAnimationState).lastMedicalProne = (locomotionInput).prone();
      (remoteAnimationState).medicalDurationTicks = medicalDurationTicks;
    } else {
      (remoteAnimationState).lastMedicalClip = "";
    }
    (remoteAnimationState).selectedMedicalItem = medicalItemType;
    (remoteAnimationState).sampledMedicalItem = sampledMedicalItem;
    (remoteAnimationState).wasUsingMedicalItem = wasUsingMedicalItem;
    (remoteAnimationState).lastMedicalElapsed = n2;
    if (!wasUsingMedicalItem) {
      (remoteAnimationState).usingMedicalItem = null;
    }
    if ((remoteAnimationState).pendingClip != null && ((b7 || b6) && sampledMedicalItem == null)) {
      if (((remoteAnimationState).pendingClip).equals("idle")) {
        ((remoteAnimationState).playerPoseController).update(n);
      } else if (weapon != null || ((remoteAnimationState).pendingClip).equals("punch")) {
        ((remoteAnimationState).playerPoseController)
            .playSequence(
                s3,
                displayForm,
                (weapon == null) ? "attack1" : (remoteAnimationState).pendingClip,
                (remoteAnimationState).pendingClipStartTime);
      }
      (remoteAnimationState).pendingClip = null;
      (remoteAnimationState).pendingAnimation = false;
    }
  }

  public RemoteAnimationRegistry(final IntSupplier obj) {
    this.remoteAnimationByUUID = new HashMap<UUID, RemoteAnimationState>();
    this.currentDimension = "";
    this.localPlayerIdSupplier = Objects.requireNonNull(obj);
  }

  public boolean applySynchronizedState(
      final PlayerAnimationState playerAnimationState, final double n) {
    requireFiniteTime(n);
    if (this.currentLevel == null
        || !(this.currentDimension).equals((playerAnimationState).dimension())) {
      return false;
    }
    final RemoteAnimationState remoteAnimationState =
        (this.remoteAnimationByUUID)
            .computeIfAbsent((playerAnimationState).player(), p0 -> new RemoteAnimationState());
    if ((playerAnimationState).revision() < (remoteAnimationState).lastRevision) {
      return false;
    }
    if ((playerAnimationState).revision() > (remoteAnimationState).lastRevision) {
      (remoteAnimationState).pendingClip = (playerAnimationState).clip();
      (remoteAnimationState).pendingClipStartTime = n - (playerAnimationState).elapsed();
      (remoteAnimationState).lastRevision = (playerAnimationState).revision();
    }
    (remoteAnimationState).playerAnimationState = playerAnimationState;
    return true;
  }

  public void retainPlayers(final Set<UUID> set) {
    ((this.remoteAnimationByUUID).keySet()).retainAll(set);
  }

  public void updatePlayerWeaponPose(
      final UUID uuid,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weaponDefinition,
      final String s,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double n,
      final boolean b4,
      final boolean b5,
      final double n2) {
    dispatchPlayerMedicalPose(
        this,
        uuid,
        locomotionInput,
        weaponDefinition,
        s,
        b,
        b2,
        b3,
        n,
        b4 ? MedicalItemType.OUTDOOR_MEDICAL_BOX : null,
        b5,
        n2);
  }

  private static /* synthetic */ void dispatchPlayerStateWithPreparation(
      final RemoteAnimationRegistry remoteAnimationRegistry,
      final UUID uuid,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weaponDefinition,
      final String s,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double n,
      final MedicalItemType medicalItemType,
      final boolean b4,
      final double n2,
      final int n3) {
    (remoteAnimationRegistry)
        .updatePlayerState(
            uuid, locomotionInput, weaponDefinition, s, b, b2, b3, n, medicalItemType, b4, n2, n3);
  }

  private static /* synthetic */ void dispatchPlayerMedicalPose(
      final RemoteAnimationRegistry remoteAnimationRegistry,
      final UUID uuid,
      final LocomotionInput locomotionInput,
      final WeaponDefinition weaponDefinition,
      final String s,
      final boolean b,
      final boolean b2,
      final boolean b3,
      final double n,
      final MedicalItemType medicalItemType,
      final boolean b4,
      final double n2) {
    (remoteAnimationRegistry)
        .updatePlayerMedicalPose(
            uuid, locomotionInput, weaponDefinition, s, b, b2, b3, n, medicalItemType, b4, n2);
  }
}

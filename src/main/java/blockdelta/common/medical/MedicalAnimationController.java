//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

import blockdelta.client.animation.BonePose;
import blockdelta.client.animation.FirstPersonHandPose;
import blockdelta.client.animation.FirstPersonPoseSampler;
import blockdelta.client.animation.MedicalAnimationAssets;
import blockdelta.client.model.MedicalRenderData;
import blockdelta.client.sound.AnimationEnvironment;
import blockdelta.common.config.ConfigurationStore;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class MedicalAnimationController {
  private String lastClipName;
  private double equipStartTime;
  private FirstPersonHandPose entryHandPose;
  private BonePose exitBonePose;
  private MedicalItemType lastSampledItem;
  private MedicalItemType selectedItem;
  private boolean usingMedicalItem;
  private FirstPersonHandPose exitHandPose;
  private double exitStartTime;
  private MedicalItemType activeItem;
  private int selectedSlot;
  private AnimationEnvironment environment;
  private Object itemIdentity;
  private boolean endSoundPlaying;
  private Object activeSound;
  private BonePose entryBonePose;
  private boolean equipTransitionPending;
  private double useStartTime;
  public static final double TRANSITION_DURATION = 0.6;

  public MedicalRenderData sample(final double n) {
    return new MedicalRenderData(
        this.activeItem,
        this.sampleHands(n),
        (MedicalAnimationAssets.forMedicalItem(this.activeItem))
            .meshesForPose(this.sampleBones(n)));
  }

  public MedicalItemType medicalItem() {
    return this.activeItem;
  }

  private FirstPersonHandPose applyTreatmentMotion(
      final FirstPersonHandPose firstPersonHandPose, final double n) {
    final double max = Math.max(0.0, n - this.equipStartTime - 0.6);
    final float n2 = (float) Math.max(0.0, Math.min(1.0, max / 0.3));
    final float n3 = (float) Math.sin(max * 2.2) * n2;
    final float n4 = (float) Math.sin(max * 1.3 + 0.7) * n2;
    final float n5 = (float) Math.sin(max * 8.1) * n2;
    final Vector3f translation = ((firstPersonHandPose).knife()).getTranslation(new Vector3f());
    return transformHands(
        firstPersonHandPose,
        ((((new Matrix4f()).translation(n4 * 0.0015f, n3 * 0.0025f + n5 * 1.5E-4f, n3 * 0.001f))
                    .translate((Vector3fc) translation))
                .rotateXYZ(n3 * 0.004f, n4 * 0.003f, n5 * 7.0E-4f))
            .translate(-(translation).x, -(translation).y, -(translation).z));
  }

  private void reset() {
    if (this.activeSound != null && this.environment != null) {
      (this.environment).stopSound(this.activeSound);
    }
    this.activeSound = null;
    this.endSoundPlaying = false;
  }

  private FirstPersonHandPose sampleHands(final double n) {
    final String phase = this.phaseAt(n);
    final double phaseTime = this.phaseTime(n);
    FirstPersonHandPose firstPersonHandPose =
        (MedicalAnimationAssets.forMedicalItem(this.activeItem))
            .sampleHands(
                (phase).equals("equip") ? "idle" : phase,
                phaseTime,
                (phase).equals((Object) "loop"));
    if ((phase).equals("equip")) {
      firstPersonHandPose = this.blendIdleHands(firstPersonHandPose, phaseTime / 0.6);
    }
    if ((phase).equals("idle")) {
      firstPersonHandPose = this.applyTreatmentMotion(firstPersonHandPose, n);
    }
    final float n2 = (float) Math.max(0.0, Math.min(1.0, (n - this.useStartTime) / 0.2));
    final float n3 = n2 * n2 * (3.0f - 2.0f * n2);
    if (this.usingMedicalItem && this.entryHandPose != null && n3 < 1.0f) {
      firstPersonHandPose =
          FirstPersonPoseSampler.blendHandPoses(this.entryHandPose, firstPersonHandPose, n3);
    }
    if ((phase).equals("end") && this.exitHandPose != null) {
      firstPersonHandPose =
          FirstPersonPoseSampler.blendHandPoses(
              this.exitHandPose, firstPersonHandPose, (float) Math.min(1.0, phaseTime / 0.12));
    }
    return firstPersonHandPose;
  }

  public boolean isActive(final double n) {
    return this.itemIdentity != null
        && n - this.exitStartTime >= 0.0
        && n - this.exitStartTime < 1.0;
  }

  public MedicalAnimationController(final AnimationEnvironment environment) {
    this.exitStartTime = Double.NEGATIVE_INFINITY;
    this.selectedSlot = -1;
    this.equipStartTime = Double.NEGATIVE_INFINITY;
    this.lastClipName = "";
    this.activeItem = MedicalItemType.OUTDOOR_MEDICAL_BOX;
    this.environment = environment;
  }

  private BonePose sampleBones(final double n) {
    final String phase = this.phaseAt(n);
    final MedicalAnimationAssets forMedicalItem =
        MedicalAnimationAssets.forMedicalItem(this.activeItem);
    BonePose bonePose =
        (forMedicalItem)
            .sampleBonePose(
                (phase).equals("equip") ? "idle" : phase,
                this.phaseTime(n),
                (phase).equals((Object) "loop"));
    final float n2 = (float) Math.max(0.0, Math.min(1.0, (n - this.useStartTime) / 0.2));
    final float n3 = n2 * n2 * (3.0f - 2.0f * n2);
    if (this.usingMedicalItem && this.entryBonePose != null && n3 < 1.0f) {
      bonePose = (forMedicalItem).blendPoses(this.entryBonePose, bonePose, n3);
    }
    if ((phase).equals("end") && this.exitBonePose != null) {
      bonePose =
          (forMedicalItem)
              .blendPoses(
                  this.exitBonePose, bonePose, (float) Math.min(1.0, this.phaseTime(n) / 0.12));
    }
    return bonePose;
  }

  public void updateEquippedItem(
      final Object o, final boolean b, final boolean b2, final double n, final double n2) {
    this.updateMedicalAction(o, b ? MedicalItemType.OUTDOOR_MEDICAL_BOX : null, b2, n, n2);
  }

  public String phaseAt(final double n) {
    return this.isActive(n)
        ? "end"
        : (this.usingMedicalItem
            ? ((n - this.useStartTime + 1.0E-9 < this.sequenceDuration()) ? "start" : "loop")
            : ((this.equipTransitionPending
                    && n - this.equipStartTime >= 0.0
                    && n - this.equipStartTime < 0.6)
                ? "equip"
                : "idle"));
  }

  private double sequenceDuration() {
    return (ConfigurationStore.effectiveConfiguration(
                this.environment != null && (this.environment).isPrivateSingleplayer()))
            .medicalPreparationTicks(this.activeItem)
        / 20.0;
  }

  public void updateMedicalAction(
      final Object itemIdentity,
      final MedicalItemType medicalItemType,
      final boolean b,
      final double d,
      final double a) {
    if (Double.isFinite(a) && Double.isFinite(d) && d >= 0.0) {
      final int selectedSlot =
          (this.environment == null) ? -1 : ((this.environment).input()).selectedSlot();
      if (this.itemIdentity != itemIdentity) {
        this.reset();
        this.itemIdentity = itemIdentity;
        this.usingMedicalItem = false;
        this.equipTransitionPending = false;
        this.selectedItem = null;
        this.selectedSlot = -1;
        this.equipStartTime = Double.NEGATIVE_INFINITY;
        this.exitStartTime = Double.NEGATIVE_INFINITY;
        this.lastClipName = "";
        this.lastSampledItem = null;
        this.exitHandPose = null;
        this.exitBonePose = null;
        this.entryHandPose = null;
        this.entryBonePose = null;
      }
      final boolean usingMedicalItem = b && medicalItemType != null && itemIdentity != null;
      final boolean b2 =
          this.selectedItem != medicalItemType
              || (medicalItemType != null && this.selectedSlot != selectedSlot);
      this.selectedItem = medicalItemType;
      this.selectedSlot = selectedSlot;
      if (this.usingMedicalItem && !usingMedicalItem && itemIdentity != null) {
        this.exitHandPose = this.sampleHands(a);
        this.exitBonePose = this.sampleBones(a);
        this.exitStartTime = a;
      }
      final boolean b3 =
          usingMedicalItem
              && (!this.usingMedicalItem
                  || b2
                  || this.activeItem != medicalItemType
                  || d + 0.1 < a - this.useStartTime);
      if (b3) {
        this.entryHandPose =
            ((this.isTreatmentActive(a) && this.activeItem == medicalItemType)
                ? this.sampleHands(a)
                : null);
        this.entryBonePose = ((this.entryHandPose == null) ? null : this.sampleBones(a));
        this.exitStartTime = Double.NEGATIVE_INFINITY;
        this.exitHandPose = null;
        this.exitBonePose = null;
      }
      if (b2) {
        this.equipStartTime =
            ((medicalItemType == null)
                ? Double.NEGATIVE_INFINITY
                : Math.max(a, this.exitStartTime + 1.0));
      }
      if (usingMedicalItem || (!this.isActive(a) && medicalItemType != null)) {
        this.activeItem = medicalItemType;
      }
      this.equipTransitionPending = (medicalItemType != null);
      if (this.usingMedicalItem = usingMedicalItem) {
        this.useStartTime = a - d;
      }
      final String s2;
      final String s = s2 = (this.isTreatmentActive(a) ? this.phaseAt(a) : "");
      if (!(s).equals(this.lastClipName) || this.lastSampledItem != this.activeItem || b3) {
        final boolean b4 = (s).equals("start") || (s).equals("loop") || (s).equals("end");
        if (b4 || this.endSoundPlaying) {
          this.reset();
        }
        if (this.environment != null && b4) {
          this.activeSound =
              (this.environment)
                  .playNonSpatialSound(
                      ((this.activeItem).identifier() + "." + s), (s).equals((Object) "loop"));
          this.endSoundPlaying = (s).equals("end");
        }
        this.lastClipName = s;
        this.lastSampledItem = this.activeItem;
      }
      return;
    }
    throw new IllegalArgumentException("Invalid medical animation time");
  }

  private FirstPersonHandPose blendIdleHands(
      final FirstPersonHandPose firstPersonHandPose, final double b) {
    final float n = (float) Math.max(0.0, Math.min(1.0, b));
    final float n2 = 1.0f - n * n * n * (n * (n * 6.0f - 15.0f) + 10.0f);
    final float n3 = (float) Math.sin(3.141592653589793 * (double) n) * 0.018f;
    final Vector3f translation = ((firstPersonHandPose).knife()).getTranslation(new Vector3f());
    return transformHands(
        firstPersonHandPose,
        ((((new Matrix4f()).translation(0.16f * n2, -0.6f * n2 + n3, -0.1f * n2))
                    .translate((Vector3fc) translation))
                .rotateXYZ(0.38f * n2, -0.18f * n2, -0.14f * n2))
            .translate(-(translation).x, -(translation).y, -(translation).z));
  }

  private double phaseTime(final double n) {
    final String phase = this.phaseAt(n);
    int n2 = -1;
    switch ((phase).hashCode()) {
      case 96757808:
        {
          if ((phase).equals("equip")) {
            n2 = 1;
            break;
          }
          break;
        }
      case 100571:
        {
          if ((phase).equals("end")) {
            n2 = 0;
            break;
          }
          break;
        }
      case 3327652:
        {
          if ((phase).equals("loop")) {
            n2 = 3;
            break;
          }
          break;
        }
      case 109757538:
        {
          if ((phase).equals("start")) {
            n2 = 2;
            break;
          }
          break;
        }
    }
    return switch (n2) {
      case 0 -> n - this.exitStartTime;
      case 3 -> Math.max(0.0, n - this.useStartTime - this.sequenceDuration());
      case 1 -> n - this.equipStartTime;
      default -> 0.0;
      case 2 ->
          (n - this.useStartTime)
              * ((this.activeItem).preparationTicks() / 20.0)
              / Math.max(0.05, this.sequenceDuration());
    };
  }

  private static FirstPersonHandPose transformHands(
      final FirstPersonHandPose firstPersonHandPose, final Matrix4f matrix4f) {
    return new FirstPersonHandPose(
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).knife()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).rightWrist()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).leftWrist()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).rightForearm()),
        (new Matrix4f((Matrix4fc) matrix4f)).mul((Matrix4fc) (firstPersonHandPose).leftForearm()));
  }

  public boolean isTreatmentActive(final double n) {
    return this.itemIdentity != null && (this.equipTransitionPending || this.isActive(n));
  }

  public int selectedSlot() {
    return this.selectedSlot;
  }

  public MedicalAnimationController() {
    this.exitStartTime = Double.NEGATIVE_INFINITY;
    this.selectedSlot = -1;
    this.equipStartTime = Double.NEGATIVE_INFINITY;
    this.lastClipName = "";
    this.activeItem = MedicalItemType.OUTDOOR_MEDICAL_BOX;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.internal.LimbBoneSwitchTable;
import java.util.EnumMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PlayerPose {
  private final TransformComponents rightLegTransform;
  private final Map<LimbBone, TransformComponents> transformComponentsByLimbBone;
  private final Matrix4f weaponTransform;
  private final TransformComponents rightArmTransform;
  private final String clipName;
  private final double elapsedSeconds;
  private final TransformComponents leftArmTransform;
  private final PoseTransition poseTransition;
  private final TransformComponents bodyTransform;
  private final Matrix4f offHandWeaponTransform;
  private final String weaponId;
  private final String formId;
  private final TransformComponents leftLegTransform;
  private final TransformComponents hipsTransform;
  private final TransformComponents headTransform;

  public TransformComponents leftLegTransform() {
    return this.leftLegTransform;
  }

  public PoseTransition poseTransition() {
    return this.poseTransition;
  }

  public TransformComponents headTransform() {
    return this.headTransform;
  }

  public String clipName() {
    return this.clipName;
  }

  public TransformComponents rightArmTransform() {
    return this.rightArmTransform;
  }

  public Map<LimbBone, TransformComponents> transformComponentsByLimbBone() {
    return this.transformComponentsByLimbBone;
  }

  public TransformComponents rightLegTransform() {
    return this.rightLegTransform;
  }

  public Matrix4f weaponTransform() {
    return new Matrix4f((Matrix4fc) this.weaponTransform);
  }

  public String weaponId() {
    return this.weaponId;
  }

  public TransformComponents bodyTransform() {
    return this.bodyTransform;
  }

  public TransformComponents limbTransform(final LimbBone limbBone) {
    return this.transformComponentsByLimbBone.get(limbBone);
  }

  public Matrix4f offHandWeaponTransform() {
    return new Matrix4f((Matrix4fc) this.offHandWeaponTransform);
  }

  private static TransformComponents mirrorTransform(
      final TransformComponents transformComponents) {
    final Vector3f translation = transformComponents.translation();
    translation.x = -translation.x;
    final Quaternionf rotation = transformComponents.rotation();
    rotation.y = -rotation.y;
    rotation.z = -rotation.z;
    return new TransformComponents(translation, rotation, transformComponents.scale());
  }

  public String formId() {
    return this.formId;
  }

  public PlayerPose mirrored() {
    final EnumMap enumMap = new EnumMap((Class) LimbBone.class);
    for (final Map.Entry entry : this.transformComponentsByLimbBone.entrySet()) {
      enumMap.put(
          switch (LimbBoneSwitchTable.INDEX_BY_BONE[((LimbBone) entry.getKey()).ordinal()]) {
            default -> throw new IncompatibleClassChangeError();
            case 1 -> LimbBone.LEFT_UPPER_ARM;
            case 2 -> LimbBone.LEFT_FOREARM;
            case 3 -> LimbBone.RIGHT_UPPER_ARM;
            case 4 -> LimbBone.RIGHT_FOREARM;
            case 5 -> LimbBone.LEFT_THIGH;
            case 6 -> LimbBone.LEFT_SHIN;
            case 7 -> LimbBone.RIGHT_THIGH;
            case 8 -> LimbBone.RIGHT_SHIN;
          },
          mirrorTransform((TransformComponents) entry.getValue()));
    }
    return new PlayerPose(
        mirrorTransform(this.headTransform),
        mirrorTransform(this.bodyTransform),
        mirrorTransform(this.hipsTransform),
        mirrorTransform(this.rightArmTransform),
        mirrorTransform(this.leftArmTransform),
        mirrorTransform(this.leftLegTransform),
        mirrorTransform(this.rightLegTransform),
        enumMap,
        new Matrix4f().scaling(-1.0f, 1.0f, 1.0f).mul((Matrix4fc) this.weaponTransform),
        this.weaponId,
        this.formId,
        this.clipName,
        this.elapsedSeconds,
        new Matrix4f().scaling(-1.0f, 1.0f, 1.0f).mul((Matrix4fc) this.offHandWeaponTransform),
        (this.poseTransition == null)
            ? null
            : new PoseTransition(
                this.poseTransition.from().mirrored(),
                this.poseTransition.progress(),
                (this.poseTransition.snapshot() == null)
                    ? null
                    : this.poseTransition.snapshot().copy()));
  }

  public double elapsedSeconds() {
    return this.elapsedSeconds;
  }

  public TransformComponents hipsTransform() {
    return this.hipsTransform;
  }

  public TransformComponents leftArmTransform() {
    return this.leftArmTransform;
  }

  public PlayerPose withTransition(
      final PlayerPose from, final float progress, final PropPoseSnapshot snapshot) {
    return new PlayerPose(
        this.headTransform,
        this.bodyTransform,
        this.hipsTransform,
        this.leftArmTransform,
        this.rightArmTransform,
        this.rightLegTransform,
        this.leftLegTransform,
        this.transformComponentsByLimbBone,
        this.weaponTransform,
        this.weaponId,
        this.formId,
        this.clipName,
        this.elapsedSeconds,
        this.offHandWeaponTransform,
        new PoseTransition(from, progress, snapshot));
  }

  public PlayerPose(
      final TransformComponents headTransform,
      final TransformComponents bodyTransform,
      final TransformComponents hipsTransform,
      final TransformComponents leftArmTransform,
      final TransformComponents rightArmTransform,
      final TransformComponents rightLegTransform,
      final TransformComponents leftLegTransform,
      final Map<LimbBone, TransformComponents> map,
      final Matrix4f matrix4f,
      final String weaponId,
      final String formId,
      final String clipName,
      final double elapsedSeconds,
      final Matrix4f matrix4f2,
      final PoseTransition poseTransition) {
    this.headTransform = headTransform;
    this.bodyTransform = bodyTransform;
    this.hipsTransform = hipsTransform;
    this.leftArmTransform = leftArmTransform;
    this.rightArmTransform = rightArmTransform;
    this.rightLegTransform = rightLegTransform;
    this.leftLegTransform = leftLegTransform;
    this.transformComponentsByLimbBone =
        Map.copyOf((Map<? extends LimbBone, ? extends TransformComponents>) map);
    this.weaponTransform = new Matrix4f((Matrix4fc) matrix4f);
    this.offHandWeaponTransform = new Matrix4f((Matrix4fc) matrix4f2);
    this.poseTransition = poseTransition;
    this.weaponId = weaponId;
    this.formId = formId;
    this.clipName = clipName;
    this.elapsedSeconds = elapsedSeconds;
  }
}

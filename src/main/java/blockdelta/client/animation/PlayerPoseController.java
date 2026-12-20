//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.EnumMap;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class PlayerPoseController {
  private TwoBoneIkSolution ikSolution;
  private double actionDuration;
  private double weaponPoseBlendStartTime;
  private String actionClip;
  private final int[] rightHandBoneIndices;
  private Matrix4f matrix;
  private SkeletonPoseArrays locomotionBlendSource;
  private String locomotionTransitionClip;
  private final PlayerAnimationLibrary animationLibrary;
  private double postureBlendStartTime;
  private double locomotionClipStartTime;
  private double locomotionTransitionStartTime;
  private double lastLocomotionUpdateTime;
  private PropPoseSnapshot propPoses;
  private SkeletonPoseArrays postureBlendSource;
  private String weaponForm;
  private PlayerPose playerPose;
  private double locomotionPhaseStartTime;
  private String locomotionClip;
  private final Matrix4f[] matrixs;
  private String actionName;
  private double locomotionBlendStartTime;
  private double actionStartTime;
  private double actionPlaybackRate;
  private final float armScale;
  private String weaponIdentifier;
  private final SkeletonPoseArrays referenceBodyPose;
  private double specialPoseUpdateTime;
  private LocomotionInput locomotion;
  private static final String[] DIRECTION_SUFFIXES;

  private SkeletonPoseArrays sampleLocomotion(final double n) {
    if (this.locomotionTransitionClip != null) {
      return this.applyPostureBlend(
          (this.animationLibrary)
              .sample(this.locomotionTransitionClip, n - this.locomotionTransitionStartTime, false),
          n);
    }
    final String s =
        (this.locomotionClip).equals("sprint")
            ? (this.animationLibrary).resolveClip(this.weaponIdentifier, this.weaponForm, "sprint")
            : null;
    SkeletonPoseArrays skeletonPoseArrays;
    if (s != null) {
      skeletonPoseArrays =
          (this.animationLibrary).sample(s, n - this.locomotionClipStartTime, true);
    } else if (!(this.locomotionClip).equals("idle")
        && !(this.locomotionClip).equals("crouch")
        && !(this.locomotionClip).equals("swim_idle")
        && !(this.locomotionClip).equals("prone_idle")
        && !(this.locomotionClip).startsWith("swim_vertical_")
        && !(this.locomotionClip).contains("jump_loop")) {
      final double n2 =
          (Math.atan2((this.locomotion).strafe(), (this.locomotion).forward()) / 0.7853981633974483
                  + 8.0)
              % 8.0;
      final int n3 = (int) n2;
      final int n4 = (n3 + 1) % 8;
      final float n5 = (float) (n2 - n3);
      final String qualifiedClip =
          this.qualifiedClip(this.locomotionClip, PlayerPoseController.DIRECTION_SUFFIXES[n3]);
      final String qualifiedClip2 =
          this.qualifiedClip(this.locomotionClip, PlayerPoseController.DIRECTION_SUFFIXES[n4]);
      final double duration =
          (this.animationLibrary).duration(this.qualifiedClip(this.locomotionClip, "f"));
      final double n6 =
          (duration > 0.0) ? (Math.max(0.0, n - this.locomotionClipStartTime) / duration) : 0.0;
      skeletonPoseArrays =
          (this.animationLibrary)
              .interpolatePose(
                  (this.animationLibrary)
                      .sample(
                          qualifiedClip,
                          n6 * (this.animationLibrary).duration(qualifiedClip),
                          true),
                  (this.animationLibrary)
                      .sample(
                          qualifiedClip2,
                          n6 * (this.animationLibrary).duration(qualifiedClip2),
                          true),
                  n5);
    } else {
      skeletonPoseArrays =
          (this.animationLibrary)
              .sample(
                  ("common/"
                      + ((this.locomotionClip).startsWith("swim_vertical_")
                          ? (this.locomotionClip).replace("swim_vertical_", "swim_")
                          : this.locomotionClip)),
                  n - this.locomotionClipStartTime,
                  true);
    }
    return (s != null
            && (!(this.weaponIdentifier).equals("w06") || !(this.weaponForm).equals("sheathed")))
        ? skeletonPoseArrays
        : this.applyPostureBlend(skeletonPoseArrays, n);
  }

  public PlayerPose samplePlayerPose(final double n) {
    requireFiniteTime(n);
    final PlayerPose buildPlayerPose =
        this.buildPlayerPose(
            this.samplePronePose(n),
            ((this.actionClip != null)
                ? ((this.actionClip).contains("/prone_")
                    ? ("prone_" + this.actionName)
                    : this.actionName)
                : this.postureName()),
            (this.actionClip != null)
                ? this.animationTime(n)
                : Math.max(0.0, n - this.locomotionPhaseStartTime),
            n);
    final float blendProgress = blendProgress(n, this.specialPoseUpdateTime);
    return (this.playerPose != null && blendProgress < 1.0f)
        ? (buildPlayerPose)
            .withTransition(
                this.playerPose,
                blendProgress * blendProgress * (3.0f - 2.0f * blendProgress),
                this.propPoses)
        : buildPlayerPose;
  }

  private String transitionClip(
      final LocomotionInput locomotionInput,
      final LocomotionInput locomotionInput2,
      final String s,
      final String s2,
      final String s3,
      final String s4) {
    String resolveClip = null;
    if ((locomotionInput).prone() != (locomotionInput2).prone()) {
      return (locomotionInput2).swimming()
          ? null
          : ("common/prone_" + ((locomotionInput2).prone() ? "enter" : "exit"));
    }
    if ((locomotionInput2).prone()) {
      return null;
    }
    if (!(locomotionInput2).swimming()
        && (locomotionInput).onGround()
        && !(locomotionInput2).onGround()
        && (locomotionInput2).vertical() > 0.0) {
      resolveClip =
          "common/"
              + (((locomotionInput2).horizontalSpeed() > 0.025) ? "run_jump_enter" : "jump_enter");
    } else if (!(locomotionInput).onGround()
        && (locomotionInput2).onGround()
        && !(locomotionInput2).swimming()) {
      resolveClip =
          "common/"
              + ((locomotionInput2).sprinting()
                  ? "sprint_jump_land"
                  : (((locomotionInput2).horizontalSpeed() > 0.025)
                      ? "run_jump_land"
                      : "jump_land"));
    } else if ((locomotionInput).crouching() != (locomotionInput2).crouching()
        && !(locomotionInput2).swimming()) {
      resolveClip = "common/crouch_" + ((locomotionInput2).crouching() ? "enter" : "exit");
    } else if ((s2).equals("sprint") && !(s).equals("sprint")) {
      resolveClip = (this.animationLibrary).resolveClip(s3, s4, "sprint_enter");
      if (resolveClip == null) {
        resolveClip = "common/sprint_enter";
      }
    } else if ((s).equals("sprint") && !(s2).contains("jump") && !(locomotionInput2).swimming()) {
      resolveClip = "common/sprint_exit";
    } else if ((s).equals("idle") && ((s2).equals("walk") || (s2).equals("run"))) {
      resolveClip =
          "common/"
              + s2
              + "_enter_"
              + PlayerPoseController.DIRECTION_SUFFIXES[
                  Math.floorMod(
                      (int)
                          Math.round(
                              Math.atan2((locomotionInput2).strafe(), (locomotionInput2).forward())
                                  / 0.7853981633974483),
                      8)];
    }
    return (resolveClip != null && (this.animationLibrary).containsClip(resolveClip))
        ? resolveClip
        : null;
  }

  private float handOverrideWeight(final String s, final double n) {
    if (isWeaponIdentifier(this.weaponIdentifier)) {
      return ((s).startsWith("medical_") || (s).startsWith("prone_medical_")) ? 1.0f : 0.0f;
    }
    if ((this.weaponIdentifier).equals("w15")) {
      return 1.0f;
    }
    if (!(this.weaponForm).equals("sheathed") || (!(s).equals("equip") && !(s).equals("attack1"))) {
      return 0.0f;
    }
    final WeaponAssets assetsForForm = (WeaponRegistry.W06).assetsForForm(this.weaponForm);
    if (!(assetsForForm).isThirdPersonClip(s)) {
      return 0.0f;
    }
    int n2 = -1;
    for (int i = 0; i < ((assetsForForm).primaryMesh()).boneCount(); ++i) {
      if ((((assetsForForm).primaryMesh()).boneName(i)).equals("Bone002")) {
        n2 = i;
        break;
      }
    }
    if (n2 < 0) {
      return 0.0f;
    }
    final Vector3f scale =
        (((assetsForForm).sampleHandBones(s, n, false)).boneMatrix(n2)).getScale(new Vector3f());
    final float max =
        Math.max(
            0.0f,
            Math.min(
                1.0f, (Math.min((scale).x, Math.min((scale).y, (scale).z)) - 0.001f) / 0.099f));
    return max * max * (3.0f - 2.0f * max);
  }

  private static boolean isWeaponIdentifier(final String s) {
    return MedicalItemType.forIdentifier(("blockdelta:" + s)) != null;
  }

  private static TransformComponents transformFromPose(
      final Vector3f vector3f, final Quaternionf rotation) {
    return new TransformComponents(
        (new Vector3f((Vector3fc) vector3f)).mul(16.0f), rotation, new Vector3f(1.0f));
  }

  public PlayerPoseController() {
    this(PlayerAnimationLibraryHolder.animationLibrary);
  }

  private static String locomotionClip(final LocomotionInput locomotionInput) {
    final double horizontalSpeed = (locomotionInput).horizontalSpeed();
    if ((locomotionInput).prone()) {
      return (horizontalSpeed < 0.005) ? "prone_idle" : "prone";
    }
    if ((locomotionInput).swimming()) {
      if (horizontalSpeed < 0.005) {
        return ((locomotionInput).vertical() > 0.015)
            ? "swim_vertical_up"
            : (((locomotionInput).vertical() < -0.015) ? "swim_vertical_down" : "swim_idle");
      }
      if ((locomotionInput).vertical() > 0.02) {
        return "swim_up";
      }
      if ((locomotionInput).vertical() < -0.02) {
        return "swim_down";
      }
      return (locomotionInput).sprinting() ? "swim_sprint" : "swim";
    } else {
      if (!(locomotionInput).onGround()) {
        return (horizontalSpeed > 0.025) ? "run_jump_loop" : "jump_loop";
      }
      if (horizontalSpeed < 0.005) {
        return (locomotionInput).crouching() ? "crouch" : "idle";
      }
      if ((locomotionInput).crouching()) {
        return (locomotionInput).sprinting()
            ? "crouch_sprint"
            : ((horizontalSpeed > 0.12) ? "crouch_run" : "crouch_walk");
      }
      if ((locomotionInput).sprinting()) {
        return "sprint";
      }
      return (horizontalSpeed > 0.23) ? "run" : "walk";
    }
  }

  private double animationTime(final double n) {
    return Math.max(0.0, n - this.actionStartTime) * this.actionPlaybackRate;
  }

  private double medicalAnimationTime(final double n) {
    return ((this.actionName).equals("medical_equip") || (this.actionName).equals("medical_idle"))
        ? 0.0
        : this.animationTime(n);
  }

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("玩家动作时间无效");
    }
  }

  private static TwoBoneIkSolution offsetIkSolution(
      final TwoBoneIkSolution twoBoneIkSolution,
      final Vector3f vector3f,
      final Vector3f vector3f2,
      final Vector3f vector3f3,
      final Vector3f vector3f4) {
    final Vector3f sub =
        (new Vector3f((Vector3fc) vector3f)).sub((Vector3fc) (twoBoneIkSolution).start());
    final float length = (sub).length();
    if (length < 1.0E-5f) {
      return twoBoneIkSolution;
    }
    (sub).div(length);
    final float min = Math.min(length, 0.74999f);
    final Vector3f sub2;
    final Vector3f vector3f5 = sub2 = (vector3f2).sub((Vector3fc) (twoBoneIkSolution).start());
    (vector3f5)
        .sub((Vector3fc) (new Vector3f((Vector3fc) sub)).mul((vector3f5).dot((Vector3fc) sub)));
    if ((vector3f5).lengthSquared() < 1.0E-6f) {
      ((vector3f5).set((Vector3fc) vector3f3))
          .sub((Vector3fc) (new Vector3f((Vector3fc) sub)).mul((vector3f3).dot((Vector3fc) sub)));
      if ((vector3f5).lengthSquared() < 1.0E-6f) {
        (vector3f5)
            .set(
                (Math.abs((sub).x) < 0.8f) ? 1.0f : 0.0f,
                (Math.abs((sub).x) < 0.8f) ? 0.0f : 1.0f,
                0.0f);
        (vector3f5)
            .sub((Vector3fc) (new Vector3f((Vector3fc) sub)).mul((vector3f5).dot((Vector3fc) sub)));
      }
    }
    final float n = min * 0.5f;
    final Vector3f add =
        ((new Vector3f((Vector3fc) (twoBoneIkSolution).start()))
                .add((Vector3fc) (new Vector3f((Vector3fc) sub)).mul(n)))
            .add(
                (Vector3fc)
                    ((vector3f5).normalize())
                        .mul((float) Math.sqrt(Math.max(0.0f, 0.140625f - n * n))));
    final Vector3f add2 =
        (new Vector3f((Vector3fc) (twoBoneIkSolution).start())).add((Vector3fc) (sub).mul(min));
    return new TwoBoneIkSolution(
        twoBoneIkSolution.start(),
        add,
        add2,
        rotationBetween(
            vector3f3,
            (new Vector3f((Vector3fc) add)).sub((Vector3fc) (twoBoneIkSolution).start())),
        rotationBetween(vector3f4, (new Vector3f((Vector3fc) add2)).sub((Vector3fc) add)));
  }

  private TwoBoneIkSolution solveLimbIk(
      final Matrix4f[] array,
      final String s,
      final String s2,
      final String s3,
      final Vector3f vector3f) {
    final Vector3f jointPosition = this.jointPosition(array, s);
    final Vector3f jointPosition2 = this.jointPosition(array, s2);
    final Vector3f jointPosition3 = this.jointPosition(array, s3);
    final Vector3f normalize =
        ((new Vector3f((Vector3fc) jointPosition2)).sub((Vector3fc) jointPosition)).normalize();
    final Vector3f normalize2 =
        ((new Vector3f((Vector3fc) jointPosition3)).sub((Vector3fc) jointPosition2)).normalize();
    final Vector3f add =
        (new Vector3f((Vector3fc) vector3f))
            .add((Vector3fc) (new Vector3f((Vector3fc) normalize)).mul(0.375f));
    return new TwoBoneIkSolution(
        new Vector3f(vector3f),
        add,
        (new Vector3f((Vector3fc) add)).add((new Vector3f((Vector3fc) normalize2)).mul(0.375f)),
        rotationBetween(
            (this.jointRotation(array, s)).transform(new Vector3f(0.0f, 0.0f, 1.0f)), normalize),
        rotationBetween(
            (this.jointRotation(array, s2)).transform(new Vector3f(0.0f, 0.0f, 1.0f)), normalize2));
  }

  static {
    DIRECTION_SUFFIXES = new String[] {"f", "fr", "r", "br", "b", "bl", "l", "fl"};
  }

  private Vector3f handJointPosition(
      final Matrix4f[] array, final Matrix4f matrix4f, final String s) {
    final Matrix4f matrix4f2 = array[(this.animationLibrary).boneIndex("Weapon_RightHand_Joint")];
    return (matrix4f)
        .transformPosition(
            (((new Matrix4f())
                        .translationRotate(
                            (Vector3fc) (matrix4f2).getTranslation(new Vector3f()),
                            (Quaternionfc)
                                ((matrix4f2).getUnnormalizedRotation(new Quaternionf()))
                                    .normalize()))
                    .invert())
                .transformPosition(
                    (array[(this.animationLibrary).boneIndex(s)]).getTranslation(new Vector3f())));
  }

  private void updateSpecialWeaponPose(final double specialPoseUpdateTime) {
    final PlayerPose samplePlayerPose = this.samplePlayerPose(specialPoseUpdateTime);
    this.propPoses = PropPoseSampler.sampleProps(samplePlayerPose);
    this.playerPose =
        this.buildPlayerPose(
            this.samplePronePose(specialPoseUpdateTime),
            (samplePlayerPose).clipName(),
            (samplePlayerPose).elapsedSeconds(),
            specialPoseUpdateTime);
    this.ikSolution =
        (((this.weaponIdentifier).equals("w06")
                || (this.weaponIdentifier).equals("w15")
                || isWeaponIdentifier(this.weaponIdentifier))
            ? new TwoBoneIkSolution(
                (((samplePlayerPose).limbTransform(LimbBone.LEFT_UPPER_ARM)).toMatrix())
                    .getTranslation(new Vector3f()),
                (((samplePlayerPose).limbTransform(LimbBone.LEFT_FOREARM)).toMatrix())
                    .getTranslation(new Vector3f()),
                ((samplePlayerPose).offHandWeaponTransform()).getTranslation(new Vector3f()),
                ((samplePlayerPose).limbTransform(LimbBone.LEFT_UPPER_ARM)).rotation(),
                ((samplePlayerPose).limbTransform(LimbBone.LEFT_FOREARM)).rotation())
            : null);
    this.specialPoseUpdateTime = specialPoseUpdateTime;
  }

  private String postureName() {
    if ((this.locomotionClip).startsWith("swim")) {
      return "swim";
    }
    if ((this.locomotionClip).contains("jump")) {
      return "jump";
    }
    if ((this.locomotionClip).startsWith("crouch")) {
      return ((this.locomotion).horizontalSpeed() < 0.005) ? "idle" : "walk";
    }
    return this.locomotionClip;
  }

  private static Quaternionf rotationBetween(final Vector3f vector3f, final Vector3f vector3f2) {
    final Vector3f normalize = (new Vector3f((Vector3fc) vector3f2)).normalize();
    final Vector3f sub =
        (new Vector3f((Vector3fc) vector3f))
            .sub(
                (Vector3fc)
                    (new Vector3f((Vector3fc) normalize))
                        .mul((vector3f).dot((Vector3fc) normalize)));
    if ((sub).lengthSquared() < 1.0E-6f) {
      (sub)
          .set(
              (Math.abs((normalize).x) < 0.8f) ? 1.0f : 0.0f,
              (Math.abs((normalize).x) < 0.8f) ? 0.0f : 1.0f,
              0.0f);
      (sub)
          .sub(
              (Vector3fc)
                  (new Vector3f((Vector3fc) normalize)).mul((sub).dot((Vector3fc) normalize)));
    }
    (sub).normalize();
    return ((new Quaternionf())
            .setFromNormalized(
                (Matrix3fc)
                    (((new Matrix3f()).setColumn(0, (Vector3fc) sub))
                            .setColumn(1, (Vector3fc) normalize))
                        .setColumn(
                            2,
                            (Vector3fc)
                                ((new Vector3f((Vector3fc) sub)).cross((Vector3fc) normalize))
                                    .normalize())))
        .normalize();
  }

  private SkeletonPoseArrays sampleSequence(final double n) {
    final SkeletonPoseArrays sampleLocomotion = this.sampleLocomotion(n);
    final float blendProgress = blendProgress(n, this.locomotionBlendStartTime);
    return (this.locomotionBlendSource != null && blendProgress < 1.0f)
        ? (this.animationLibrary)
            .interpolatePose(
                this.locomotionBlendSource,
                sampleLocomotion,
                blendProgress * blendProgress * (3.0f - 2.0f * blendProgress))
        : sampleLocomotion;
  }

  public void playSequence(final String s, final String s2, final String s3, final double n) {
    this.setAnimation(s, s2, s3, n, 0.0, 1.0);
  }

  private static TransformComponents limbTransform(
      final TwoBoneIkSolution twoBoneIkSolution, final Vector3f vector3f) {
    final Vector3f add;
    return transformFromPose(
        add =
            ((((twoBoneIkSolution).upperRotation()).transform(new Vector3f(0.0f, 0.125f, 0.0f)))
                    .add((Vector3fc) (twoBoneIkSolution).start()))
                .add((Vector3fc) vector3f),
        (twoBoneIkSolution).upperRotation());
  }

  private static void applyLimbSolution(
      final EnumMap<LimbBone, TransformComponents> enumMap,
      final LimbBone limbBone,
      final LimbBone limbBone2,
      final TwoBoneIkSolution twoBoneIkSolution,
      final Vector3f vector3f) {
    (enumMap)
        .put(
            (LimbBone) (Enum) limbBone,
            transformFromPose(
                (new Vector3f((Vector3fc) (twoBoneIkSolution).start())).add((Vector3fc) vector3f),
                (twoBoneIkSolution).upperRotation()));
    (enumMap)
        .put(
            (LimbBone) (Enum) limbBone2,
            transformFromPose(
                (new Vector3f((Vector3fc) (twoBoneIkSolution).middle())).add((Vector3fc) vector3f),
                (twoBoneIkSolution).lowerRotation()));
  }

  public PlayerPoseController(final PlayerAnimationLibrary animationLibrary) {
    this.locomotion = LocomotionInput.neutral();
    this.weaponIdentifier = "";
    this.weaponForm = "normal";
    this.locomotionClip = "idle";
    this.actionPlaybackRate = 1.0;
    this.lastLocomotionUpdateTime = Double.NaN;
    this.animationLibrary = animationLibrary;
    this.rightHandBoneIndices =
        new int[] {
          (animationLibrary).boneIndex("RightHand"),
          (animationLibrary).boneIndex("Weapon_RightHand_Joint")
        };
    this.referenceBodyPose = (animationLibrary).sample("common/body_reference", 0.0, false);
    this.matrixs = (animationLibrary).boneMatrices(this.referenceBodyPose);
    this.armScale =
        0.45000002f
            / Math.max(
                0.05f,
                (this.jointPosition(this.matrixs, "RightForeArm"))
                    .distance((Vector3fc) this.jointPosition(this.matrixs, "RightHandMiddle1")));
  }

  private TwoBoneIkSolution alignHandIk(
      final TwoBoneIkSolution twoBoneIkSolution,
      final Matrix4f[] array,
      final Matrix4f matrix4f,
      final Vector3f vector3f,
      final String s,
      final double n,
      final double n2) {
    if (!(this.weaponIdentifier).equals("w06")
        && !(this.weaponIdentifier).equals("w15")
        && !isWeaponIdentifier(this.weaponIdentifier)) {
      return twoBoneIkSolution;
    }
    final boolean weaponIdentifier = isWeaponIdentifier(this.weaponIdentifier);
    final float handOverrideWeight = this.handOverrideWeight(s, n);
    final float blendProgress = blendProgress(n2, this.specialPoseUpdateTime);
    if (handOverrideWeight <= 0.0f && (this.ikSolution == null || blendProgress >= 1.0f)) {
      return twoBoneIkSolution;
    }
    Vector3f lerp = new Vector3f((Vector3fc) (twoBoneIkSolution).end());
    if (handOverrideWeight > 0.0f) {
      Vector3f vector3f2;
      if (weaponIdentifier) {
        vector3f2 =
            (this.handJointPosition(array, matrix4f, "LeftHandMiddle1")).sub((Vector3fc) vector3f);
      } else {
        vector3f2 =
            (array[(this.animationLibrary).boneIndex("LeftHandMiddle1")])
                .getTranslation(new Vector3f());
        ((new Matrix4f(
                    (Matrix4fc) array[(this.animationLibrary).boneIndex("Weapon_RightHand_Joint")]))
                .invert())
            .transformPosition(vector3f2);
        ((matrix4f).transformPosition(vector3f2)).sub((Vector3fc) vector3f);
      }
      final float n3 =
          weaponIdentifier
              ? 1.0f
              : ((this.ikSolution == null) ? blendProgress(n2, this.postureBlendStartTime) : 1.0f);
      (lerp).lerp((Vector3fc) vector3f2, handOverrideWeight * n3 * n3 * (3.0f - 2.0f * n3));
    }
    Vector3f lerp2 = new Vector3f((Vector3fc) (twoBoneIkSolution).middle());
    Vector3f vector3f3 =
        ((twoBoneIkSolution).upperRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f));
    Vector3f vector3f4 =
        ((twoBoneIkSolution).lowerRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f));
    if (!weaponIdentifier && this.ikSolution != null && blendProgress < 1.0f) {
      final float n4 = blendProgress * blendProgress * (3.0f - 2.0f * blendProgress);
      lerp =
          ((new Vector3f((Vector3fc) (this.ikSolution).end())).sub((Vector3fc) vector3f))
              .lerp((Vector3fc) lerp, n4);
      lerp2 =
          ((new Vector3f((Vector3fc) (this.ikSolution).middle())).sub((Vector3fc) vector3f))
              .lerp((Vector3fc) lerp2, n4);
      vector3f3 =
          (((this.ikSolution).upperRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f)))
              .lerp((Vector3fc) vector3f3, n4);
      vector3f4 =
          (((this.ikSolution).lowerRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f)))
              .lerp((Vector3fc) vector3f4, n4);
    }
    return offsetIkSolution(twoBoneIkSolution, lerp, lerp2, vector3f3, vector3f4);
  }

  private Quaternionf jointRotation(final Matrix4f[] array, final String s) {
    return (((new Quaternionf()).rotationX(3.1415927f))
            .mul(
                (Quaternionfc)
                    (array[(this.animationLibrary).boneIndex(s)])
                        .getUnnormalizedRotation(new Quaternionf())))
        .normalize();
  }

  private static float blendProgress(final double n, final double n2) {
    return (float) Math.max(0.0, Math.min(1.0, (n - n2) / 0.18));
  }

  private PlayerPose buildPlayerPose(
      final SkeletonPoseArrays skeletonPoseArrays,
      final String s,
      final double n,
      final double n2) {
    final Matrix4f[] boneMatrices;
    final Matrix4f[] array =
        boneMatrices = (this.animationLibrary).boneMatrices(skeletonPoseArrays);
    final Vector3f jointPosition = this.jointPosition(array, "Hips");
    final Vector3f add =
        (((new Vector3f((Vector3fc) jointPosition))
                    .sub((Vector3fc) this.jointPosition(this.matrixs, "Hips")))
                .mul(0.875f))
            .add(0.0f, 0.75f, 0.0f);
    final Vector3f normalize =
        ((new Vector3f((Vector3fc) jointPosition))
                .sub((Vector3fc) this.jointPosition(array, "Spine2")))
            .normalize();
    final Quaternionf rotationBetween =
        rotationBetween(
            ((this.jointPosition(array, "LeftShoulder"))
                    .sub((Vector3fc) this.jointPosition(array, "RightShoulder")))
                .normalize(),
            normalize);
    final Quaternionf normalize2 =
        ((this.jointRotation(array, "Hips"))
                .mul((Quaternionfc) (this.jointRotation(this.matrixs, "Hips")).invert()))
            .normalize();
    final Vector3f sub =
        (new Vector3f((Vector3fc) add))
            .sub((Vector3fc) (new Vector3f((Vector3fc) normalize)).mul(0.75f));
    final Vector3f add2 =
        ((rotationBetween).transform(new Vector3f(-0.3125f, 0.125f, 0.0f))).add((Vector3fc) sub);
    final Vector3f add3 =
        ((rotationBetween).transform(new Vector3f(0.3125f, 0.125f, 0.0f))).add((Vector3fc) sub);
    final Vector3f add4 =
        ((normalize2).transform(new Vector3f(-0.125f, 0.0f, 0.0f))).add((Vector3fc) add);
    final Vector3f add5 =
        ((normalize2).transform(new Vector3f(0.125f, 0.0f, 0.0f))).add((Vector3fc) add);
    final EnumMap enumMap = new EnumMap((Class) LimbBone.class);
    TwoBoneIkSolution twoBoneIkSolution =
        this.solveLimbIk(array, "RightArm", "RightForeArm", "RightHandMiddle1", add2);
    final TwoBoneIkSolution solveLimbIk =
        this.solveLimbIk(array, "LeftArm", "LeftForeArm", "LeftHandMiddle1", add3);
    final TwoBoneIkSolution solveLimbIk2 =
        this.solveLimbIk(array, "RightUpLeg", "RightLeg", "RightFoot", add4);
    final TwoBoneIkSolution solveLimbIk3 =
        this.solveLimbIk(array, "LeftUpLeg", "LeftLeg", "LeftFoot", add5);
    float a = Math.max(((solveLimbIk2).end()).y, ((solveLimbIk3).end()).y);
    if ((this.locomotion).prone()) {
      a =
          Math.max(
              a,
              Math.max(
                  Math.max(((twoBoneIkSolution).end()).y, ((solveLimbIk).end()).y),
                  Math.max((sub).y, (add).y) + 0.25f));
    }
    final Vector3f vector3f =
        new Vector3f(
            0.0f,
            ((this.locomotion).onGround() && !(this.locomotion).swimming()) ? (1.5f - a) : 0.0f,
            0.0f);
    final Quaternionf normalize3 =
        ((this.jointRotation(array, "Head"))
                .mul((Quaternionfc) (this.jointRotation(this.matrixs, "Head")).invert()))
            .normalize();
    final Matrix4f translationRotateScale =
        (new Matrix4f())
            .translationRotateScale(
                (Vector3fc)
                    ((((new Vector3f(
                                        (Vector3fc)
                                            this.jointPosition(array, "Weapon_RightHand_Joint")))
                                    .sub((Vector3fc) this.jointPosition(array, "RightHandMiddle1")))
                                .mul(this.armScale))
                            .add((Vector3fc) (twoBoneIkSolution).end()))
                        .add((Vector3fc) vector3f),
                (Quaternionfc) this.jointRotation(array, "Weapon_RightHand_Joint"),
                (Vector3fc) new Vector3f(this.armScale));
    final boolean b =
        isWeaponIdentifier(this.weaponIdentifier)
            && ((s).startsWith("medical_") || (s).startsWith("prone_medical_"));
    final Matrix4f[] array2 =
        (b && this.actionClip != null)
            ? (this.animationLibrary)
                .boneMatrices(
                    (this.animationLibrary)
                        .sample(this.actionClip, this.medicalAnimationTime(n2), false))
            : array;
    if (b && ((s).equals("medical_equip") || (s).equals("prone_medical_equip"))) {
      final float n3 = (float) Math.max(0.0, Math.min(1.0, n / 0.6));
      final float n4 = 1.0f - n3 * n3 * (3.0f - 2.0f * n3);
      ((translationRotateScale)
              .translateLocal(
                  -0.1f * n4, ((this.locomotion).prone() ? -0.05f : 0.32f) * n4, 0.18f * n4))
          .rotateX(-0.35f * n4);
    }
    if (b && ((s).equals("medical_idle") || (s).equals("prone_medical_idle"))) {
      final float n5 = (float) Math.sin(n2 * 3.141592653589793 * 0.82);
      final float n6 = (float) Math.sin(n2 * 3.141592653589793 * 1.18 + 0.7);
      ((translationRotateScale).translateLocal(0.0015f * n6, 0.0028f * n5, 0.001f * n5))
          .rotateZ(0.003f * n6);
    }
    if (b) {
      final float n7 =
          (float) Math.max(0.0, Math.min(1.0, (n2 - this.weaponPoseBlendStartTime) / 0.2));
      if (this.matrix != null && n7 < 1.0f) {
        final float n8 = n7 * n7 * (3.0f - 2.0f * n7);
        (translationRotateScale)
            .translationRotateScale(
                (Vector3fc)
                    ((this.matrix).getTranslation(new Vector3f()))
                        .lerp(
                            (Vector3fc) (translationRotateScale).getTranslation(new Vector3f()),
                            n8),
                (Quaternionfc)
                    (((this.matrix).getUnnormalizedRotation(new Quaternionf()))
                            .slerp(
                                (Quaternionfc)
                                    (translationRotateScale)
                                        .getUnnormalizedRotation(new Quaternionf()),
                                n8))
                        .normalize(),
                (Vector3fc)
                    ((this.matrix).getScale(new Vector3f()))
                        .lerp((Vector3fc) (translationRotateScale).getScale(new Vector3f()), n8));
      }
      this.alignHandJoints(
          translationRotateScale,
          array2,
          (new Vector3f((Vector3fc) (twoBoneIkSolution).start())).add((Vector3fc) vector3f),
          (new Vector3f((Vector3fc) (solveLimbIk).start())).add((Vector3fc) vector3f));
      twoBoneIkSolution =
          offsetIkSolution(
              twoBoneIkSolution,
              (this.handJointPosition(array2, translationRotateScale, "RightHandMiddle1"))
                  .sub((Vector3fc) vector3f),
              new Vector3f((Vector3fc) (twoBoneIkSolution).middle()),
              ((twoBoneIkSolution).upperRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f)),
              ((twoBoneIkSolution).lowerRotation()).transform(new Vector3f(1.0f, 0.0f, 0.0f)));
    }
    final TwoBoneIkSolution alignHandIk =
        this.alignHandIk(solveLimbIk, array2, translationRotateScale, vector3f, s, n, n2);
    applyLimbSolution(
        enumMap, LimbBone.RIGHT_UPPER_ARM, LimbBone.RIGHT_FOREARM, twoBoneIkSolution, vector3f);
    applyLimbSolution(
        enumMap, LimbBone.LEFT_UPPER_ARM, LimbBone.LEFT_FOREARM, alignHandIk, vector3f);
    applyLimbSolution(enumMap, LimbBone.RIGHT_THIGH, LimbBone.RIGHT_SHIN, solveLimbIk2, vector3f);
    applyLimbSolution(enumMap, LimbBone.LEFT_THIGH, LimbBone.LEFT_SHIN, solveLimbIk3, vector3f);
    return new PlayerPose(
        transformFromPose((new Vector3f((Vector3fc) sub)).add((Vector3fc) vector3f), normalize3),
        transformFromPose(
            (new Vector3f((Vector3fc) sub)).add((Vector3fc) vector3f), rotationBetween),
        transformFromPose((new Vector3f((Vector3fc) add)).add((Vector3fc) vector3f), normalize2),
        limbTransform(twoBoneIkSolution, vector3f),
        limbTransform(alignHandIk, vector3f),
        transformFromPose(
            (new Vector3f((Vector3fc) add4)).add((Vector3fc) vector3f),
            (solveLimbIk2).upperRotation()),
        transformFromPose(
            (new Vector3f((Vector3fc) add5)).add((Vector3fc) vector3f),
            (solveLimbIk3).upperRotation()),
        enumMap,
        translationRotateScale,
        this.weaponIdentifier,
        this.weaponForm,
        s,
        n,
        (new Matrix4f())
            .translationRotateScale(
                (new Vector3f((Vector3fc) (alignHandIk).end())).add((Vector3fc) vector3f),
                this.jointRotation(array, "Weapon_LeftHand_Joint"),
                new Vector3f(this.armScale)),
        null);
  }

  private Vector3f jointPosition(final Matrix4f[] array, final String s) {
    final Vector3f translation;
    final Vector3f vector3f =
        translation = (array[(this.animationLibrary).boneIndex(s)]).getTranslation(new Vector3f());
    return (vector3f).set((vector3f).x, -(vector3f).y, -(vector3f).z);
  }

  private String qualifiedClip(final String s, final String s2) {
    final String s3 = "common/" + s + "_" + s2;
    return (this.animationLibrary).containsClip(s3) ? s3 : ("common/" + s + "_f");
  }

  private SkeletonPoseArrays applyPostureBlend(
      final SkeletonPoseArrays skeletonPoseArrays, final double n) {
    final boolean equals = "common/prone_exit".equals(this.locomotionTransitionClip);
    final boolean b = equals || "common/prone_enter".equals(this.locomotionTransitionClip);
    if (!(this.locomotion).prone() && !equals) {
      if ((this.weaponIdentifier).equals("w06")
          && (this.weaponForm).equals("sheathed")
          && !(this.locomotion).swimming()) {
        final String resolveClip =
            (this.animationLibrary).resolveClip("unarmed", "normal", "relaxed");
        return (resolveClip == null)
            ? skeletonPoseArrays
            : (this.animationLibrary)
                .applyShoulderOffsets(
                    skeletonPoseArrays,
                    (this.animationLibrary)
                        .sample(resolveClip, n - this.locomotionPhaseStartTime, true));
      }
      String s =
          (this.animationLibrary)
              .resolveClip(
                  this.weaponIdentifier,
                  this.weaponForm,
                  (this.locomotion).crouching() ? "crouchPose" : "idlePose");
      String s2 =
          (this.animationLibrary)
              .resolveClip(
                  this.weaponIdentifier,
                  this.weaponForm,
                  (this.locomotion).crouching() ? "crouchReference" : "idleReference");
      if (s == null || s2 == null) {
        s = (this.animationLibrary).resolveClip(this.weaponIdentifier, this.weaponForm, "idlePose");
        s2 =
            (this.animationLibrary)
                .resolveClip(this.weaponIdentifier, this.weaponForm, "idleReference");
      }
      return (s != null && s2 != null && !(this.locomotion).swimming())
          ? (this.animationLibrary)
              .applyReferencePose(
                  skeletonPoseArrays,
                  (this.animationLibrary).sample(s, n - this.locomotionPhaseStartTime, true),
                  (this.animationLibrary).sample(s2, 0.0, false))
          : skeletonPoseArrays;
    } else {
      final String resolveClip2 =
          (this.animationLibrary)
              .resolveClip(
                  this.weaponIdentifier, this.weaponForm, equals ? "idlePose" : "pronePose");
      if (resolveClip2 == null) {
        return skeletonPoseArrays;
      }
      final SkeletonPoseArrays sample = (this.animationLibrary).sample(resolveClip2, 0.0, false);
      if (b) {
        return (this.animationLibrary)
            .copyBoneChannels(skeletonPoseArrays, sample, this.rightHandBoneIndices);
      }
      final String resolveClip3 =
          (this.animationLibrary)
              .resolveClip(this.weaponIdentifier, this.weaponForm, "proneReference");
      return (resolveClip3 == null)
          ? skeletonPoseArrays
          : (this.animationLibrary)
              .composeJointPose(
                  skeletonPoseArrays,
                  sample,
                  (this.animationLibrary).sample(resolveClip3, 0.0, false),
                  this.rightHandBoneIndices[1]);
    }
  }

  public void setAnimation(
      final String s,
      final String s2,
      String s3,
      final double actionStartTime,
      final double d,
      final double n) {
    requireFiniteTime(actionStartTime);
    if (!Double.isFinite(d) || d < 0.0 || !Double.isFinite(n) || n <= 0.0) {
      throw new IllegalArgumentException("玩家动作时长无效");
    }
    final String anObject = (s == null) ? "" : s;
    final String s4 = (s2 == null) ? "normal" : s2;
    final String s5 =
        (isWeaponIdentifier(anObject)
                && ((s3).equals("medical_equip") || (s3).equals("medical_idle")))
            ? "medical_start"
            : s3;
    String s6 =
        (this.animationLibrary)
            .resolveClip(anObject, s4, ((this.locomotion).prone() ? ("prone_" + s5) : s5));
    if ((this.locomotion).prone() && s6 == null) {
      return;
    }
    if (s6 == null && (s3).equals("equip_special")) {
      s6 = (this.animationLibrary).resolveClip(anObject, s4, "equip");
      s3 = "equip";
    }
    if (s6 == null && (s3).equals("inspect_special")) {
      s6 = (this.animationLibrary).resolveClip(anObject, s4, "inspect");
    }
    if (s6 == null) {
      return;
    }
    this.matrix =
        (((this.weaponIdentifier).equals(anObject)
                && isWeaponIdentifier(anObject)
                && this.actionClip != null)
            ? (this.samplePlayerPose(actionStartTime)).weaponTransform()
            : null);
    this.weaponPoseBlendStartTime = actionStartTime;
    this.updateSpecialWeaponPose(actionStartTime);
    this.postureBlendSource = this.samplePronePose(actionStartTime);
    this.postureBlendStartTime = actionStartTime;
    this.weaponIdentifier = anObject;
    this.weaponForm = s4;
    this.actionName = s3;
    this.actionClip = s6;
    this.actionStartTime = actionStartTime;
    this.actionPlaybackRate = n;
    this.actionDuration =
        ((d > 0.0)
            ? d
            : ((s3).equals("medical_idle")
                ? Double.POSITIVE_INFINITY
                : ((s3).equals("medical_equip")
                    ? 0.6
                    : ((this.animationLibrary).duration(s6) / n))));
  }

  public void reset() {
    this.locomotion = LocomotionInput.neutral();
    this.weaponIdentifier = "";
    this.weaponForm = "normal";
    this.locomotionClip = "idle";
    this.locomotionPhaseStartTime = 0.0;
    this.locomotionClipStartTime = 0.0;
    this.locomotionTransitionClip = null;
    this.locomotionTransitionStartTime = 0.0;
    this.postureBlendSource = null;
    this.postureBlendStartTime = 0.0;
    this.locomotionBlendSource = null;
    this.locomotionBlendStartTime = 0.0;
    this.actionName = null;
    this.actionClip = null;
    this.actionStartTime = 0.0;
    this.actionDuration = 0.0;
    this.actionPlaybackRate = 1.0;
    this.matrix = null;
    this.weaponPoseBlendStartTime = 0.0;
    this.playerPose = null;
    this.ikSolution = null;
    this.propPoses = null;
    this.specialPoseUpdateTime = 0.0;
    this.lastLocomotionUpdateTime = Double.NaN;
  }

  public void update(final double postureBlendStartTime) {
    requireFiniteTime(postureBlendStartTime);
    final SkeletonPoseArrays samplePronePose = this.samplePronePose(postureBlendStartTime);
    if (this.actionClip != null) {
      this.updateSpecialWeaponPose(postureBlendStartTime);
    }
    this.actionName = null;
    this.actionClip = null;
    this.postureBlendSource = samplePronePose;
    this.postureBlendStartTime = postureBlendStartTime;
  }

  public void updateLocomotion(
      final LocomotionInput locomotionInput,
      final String s,
      final String s2,
      final double lastLocomotionUpdateTime) {
    requireFiniteTime(lastLocomotionUpdateTime);
    if (locomotionInput == null) {
      throw new IllegalArgumentException("玩家动作输入为空");
    }
    final String s3 = (s == null) ? "" : s;
    final String anObject = (s2 == null) ? "normal" : s2;
    if (Double.isFinite(this.lastLocomotionUpdateTime)
        && (lastLocomotionUpdateTime < this.lastLocomotionUpdateTime
            || lastLocomotionUpdateTime - this.lastLocomotionUpdateTime > 2.0)) {
      this.reset();
    }
    final boolean finite = Double.isFinite(this.lastLocomotionUpdateTime);
    final SkeletonPoseArrays sampleSequence = this.sampleSequence(lastLocomotionUpdateTime);
    final SkeletonPoseArrays samplePronePose = this.samplePronePose(lastLocomotionUpdateTime);
    final String locomotionClip = locomotionClip(locomotionInput);
    final boolean b = !(this.weaponIdentifier).equals(s3) || !(this.weaponForm).equals(anObject);
    final boolean b2 = (this.locomotion).prone() != (locomotionInput).prone();
    if (!finite || b) {
      this.locomotionPhaseStartTime = lastLocomotionUpdateTime;
      this.locomotionClipStartTime = lastLocomotionUpdateTime;
      this.locomotionBlendSource = (finite ? sampleSequence : null);
      this.locomotionBlendStartTime = lastLocomotionUpdateTime;
    }
    if (b) {
      if ((this.weaponIdentifier).equals(s3)) {
        this.updateSpecialWeaponPose(lastLocomotionUpdateTime);
      } else {
        this.playerPose = null;
        this.ikSolution = null;
        this.propPoses = null;
      }
      this.actionName = null;
      this.actionClip = null;
    }
    if (finite && b2) {
      if (!b && this.actionClip != null) {
        this.updateSpecialWeaponPose(lastLocomotionUpdateTime);
      }
      this.actionName = null;
      this.actionClip = null;
      this.postureBlendSource = null;
      this.postureBlendStartTime = lastLocomotionUpdateTime;
    }
    if (this.actionClip != null
        && lastLocomotionUpdateTime - this.actionStartTime >= this.actionDuration) {
      this.updateSpecialWeaponPose(lastLocomotionUpdateTime);
      this.actionName = null;
      this.actionClip = null;
      this.postureBlendSource = samplePronePose;
      this.postureBlendStartTime = lastLocomotionUpdateTime;
    }
    if (!(locomotionClip).equals(this.locomotionClip)) {
      this.locomotionTransitionClip =
          (finite
              ? this.transitionClip(
                  this.locomotion,
                  locomotionInput,
                  this.locomotionClip,
                  locomotionClip,
                  s3,
                  anObject)
              : null);
      this.locomotionTransitionStartTime = lastLocomotionUpdateTime;
      this.locomotionClip = locomotionClip;
      this.locomotionPhaseStartTime = lastLocomotionUpdateTime;
      this.locomotionClipStartTime = lastLocomotionUpdateTime;
      this.locomotionBlendSource = (finite ? (b2 ? samplePronePose : sampleSequence) : null);
      this.locomotionBlendStartTime = lastLocomotionUpdateTime;
    } else if (this.locomotionTransitionClip != null
        && lastLocomotionUpdateTime - this.locomotionTransitionStartTime
            >= (this.animationLibrary).duration(this.locomotionTransitionClip)) {
      this.locomotionTransitionClip = null;
      this.locomotionClipStartTime = lastLocomotionUpdateTime;
      this.locomotionBlendSource = sampleSequence;
      this.locomotionBlendStartTime = lastLocomotionUpdateTime;
    }
    if (finite && b && this.actionClip == null && !b2) {
      this.postureBlendSource = samplePronePose;
      this.postureBlendStartTime = lastLocomotionUpdateTime;
    }
    this.locomotion = locomotionInput;
    this.weaponIdentifier = s3;
    this.weaponForm = anObject;
    this.lastLocomotionUpdateTime = lastLocomotionUpdateTime;
  }

  private SkeletonPoseArrays samplePronePose(final double n) {
    final SkeletonPoseArrays sampleSequence = this.sampleSequence(n);
    if ((this.locomotion).prone()) {
      final SkeletonPoseArrays skeletonPoseArrays =
          (this.actionClip != null && (this.actionClip).contains("/prone_"))
              ? (this.animationLibrary)
                  .composePoses(
                      sampleSequence,
                      (this.animationLibrary)
                          .sample(this.actionClip, this.medicalAnimationTime(n), false))
              : sampleSequence;
      final float blendProgress = blendProgress(n, this.postureBlendStartTime);
      return (this.postureBlendSource != null && blendProgress < 1.0f)
          ? (this.animationLibrary)
              .interpolatePose(
                  this.postureBlendSource,
                  skeletonPoseArrays,
                  blendProgress * blendProgress * (3.0f - 2.0f * blendProgress))
          : skeletonPoseArrays;
    }
    SkeletonPoseArrays interpolatePose =
        (this.actionClip == null)
            ? sampleSequence
            : (this.animationLibrary)
                .composeUpperBodyPose(
                    sampleSequence,
                    (this.animationLibrary)
                        .sample(this.actionClip, this.medicalAnimationTime(n), false),
                    this.referenceBodyPose);
    final float blendProgress2 = blendProgress(n, this.postureBlendStartTime);
    if (this.postureBlendSource != null && blendProgress2 < 1.0f) {
      interpolatePose =
          (this.animationLibrary)
              .interpolatePose(
                  this.postureBlendSource,
                  interpolatePose,
                  blendProgress2 * blendProgress2 * (3.0f - 2.0f * blendProgress2));
    }
    return (this.animationLibrary).composePoses(sampleSequence, interpolatePose);
  }

  private void alignHandJoints(
      final Matrix4f matrix4f,
      final Matrix4f[] array,
      final Vector3f vector3f,
      final Vector3f vector3f2) {
    final Vector3f handJointPosition =
        this.handJointPosition(array, new Matrix4f(), "RightHandMiddle1");
    final Vector3f handJointPosition2 =
        this.handJointPosition(array, new Matrix4f(), "LeftHandMiddle1");
    for (int i = 0; i < 12; ++i) {
      for (int j = 0; j < 2; ++j) {
        final Vector3f sub =
            ((matrix4f)
                    .transformPosition(
                        new Vector3f(
                            (Vector3fc) ((j == 0) ? handJointPosition : handJointPosition2))))
                .sub((Vector3fc) ((j == 0) ? vector3f : vector3f2));
        final float length = (sub).length();
        if (length > 0.745f) {
          (matrix4f).translateLocal((Vector3fc) (sub).mul((0.745f - length) / length));
        }
      }
    }
  }
}

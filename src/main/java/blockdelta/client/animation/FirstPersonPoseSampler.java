//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.BladeGeometryCache;
import blockdelta.client.model.CpuMeshSkinner;
import blockdelta.client.model.RenderMesh;
import blockdelta.client.model.WeaponMeshSequence;
import blockdelta.client.model.WeaponModelKey;
import blockdelta.client.model.WeaponRenderData;
import blockdelta.client.render.WeaponFormKey;
import blockdelta.common.config.ConfigurationStore;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class FirstPersonPoseSampler {
  private static final Map<WeaponModelKey, List<RenderMesh>> meshByWeaponModelKey;
  private static final Map<WeaponFormKey, List<RenderMesh>> meshByWeaponFormKey;

  public static FirstPersonHandPose sampleHandPose(
      final WeaponDefinition weaponDefinition,
      final String s,
      final AnimationSnapshot animationSnapshot) {
    return sampleBlendedHands(
        weaponDefinition.assetsForForm(s),
        animationSnapshot,
        (weaponDefinition == WeaponRegistry.W06)
            ? 1.0f
            : ((float) ConfigurationStore.currentConfiguration.firstPersonScale()));
  }

  public static WeaponRenderData sampleWeapon(
      final WeaponDefinition weaponDefinition,
      final AnimationSnapshot animationSnapshot,
      final double n) {
    return sampleWeaponForForm(
        weaponDefinition, animationSnapshot, n, weaponDefinition.defaultForm());
  }

  public static List<RenderMesh> meshesForClip(final WeaponDefinition weapon, final String s) {
    return FirstPersonPoseSampler.meshByWeaponFormKey.computeIfAbsent(
        new WeaponFormKey(weapon, weapon.displayForm(s)),
        weaponFormKey -> weaponFormKey.weapon().meshesForForm(weaponFormKey.form()));
  }

  private static BonePose sampleBonePose(
      final WeaponAssets weaponAssets, final String s, final double n) {
    final String s2 = weaponAssets.hasCameraClip(s) ? s : "idle";
    return weaponAssets.sampleBladeBones(s2, n, s2.equals((Object) "idle"));
  }

  public static FirstPersonHandPose sampleHandPose(
      final WeaponAssets weaponAssets, final AnimationSnapshot animationSnapshot) {
    FirstPersonHandPose firstPersonHandPose =
        (animationSnapshot.clip().equals("idle") && animationSnapshot.idlePose() != null)
            ? animationSnapshot.idlePose()
            : weaponAssets.sampleHands(
                animationSnapshot.clip(),
                animationSnapshot.time(),
                animationSnapshot.clip().equals((Object) "idle"));
    if (animationSnapshot.blendIn() < 1.0f && animationSnapshot.transition() != null) {
      final ClipTransition transition = animationSnapshot.transition();
      firstPersonHandPose =
          blendHandPoses(
              (transition.sourceSnapshot() == null)
                  ? weaponAssets.sampleHands(
                      transition.clip(),
                      transition.time(),
                      transition.clip().equals((Object) "idle"))
                  : sampleHandPose(weaponAssets, transition.sourceSnapshot()),
              firstPersonHandPose,
              animationSnapshot.blendIn());
    }
    if (animationSnapshot.blendOut() < 1.0f) {
      final String s = "finish_" + animationSnapshot.clip();
      final String s2 = weaponAssets.hasHandClip(s) ? s : "idle";
      firstPersonHandPose =
          blendHandPoses(
              (animationSnapshot.idlePose() == null)
                  ? weaponAssets.sampleHands(s2, 0.0, true)
                  : animationSnapshot.idlePose(),
              firstPersonHandPose,
              animationSnapshot.blendOut());
    }
    return firstPersonHandPose;
  }

  private static ArmMatrices solveArm(
      final Matrix4f matrix4f, final Matrix4f matrix4f2, final Vector3f vector3f, final float n) {
    final Matrix4f wrist = new Matrix4f((Matrix4fc) matrix4f);
    final Matrix4f forearm = new Matrix4f((Matrix4fc) matrix4f2);
    final Vector3f sub =
        wrist
            .getTranslation(new Vector3f())
            .sub((Vector3fc) forearm.getTranslation(new Vector3f()));
    final float length = sub.length();
    if (length < 1.0E-4f) {
      return new ArmMatrices(wrist, forearm);
    }
    sub.div(length);
    final Vector3f fma = new Vector3f((Vector3fc) vector3f).fma(-n, (Vector3fc) sub);
    return new ArmMatrices(
        wrist.setTranslation((Vector3fc) fma),
        forearm.setTranslation(
            (Vector3fc) new Vector3f((Vector3fc) fma).fma(-length, (Vector3fc) sub)));
  }

  public static FirstPersonHandPose blendHandPoses(
      final FirstPersonHandPose firstPersonHandPose,
      final FirstPersonHandPose firstPersonHandPose2,
      final float f) {
    if (!Float.isFinite(f) || f < 0.0f || f > 1.0f) {
      throw new IllegalArgumentException("手部混合权重越界");
    }
    if (f == 0.0f) {
      return firstPersonHandPose;
    }
    if (f == 1.0f) {
      return firstPersonHandPose2;
    }
    final Matrix4f interpolateMatrix =
        interpolateMatrix(firstPersonHandPose.rightWrist(), firstPersonHandPose2.rightWrist(), f);
    final Matrix4f blendBoneMatrices =
        blendBoneMatrices(
            interpolateMatrix,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.leftWrist(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.leftWrist(),
            f);
    return new FirstPersonHandPose(
        blendBoneMatrices(
            interpolateMatrix,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.knife(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.knife(),
            f),
        interpolateMatrix,
        blendBoneMatrices,
        blendArmMatrices(
            interpolateMatrix,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.rightForearm(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.rightForearm(),
            f),
        blendArmMatrices(
            blendBoneMatrices,
            firstPersonHandPose.leftWrist(),
            firstPersonHandPose.leftForearm(),
            firstPersonHandPose2.leftWrist(),
            firstPersonHandPose2.leftForearm(),
            f));
  }

  private static Matrix4f blendBoneMatrices(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final Matrix4f matrix4f3,
      final Matrix4f matrix4f4,
      final Matrix4f matrix4f5,
      final float n) {
    return new Matrix4f((Matrix4fc) matrix4f)
        .mul(
            (Matrix4fc)
                interpolateMatrix(
                    matrix4f2.invert().mul((Matrix4fc) matrix4f3),
                    matrix4f4.invert().mul((Matrix4fc) matrix4f5),
                    n));
  }

  public static FirstPersonHandPose composeHandPoses(
      final FirstPersonHandPose firstPersonHandPose,
      final FirstPersonHandPose firstPersonHandPose2,
      final FirstPersonHandPose firstPersonHandPose3) {
    final Matrix4f mul =
        new Matrix4f((Matrix4fc) firstPersonHandPose.rightWrist())
            .mul((Matrix4fc) firstPersonHandPose2.rightWrist().invert())
            .mul((Matrix4fc) firstPersonHandPose3.rightWrist());
    final Matrix4f composeArmMatrices =
        composeArmMatrices(
            mul,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.leftWrist(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.leftWrist(),
            firstPersonHandPose3.rightWrist(),
            firstPersonHandPose3.leftWrist());
    return new FirstPersonHandPose(
        composeArmMatrices(
            mul,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.knife(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.knife(),
            firstPersonHandPose3.rightWrist(),
            firstPersonHandPose3.knife()),
        mul,
        composeArmMatrices,
        composeArmMatrices(
            mul,
            firstPersonHandPose.rightWrist(),
            firstPersonHandPose.rightForearm(),
            firstPersonHandPose2.rightWrist(),
            firstPersonHandPose2.rightForearm(),
            firstPersonHandPose3.rightWrist(),
            firstPersonHandPose3.rightForearm()),
        composeArmMatrices(
            composeArmMatrices,
            firstPersonHandPose.leftWrist(),
            firstPersonHandPose.leftForearm(),
            firstPersonHandPose2.leftWrist(),
            firstPersonHandPose2.leftForearm(),
            firstPersonHandPose3.leftWrist(),
            firstPersonHandPose3.leftForearm()));
  }

  private static Matrix4f blendArmMatrices(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final Matrix4f matrix4f3,
      final Matrix4f matrix4f4,
      final Matrix4f matrix4f5,
      final float n) {
    final Matrix4f mul = matrix4f2.invert().mul((Matrix4fc) matrix4f3);
    final Matrix4f mul2 = matrix4f4.invert().mul((Matrix4fc) matrix4f5);
    final Vector3f translation = mul.getTranslation(new Vector3f());
    final Vector3f translation2 = mul2.getTranslation(new Vector3f());
    final float length = translation.length();
    final float length2 = translation2.length();
    final Matrix4f interpolateMatrix = interpolateMatrix(mul, mul2, n);
    if (length > 1.0E-5f && length2 > 1.0E-5f) {
      translation.div(length);
      translation2.div(length2);
      interpolateMatrix.setTranslation(
          (Vector3fc)
              new Quaternionf()
                  .slerp(
                      (Quaternionfc)
                          new Quaternionf()
                              .rotationTo((Vector3fc) translation, (Vector3fc) translation2),
                      n)
                  .transform(translation)
                  .mul(length + (length2 - length) * n));
    }
    return new Matrix4f((Matrix4fc) matrix4f).mul((Matrix4fc) interpolateMatrix);
  }

  static {
    meshByWeaponModelKey = new ConcurrentHashMap<WeaponModelKey, List<RenderMesh>>();
    meshByWeaponFormKey = new ConcurrentHashMap<WeaponFormKey, List<RenderMesh>>();
  }

  private static Matrix4f composeArmMatrices(
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final Matrix4f matrix4f3,
      final Matrix4f matrix4f4,
      final Matrix4f matrix4f5,
      final Matrix4f matrix4f6,
      final Matrix4f matrix4f7) {
    return new Matrix4f((Matrix4fc) matrix4f)
        .mul((Matrix4fc) matrix4f2.invert().mul((Matrix4fc) matrix4f3))
        .mul((Matrix4fc) matrix4f4.invert().mul((Matrix4fc) matrix4f5).invert())
        .mul((Matrix4fc) matrix4f6.invert().mul((Matrix4fc) matrix4f7));
  }

  private static Matrix4f interpolateMatrix(
      final Matrix4f matrix4f, final Matrix4f matrix4f2, final float n) {
    return new Matrix4f()
        .translationRotateScale(
            (Vector3fc)
                matrix4f
                    .getTranslation(new Vector3f())
                    .lerp((Vector3fc) matrix4f2.getTranslation(new Vector3f()), n),
            (Quaternionfc)
                matrix4f
                    .getUnnormalizedRotation(new Quaternionf())
                    .normalize()
                    .slerp(
                        (Quaternionfc)
                            matrix4f2.getUnnormalizedRotation(new Quaternionf()).normalize(),
                        n)
                    .normalize(),
            (Vector3fc)
                matrix4f
                    .getScale(new Vector3f())
                    .lerp((Vector3fc) matrix4f2.getScale(new Vector3f()), n));
  }

  public static FirstPersonHandPose sampleBlendedHands(
      final WeaponAssets weaponAssets, final AnimationSnapshot animationSnapshot, final float n) {
    final FirstPersonHandPose sampleHandPose = sampleHandPose(weaponAssets, animationSnapshot);
    final PalmRigSettings palmRigSettings = weaponAssets.palmRigSettings();
    final Matrix4f rightWrist = sampleHandPose.rightWrist();
    final Vector3f palmPosition = palmRigSettings.palmPosition(rightWrist, true);
    final Matrix4f leftWrist = sampleHandPose.leftWrist();
    final Vector3f palmPosition2 = palmRigSettings.palmPosition(leftWrist, false);
    final Matrix4f mul =
        new Matrix4f()
            .translation((Vector3fc) palmPosition)
            .scale(n)
            .translate(-palmPosition.x, -palmPosition.y, -palmPosition.z)
            .mul((Matrix4fc) sampleHandPose.knife());
    final Vector3f add =
        new Vector3f((Vector3fc) palmPosition2)
            .sub((Vector3fc) palmPosition)
            .mul(n)
            .add((Vector3fc) palmPosition);
    final HandCollisionTracks handCollisionTracks = weaponAssets.handCollisionTracks();
    if (handCollisionTracks != HandCollisionTracks.handCollisionTracks) {
      palmPosition.add(
          (Vector3fc)
              mul.transformDirection(
                  handCollisionTracks.sampleOffset(
                      animationSnapshot, sampleHandPose, palmPosition)));
      add.add(
          (Vector3fc)
              mul.transformDirection(
                  handCollisionTracks.sampleHandOffset(
                      animationSnapshot, sampleHandPose, palmPosition2, false)));
    }
    final ArmMatrices solveArm =
        solveArm(
            rightWrist,
            sampleHandPose.rightForearm(),
            palmPosition,
            palmRigSettings.palmLength(true));
    final ArmMatrices solveArm2 =
        solveArm(leftWrist, sampleHandPose.leftForearm(), add, palmRigSettings.palmLength(false));
    return new FirstPersonHandPose(
        mul, solveArm.wrist(), solveArm2.wrist(), solveArm.forearm(), solveArm2.forearm());
  }

  public static List<RenderMesh> meshesForForm(final WeaponDefinition weapon, final String s) {
    return FirstPersonPoseSampler.meshByWeaponModelKey.computeIfAbsent(
        new WeaponModelKey(weapon, weapon.displayForm(s), RenderQuality.current()),
        weaponModelKey -> {
          final WeaponAssets weaponAssets =
              weaponModelKey.weapon().assetsForForm(weaponModelKey.form());
          return CpuMeshSkinner.skinAlternateMeshes(
              weaponAssets.primaryMesh(),
              weaponAssets.meshBoneMatrices(
                  weaponAssets.primaryMesh(), weaponAssets.sampleHandBones("idle", 0.0, true)));
        });
  }

  public static List<RenderMesh> defaultMeshes(final WeaponDefinition weaponDefinition) {
    return meshesForForm(weaponDefinition, weaponDefinition.defaultForm());
  }

  public static BonePose sampleWeaponBones(
      final WeaponAssets weaponAssets, final AnimationSnapshot animationSnapshot) {
    BonePose bonePose =
        sampleBonePose(weaponAssets, animationSnapshot.clip(), animationSnapshot.time());
    if (animationSnapshot.blendIn() < 1.0f && animationSnapshot.transition() != null) {
      final ClipTransition transition = animationSnapshot.transition();
      bonePose =
          weaponAssets.interpolatePose(
              (transition.sourceSnapshot() == null)
                  ? sampleBonePose(weaponAssets, transition.clip(), transition.time())
                  : sampleWeaponBones(weaponAssets, transition.sourceSnapshot()),
              bonePose,
              animationSnapshot.blendIn());
    }
    final String s = "finish_" + animationSnapshot.clip();
    final String s2 = weaponAssets.hasCameraClip(s) ? s : "idle";
    if (animationSnapshot.blendOut() < 1.0f) {
      bonePose =
          weaponAssets.interpolatePose(
              sampleBonePose(weaponAssets, s2, 0.0), bonePose, animationSnapshot.blendOut());
    }
    return (animationSnapshot.blendIn() < 1.0f || animationSnapshot.blendOut() < 1.0f)
        ? weaponAssets.sampleClipIntoPose(
            bonePose, animationSnapshot.clip(), animationSnapshot.time())
        : bonePose;
  }

  public static CameraPose sampleCamera(
      final WeaponAssets weaponAssets, final AnimationSnapshot animationSnapshot) {
    CameraPose cameraPose =
        (animationSnapshot.clip().equals("idle") && animationSnapshot.idleCamera() != null)
            ? animationSnapshot.idleCamera()
            : weaponAssets.sampleCamera(
                animationSnapshot.clip(),
                animationSnapshot.time(),
                animationSnapshot.clip().equals((Object) "idle"));
    if (animationSnapshot.blendIn() < 1.0f && animationSnapshot.transition() != null) {
      final ClipTransition transition = animationSnapshot.transition();
      cameraPose =
          ((transition.sourceSnapshot() == null)
                  ? weaponAssets.sampleCamera(
                      transition.clip(),
                      transition.time(),
                      transition.clip().equals((Object) "idle"))
                  : sampleCamera(weaponAssets, transition.sourceSnapshot()))
              .interpolate(cameraPose, animationSnapshot.blendIn());
    }
    if (animationSnapshot.blendOut() < 1.0f) {
      final String s = "finish_" + animationSnapshot.clip();
      final String s2 = weaponAssets.hasHandClip(s) ? s : "idle";
      cameraPose =
          ((animationSnapshot.idleCamera() == null)
                  ? weaponAssets.sampleCamera(s2, 0.0, true)
                  : animationSnapshot.idleCamera())
              .interpolate(cameraPose, animationSnapshot.blendOut());
    }
    return cameraPose;
  }

  public static WeaponRenderData sampleWeaponForForm(
      final WeaponDefinition weapon,
      final AnimationSnapshot animationSnapshot,
      final double n,
      final String s) {
    final WeaponAssets assetsForForm = weapon.assetsForForm(s);
    final List<RenderMesh> skinAlternateMeshes =
        CpuMeshSkinner.skinAlternateMeshes(
            assetsForForm.alternateMesh(),
            assetsForForm.meshBoneMatrices(
                assetsForForm.alternateMesh(),
                sampleWeaponBones(assetsForForm, animationSnapshot)));
    final FirstPersonHandPose sampleHandPose = sampleHandPose(weapon, s, animationSnapshot);
    return new WeaponRenderData(
        weapon,
        sampleHandPose,
        BladeGeometryCache.applyBladeGeometry(
            weapon, s, animationSnapshot, sampleHandPose, skinAlternateMeshes),
        weapon
            .materials()
            .sampleAnimation(
                weapon.clipAlias(s, animationSnapshot.clip()), animationSnapshot.time(), n),
        WeaponMeshSequence.forWeapon(weapon).sampleMeshes(weapon, s, animationSnapshot));
  }

  private FirstPersonPoseSampler() {}
}

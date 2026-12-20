//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.ModelJsonKeys;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ReflectiveSkeletonPoseSolver {
  private final ReflectiveSkeletonBone leftForearm;
  private final List<ReflectiveSkeletonBone> reflectiveSkeletonBones;
  private final ReflectiveSkeletonBone leftUpperArm;
  private final ReflectiveSkeletonBone rightHand;
  private final ReflectiveSkeletonBone rightUpperArm;
  private final ReflectiveSkeletonBone leftHand;
  private final float modelScale;
  private final ReflectiveSkeletonBone rightForearm;
  private final ReflectiveSkeletonBone rootBone;
  private final Method method;

  public ReflectiveSkeletonPoseSolver(final Object o, final ModelJsonKeys modelJsonKeys)
      throws ReflectiveOperationException {
    final Class<?> class1;
    final Class<?> clazz = class1 = o.getClass();
    this.method = ((Class<?>) clazz).getMethod((modelJsonKeys).poses(), (Class<?>[]) new Class[0]);
    final Object invoke =
        (((Class<?>) clazz).getMethod((modelJsonKeys).bones(), (Class<?>[]) new Class[0]))
            .invoke(o, new Object[0]);
    if (!(invoke instanceof Map)) {
      throw new IllegalArgumentException("Invalid model bone map");
    }
    final Map map = (Map) invoke;
    if ((map).isEmpty() || (map).size() > 4096) {
      throw new IllegalArgumentException("Invalid model skeleton size");
    }
    final IdentityHashMap identityHashMap = new IdentityHashMap();
    final HashMap hashMap = new HashMap();
    final Iterator iterator = ((map).values()).iterator();
    while ((iterator).hasNext()) {
      final Object next = (iterator).next();
      if (next == null) {
        throw new IllegalArgumentException("Invalid model bone");
      }
      final Class<?> class2;
      final Class<?> clazz2 = class2 = next.getClass();
      final Field declaredField = ((Class<?>) clazz2).getDeclaredField((modelJsonKeys).offset());
      (declaredField).setAccessible(true);
      final String s =
          (String)
              (((Class<?>) clazz2).getMethod((modelJsonKeys).name(), (Class<?>[]) new Class[0]))
                  .invoke(next, new Object[0]);
      final Vector3f div =
          (new Vector3f(
                  readFloat(next, (modelJsonKeys).pivotX()),
                  readFloat(next, (modelJsonKeys).pivotY()),
                  readFloat(next, (modelJsonKeys).pivotZ())))
              .div(16.0f);
      final Object invoke2 =
          (((Class<?>) clazz2).getMethod((modelJsonKeys).bindRotation(), (Class<?>[]) new Class[0]))
              .invoke(next, new Object[0]);
      if (invoke2 instanceof final Vector3f vector3f) {
        if ((vector3f).isFinite() && (div).isFinite()) {
          final ReflectiveSkeletonBone reflectiveSkeletonBone =
              new ReflectiveSkeletonBone(
                  (declaredField).getInt(next), s, div, new Vector3f((Vector3fc) vector3f));
          ((Map) identityHashMap).put(next, reflectiveSkeletonBone);
          ((Map) hashMap).put(normalizeBoneName(s), reflectiveSkeletonBone);
          continue;
        }
      }
      throw new IllegalArgumentException("Invalid model binding pose");
    }
    for (final Method method : ((Class<?>) clazz).getMethods()) {
      if ((method).getParameterCount() == 0) {
        if ((List.class).isAssignableFrom((method).getReturnType())) {
          final Object invoke3 = (method).invoke(o, new Object[0]);
          if (invoke3 instanceof final List list) {
            ReflectiveSkeletonBone reflectiveSkeletonBone2 = null;
            final Iterator iterator2 = (list).iterator();
            while ((iterator2).hasNext()) {
              final ReflectiveSkeletonBone reflectiveSkeletonBone3 =
                  (ReflectiveSkeletonBone) ((Map) identityHashMap).get((iterator2).next());
              if (reflectiveSkeletonBone3 == null) {
                break;
              }
              if (reflectiveSkeletonBone2 != null
                  && reflectiveSkeletonBone3 != reflectiveSkeletonBone2
                  && (reflectiveSkeletonBone3).reflectiveSkeletonBone == null) {
                (reflectiveSkeletonBone3).reflectiveSkeletonBone = reflectiveSkeletonBone2;
              }
              reflectiveSkeletonBone2 = reflectiveSkeletonBone3;
            }
          }
        }
      }
    }
    final ReflectiveSkeletonBone bone = findBone(hashMap, "allbody", "hips", "pelvis");
    final ReflectiveSkeletonBone bone2 = findBone(hashMap, "upperbody", "body", "chest");
    final ReflectiveSkeletonBone bone3 = findBone(hashMap, "allhead", "head");
    assignPlayerBone(bone, PlayerBone.HIPS);
    assignPlayerBone(bone2, PlayerBone.BODY);
    assignPlayerBone(bone3, PlayerBone.HEAD);
    this.rightUpperArm = findBone(hashMap, "rightarm", "rightupperarm");
    this.rightForearm = findBone(hashMap, "rightforearm", "rightlowerarm");
    this.leftUpperArm = findBone(hashMap, "leftarm", "leftupperarm");
    this.leftForearm = findBone(hashMap, "leftforearm", "leftlowerarm");
    assignPlayerBone(this.rightUpperArm, PlayerBone.RIGHT_ARM);
    assignPlayerBone(this.rightForearm, PlayerBone.RIGHT_FOREARM);
    assignPlayerBone(this.leftUpperArm, PlayerBone.LEFT_ARM);
    assignPlayerBone(this.leftForearm, PlayerBone.LEFT_FOREARM);
    final ReflectiveSkeletonBone bone4 = findBone(hashMap, "rightleg", "rightupleg", "rightthigh");
    final ReflectiveSkeletonBone bone5 = findBone(hashMap, "leftleg", "leftupleg", "leftthigh");
    final ReflectiveSkeletonBone bone6 =
        findBone(hashMap, "rightlowerleg", "rightshin", "rightcalf");
    final ReflectiveSkeletonBone bone7 = findBone(hashMap, "leftlowerleg", "leftshin", "leftcalf");
    assignPlayerBone(bone4, PlayerBone.RIGHT_LEG);
    assignPlayerBone(bone5, PlayerBone.LEFT_LEG);
    assignPlayerBone(bone6, PlayerBone.RIGHT_SHIN);
    assignPlayerBone(bone7, PlayerBone.LEFT_SHIN);
    linkBoneChain(bone4, findBone(hashMap, "leg"), bone);
    linkBoneChain(bone5, findBone(hashMap, "leg"), bone);
    linkBoneChain(bone6, bone4, bone);
    linkBoneChain(bone7, bone5, bone);
    final Iterator<String> iterator3 =
        (List.of("root", "mallbody", "upbody", "arm", "leg")).iterator();
    while ((iterator3).hasNext()) {
      assignPlayerBone(
          (ReflectiveSkeletonBone) ((Map) hashMap).get((iterator3).next()), PlayerBone.NEUTRAL);
    }
    this.rootBone = findBone(hashMap, "root", "mallbody");
    this.modelScale =
        ((bone == null || ((bone).bindPivot).y < 0.1f) ? 1.0f : (((bone).bindPivot).y / 0.75f));
    this.rightHand =
        inspectSkeleton(
            (((Class<?>) clazz).getMethod((modelJsonKeys).rightHand(), (Class<?>[]) new Class[0]))
                .invoke(o, new Object[0]),
            identityHashMap);
    this.leftHand =
        inspectSkeleton(
            (((Class<?>) clazz).getMethod((modelJsonKeys).leftHand(), (Class<?>[]) new Class[0]))
                .invoke(o, new Object[0]),
            identityHashMap);
    final ReflectiveSkeletonBone[] array = {
      bone,
      bone2,
      bone3,
      this.rightUpperArm,
      this.rightForearm,
      this.leftUpperArm,
      this.leftForearm,
      this.rightHand,
      this.leftHand,
      bone4,
      bone6,
      bone5,
      bone7
    };
    for (int length2 = array.length, j = 0; j < length2; ++j) {
      if (array[j] == null) {
        throw new IllegalArgumentException("Unsupported non-humanoid model skeleton");
      }
    }
    final Iterator<String> iterator4 = (List.of("righthand", "lefthand")).iterator();
    while ((iterator4).hasNext()) {
      assignPlayerBone(
          (ReflectiveSkeletonBone) ((Map) hashMap).get((iterator4).next()), PlayerBone.NEUTRAL);
    }
    assignPlayerBone(this.rightHand, PlayerBone.NEUTRAL);
    assignPlayerBone(this.leftHand, PlayerBone.NEUTRAL);
    alignChildBone(this.rightUpperArm, this.rightForearm);
    alignChildBone(this.leftUpperArm, this.leftForearm);
    alignChildBone(this.rightForearm, this.rightHand);
    alignChildBone(this.leftForearm, this.leftHand);
    alignChildBone(bone4, bone6);
    alignChildBone(bone5, bone7);
    alignChildBone(bone6, findBone(hashMap, "rightfoot"));
    alignChildBone(bone7, findBone(hashMap, "leftfoot"));
    this.reflectiveSkeletonBones =
        new ArrayList<ReflectiveSkeletonBone>(((Map) identityHashMap).values());
    final Iterator<ReflectiveSkeletonBone> iterator5 = (this.reflectiveSkeletonBones).iterator();
    while ((iterator5).hasNext()) {
      checkedPoseOffset((iterator5).next(), 0);
    }
    (this.reflectiveSkeletonBones)
        .sort(
            Comparator.comparingInt(
                reflectiveSkeletonBone4 -> (reflectiveSkeletonBone4).hierarchyDepth));
  }

  private static String normalizeBoneName(final String s) {
    return (((s).replace("_", "")).replace("-", "")).toLowerCase(Locale.ROOT);
  }

  private static Matrix4f boneMatrix(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final float[] array,
      final Map<ReflectiveSkeletonBone, Matrix4f> map) {
    final Matrix4f matrix4f = (map).get(reflectiveSkeletonBone);
    if (matrix4f != null) {
      return matrix4f;
    }
    final int poseArrayOffset = (reflectiveSkeletonBone).poseArrayOffset;
    final Matrix4f matrix4f2 =
        ((reflectiveSkeletonBone).reflectiveSkeletonBone == null)
            ? new Matrix4f()
            : new Matrix4f(
                (Matrix4fc)
                    boneMatrix((reflectiveSkeletonBone).reflectiveSkeletonBone, array, map));
    final Vector3f bindPivot = (reflectiveSkeletonBone).bindPivot;
    (((((matrix4f2)
                        .translate(
                            -array[poseArrayOffset + 3] / 16.0f,
                            array[poseArrayOffset + 4] / 16.0f,
                            array[poseArrayOffset + 5] / 16.0f))
                    .translate((Vector3fc) bindPivot))
                .rotateZYX(
                    array[poseArrayOffset + 2], array[poseArrayOffset + 1], array[poseArrayOffset]))
            .scale(
                array[poseArrayOffset + 6], array[poseArrayOffset + 7], array[poseArrayOffset + 8]))
        .translate(-(bindPivot).x, -(bindPivot).y, -(bindPivot).z);
    (map).put(reflectiveSkeletonBone, matrix4f2);
    return matrix4f2;
  }

  private static void alignChildBone(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final ReflectiveSkeletonBone reflectiveSkeletonBone2) {
    if (reflectiveSkeletonBone != null && reflectiveSkeletonBone2 != null) {
      final Vector3f sub =
          (new Vector3f((Vector3fc) (reflectiveSkeletonBone2).bindPivot))
              .sub((Vector3fc) (reflectiveSkeletonBone).bindPivot);
      if ((sub).lengthSquared() > 1.0E-6f) {
        ((reflectiveSkeletonBone).rotation)
            .rotationTo((Vector3fc) (sub).normalize(), (Vector3fc) new Vector3f(0.0f, -1.0f, 0.0f));
      }
    }
  }

  private static float readFloat(final Object obj, final String s)
      throws ReflectiveOperationException {
    return ((Number)
            (((Class<?>) obj.getClass()).getMethod(s, (Class<?>[]) new Class[0]))
                .invoke(obj, new Object[0]))
        .floatValue();
  }

  private static void solveTwoBoneChain(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final ReflectiveSkeletonBone reflectiveSkeletonBone2,
      final ReflectiveSkeletonBone reflectiveSkeletonBone3,
      final Vector3f vector3f,
      final float[] array,
      final Map<ReflectiveSkeletonBone, Matrix4f> map) {
    if (reflectiveSkeletonBone == null
        || reflectiveSkeletonBone2 == null
        || reflectiveSkeletonBone3 == null) {
      return;
    }
    final Matrix4f boneMatrix = boneMatrix(reflectiveSkeletonBone, array, map);
    final Matrix4f boneMatrix2 = boneMatrix(reflectiveSkeletonBone2, array, map);
    final Vector3f transformPosition =
        (boneMatrix)
            .transformPosition((Vector3fc) (reflectiveSkeletonBone).bindPivot, new Vector3f());
    final Vector3f transformPosition2 =
        (boneMatrix2)
            .transformPosition((Vector3fc) (reflectiveSkeletonBone2).bindPivot, new Vector3f());
    final Vector3f transformPosition3 =
        (boneMatrix(reflectiveSkeletonBone3, array, map))
            .transformPosition((Vector3fc) (reflectiveSkeletonBone3).bindPivot, new Vector3f());
    final float distance = (transformPosition).distance((Vector3fc) transformPosition2);
    final float distance2 = (transformPosition2).distance((Vector3fc) transformPosition3);
    final Vector3f sub = (new Vector3f((Vector3fc) vector3f)).sub((Vector3fc) transformPosition);
    final float length = (sub).length();
    if (length >= 1.0E-5f && distance >= 1.0E-5f && distance2 >= 1.0E-5f) {
      (sub).div(length);
      final float max =
          Math.max(
              Math.abs(distance - distance2) + 1.0E-5f,
              Math.min(length, distance + distance2 - 1.0E-5f));
      final float n = (distance * distance - distance2 * distance2 + max * max) / (2.0f * max);
      final float n2 = (float) Math.sqrt(Math.max(0.0f, distance * distance - n * n));
      final Vector3f sub2;
      final Vector3f vector3f2 =
          sub2 = (new Vector3f((Vector3fc) transformPosition2)).sub((Vector3fc) transformPosition);
      (vector3f2)
          .sub((Vector3fc) (new Vector3f((Vector3fc) sub)).mul((vector3f2).dot((Vector3fc) sub)));
      if ((vector3f2).lengthSquared() < 1.0E-6f) {
        (vector3f2)
            .set(
                (Math.abs((sub).x) < 0.8f) ? 1.0f : 0.0f,
                (Math.abs((sub).x) < 0.8f) ? 0.0f : 1.0f,
                0.0f);
        (vector3f2)
            .sub((Vector3fc) (new Vector3f((Vector3fc) sub)).mul((vector3f2).dot((Vector3fc) sub)));
      }
      final Vector3f add =
          ((new Vector3f((Vector3fc) transformPosition))
                  .add((Vector3fc) (new Vector3f((Vector3fc) sub)).mul(n)))
              .add((Vector3fc) ((vector3f2).normalize()).mul(n2));
      final Vector3f add2 =
          (new Vector3f((Vector3fc) transformPosition)).add((Vector3fc) (sub).mul(max));
      final Quaternionf mul =
          ((new Quaternionf())
                  .rotationTo(
                      (Vector3fc)
                          ((new Vector3f((Vector3fc) transformPosition2))
                                  .sub((Vector3fc) transformPosition))
                              .normalize(),
                      (Vector3fc)
                          ((new Vector3f((Vector3fc) add)).sub((Vector3fc) transformPosition))
                              .normalize()))
              .mul(
                  (Quaternionfc)
                      ((boneMatrix).getUnnormalizedRotation(new Quaternionf())).normalize());
      final Quaternionf mul2 =
          ((new Quaternionf())
                  .rotationTo(
                      (Vector3fc)
                          ((new Vector3f((Vector3fc) transformPosition3))
                                  .sub((Vector3fc) transformPosition2))
                              .normalize(),
                      (Vector3fc)
                          ((new Vector3f((Vector3fc) add2)).sub((Vector3fc) add)).normalize()))
              .mul(
                  (Quaternionfc)
                      ((boneMatrix2).getUnnormalizedRotation(new Quaternionf())).normalize());
      applyBoneRotation(reflectiveSkeletonBone, mul, array, map);
      applyBoneRotation(reflectiveSkeletonBone2, mul2, array, map);
    }
  }

  private static ReflectiveSkeletonBone findBone(
      final Map<String, ReflectiveSkeletonBone> map, final String... array) {
    for (final String s : array) {
      if ((map).containsKey(s)) {
        return (map).get(s);
      }
    }
    return null;
  }

  private static void assignPlayerBone(
      final ReflectiveSkeletonBone reflectiveSkeletonBone, final PlayerBone playerBone) {
    if (reflectiveSkeletonBone != null) {
      (reflectiveSkeletonBone).playerBone = playerBone;
    }
  }

  private static ReflectiveSkeletonBone inspectSkeleton(
      final Object o, final Map<Object, ReflectiveSkeletonBone> map) {
    if (o instanceof final List list) {
      if (!(list).isEmpty()) {
        return (map).get((list).get((list).size() - 1));
      }
    }
    return null;
  }

  private static Matrix4f relativeBoneMatrix(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final ReflectiveSkeletonBone reflectiveSkeletonBone2,
      final float[] array,
      final Map<ReflectiveSkeletonBone, Matrix4f> map) {
    if (reflectiveSkeletonBone == null) {
      return null;
    }
    final Matrix4f translate =
        (new Matrix4f((Matrix4fc) boneMatrix(reflectiveSkeletonBone, array, map)))
            .translate((Vector3fc) (reflectiveSkeletonBone).bindPivot);
    if (reflectiveSkeletonBone2 == null) {
      return translate;
    }
    return (new Matrix4f())
        .translationRotate(
            (Vector3fc) (translate).getTranslation(new Vector3f()),
            (Quaternionfc)
                ((((translate).getUnnormalizedRotation(new Quaternionf())).normalize())
                        .mul(
                            (Quaternionfc)
                                (new Quaternionf((Quaternionfc) (reflectiveSkeletonBone2).rotation))
                                    .invert()))
                    .mul((Quaternionfc) new Quaternionf(0.0f, 0.0f, 1.0f, 0.0f)));
  }

  private static int checkedPoseOffset(
      final ReflectiveSkeletonBone reflectiveSkeletonBone, final int n) {
    if (n > 128) {
      throw new IllegalArgumentException("Invalid model bone hierarchy");
    }
    return (reflectiveSkeletonBone).hierarchyDepth =
        (((reflectiveSkeletonBone).reflectiveSkeletonBone == null)
            ? 0
            : (checkedPoseOffset((reflectiveSkeletonBone).reflectiveSkeletonBone, n + 1) + 1));
  }

  private static void applyBoneRotation(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final Quaternionf quaternionf,
      final float[] array,
      final Map<ReflectiveSkeletonBone, Matrix4f> map) {
    final Vector3f eulerAnglesZYX =
        (((((((reflectiveSkeletonBone).reflectiveSkeletonBone == null)
                            ? new Quaternionf()
                            : ((boneMatrix(
                                        (reflectiveSkeletonBone).reflectiveSkeletonBone,
                                        array,
                                        map))
                                    .getUnnormalizedRotation(new Quaternionf()))
                                .normalize()))
                        .invert())
                    .mul((Quaternionfc) quaternionf))
                .normalize())
            .getEulerAnglesZYX(new Vector3f());
    array[(reflectiveSkeletonBone).poseArrayOffset] = (eulerAnglesZYX).x;
    array[(reflectiveSkeletonBone).poseArrayOffset + 1] = (eulerAnglesZYX).y;
    array[(reflectiveSkeletonBone).poseArrayOffset + 2] = (eulerAnglesZYX).z;
    (map).clear();
  }

  public PoseFrame solvePose(
      final Object obj, final PlayerPose playerPose, final Quaternionf quaternionf, final boolean b)
      throws ReflectiveOperationException {
    final Object invoke = (this.method).invoke(obj, new Object[0]);
    if (invoke instanceof final float[] array) {
      if (array.length == (this.reflectiveSkeletonBones).size() * 12) {
        if (array.length <= 49152) {
          final float[] array2 = array.clone();
          final IdentityHashMap identityHashMap = new IdentityHashMap();
          final Iterator<ReflectiveSkeletonBone> iterator =
              (this.reflectiveSkeletonBones).iterator();
          while ((iterator).hasNext()) {
            final ReflectiveSkeletonBone reflectiveSkeletonBone = (iterator).next();
            final int poseArrayOffset = (reflectiveSkeletonBone).poseArrayOffset;
            if (poseArrayOffset < 0
                || poseArrayOffset % 12 != 0
                || poseArrayOffset + 12 > array2.length) {
              throw new IllegalArgumentException("Invalid model pose offset");
            }
            if ((reflectiveSkeletonBone).playerBone == null) {
              continue;
            }
            final Quaternionf rotationForPlayerBone =
                rotationForPlayerBone((reflectiveSkeletonBone).playerBone, playerPose, quaternionf);
            if ((reflectiveSkeletonBone).playerBone == PlayerBone.NEUTRAL) {
              array2[poseArrayOffset] = ((reflectiveSkeletonBone).bindRotation).x;
              array2[poseArrayOffset + 1] = ((reflectiveSkeletonBone).bindRotation).y;
              array2[poseArrayOffset + 2] = ((reflectiveSkeletonBone).bindRotation).z;
            } else {
              final Quaternionf normalize;
              final Vector3f eulerAnglesZYX =
                  ((normalize =
                          ((((((reflectiveSkeletonBone).reflectiveSkeletonBone == null)
                                          ? new Quaternionf()
                                          : ((boneMatrix(
                                                      (reflectiveSkeletonBone)
                                                          .reflectiveSkeletonBone,
                                                      array2,
                                                      identityHashMap))
                                                  .getUnnormalizedRotation(new Quaternionf()))
                                              .normalize()))
                                      .invert())
                                  .mul(
                                      (Quaternionfc)
                                          (coordinateRotation(rotationForPlayerBone))
                                              .mul(
                                                  (Quaternionfc)
                                                      (reflectiveSkeletonBone).rotation)))
                              .normalize()))
                      .getEulerAnglesZYX(new Vector3f());
              array2[poseArrayOffset] = (eulerAnglesZYX).x;
              array2[poseArrayOffset + 1] = (eulerAnglesZYX).y;
              array2[poseArrayOffset + 2] = (eulerAnglesZYX).z;
            }
            final float[] array3 = array2;
            final int n = poseArrayOffset + 3;
            final float[] array4 = array2;
            final int n2 = poseArrayOffset + 4;
            final float[] array5 = array2;
            final int n3 = poseArrayOffset + 5;
            final float n4 = 0.0f;
            array5[n3] = n4;
            array3[n] = (array4[n2] = n4);
            final float[] array6 = array2;
            final int n5 = poseArrayOffset + 6;
            final float[] array7 = array2;
            final int n6 = poseArrayOffset + 7;
            final float[] array8 = array2;
            final int n7 = poseArrayOffset + 8;
            final float n8 = 1.0f;
            array8[n7] = n8;
            array6[n5] = (array7[n6] = n8);
            if (reflectiveSkeletonBone == this.rootBone) {
              final Vector3f translation = ((playerPose).hipsTransform()).translation();
              array2[poseArrayOffset + 3] = (translation).x * this.modelScale;
              array2[poseArrayOffset + 4] = (12.0f - (translation).y) * this.modelScale;
              array2[poseArrayOffset + 5] = (translation).z * this.modelScale;
            }
            ((Map) identityHashMap).remove(reflectiveSkeletonBone);
          }
          if (hasPoseOverrides(playerPose)) {
            final Matrix4f weaponMountTransform =
                (new PoseFrame(
                        array2,
                        relativeBoneMatrix(
                            this.rightHand, this.rightForearm, array2, identityHashMap),
                        relativeBoneMatrix(
                            this.leftHand, this.leftForearm, array2, identityHashMap)))
                    .weaponMountTransform(playerPose, b);
            if (weaponMountTransform != null) {
              final Vector3f transformPosition =
                  (((playerPose).limbTransform(b ? LimbBone.RIGHT_FOREARM : LimbBone.LEFT_FOREARM))
                          .toMatrix())
                      .transformPosition(0.0f, 0.375f, 0.0f, new Vector3f());
              (((playerPose).weaponTransform()).invert()).transformPosition(transformPosition);
              (weaponMountTransform).transformPosition(transformPosition);
              solveTwoBoneChain(
                  b ? this.rightUpperArm : this.leftUpperArm,
                  b ? this.rightForearm : this.leftForearm,
                  b ? this.rightHand : this.leftHand,
                  transformPosition,
                  array2,
                  identityHashMap);
            }
          }
          return new PoseFrame(
              array2,
              relativeBoneMatrix(this.rightHand, this.rightForearm, array2, identityHashMap),
              relativeBoneMatrix(this.leftHand, this.leftForearm, array2, identityHashMap));
        }
      }
    }
    throw new IllegalArgumentException("Invalid model pose size");
  }

  private static boolean hasPoseOverrides(final PlayerPose playerPose) {
    final String s =
        ((playerPose).clipName()).startsWith("prone_")
            ? ((playerPose).clipName()).substring(6)
            : (playerPose).clipName();
    if (((playerPose).weaponId()).equals("w15")) {
      return true;
    }
    if (((playerPose).weaponId()).equals("w06") && ((playerPose).formId()).equals("sheathed")) {
      if ((s).equals("equip")) {
        return true;
      }
      if ((s).equals("attack1")) {
        return true;
      }
    }
    return false;
  }

  private static void linkBoneChain(
      final ReflectiveSkeletonBone reflectiveSkeletonBone,
      final ReflectiveSkeletonBone reflectiveSkeletonBone2,
      final ReflectiveSkeletonBone reflectiveSkeletonBone3) {
    if (reflectiveSkeletonBone != null && (reflectiveSkeletonBone).reflectiveSkeletonBone == null) {
      (reflectiveSkeletonBone).reflectiveSkeletonBone =
          ((reflectiveSkeletonBone2 != null) ? reflectiveSkeletonBone2 : reflectiveSkeletonBone3);
    }
  }

  private static Quaternionf coordinateRotation(final Quaternionf quaternionf) {
    return (new Quaternionf(-(quaternionf).x, -(quaternionf).y, (quaternionf).z, (quaternionf).w))
        .normalize();
  }

  private static Quaternionf rotationForPlayerBone(
      final PlayerBone playerBone, final PlayerPose playerPose, final Quaternionf quaternionf) {
    return switch ((playerBone).ordinal()) {
      case 0 -> new Quaternionf();
      case 3 -> new Quaternionf((Quaternionfc) quaternionf);
      case 11 -> ((playerPose).limbTransform(LimbBone.LEFT_SHIN)).rotation();
      case 7 -> ((playerPose).limbTransform(LimbBone.LEFT_FOREARM)).rotation();
      case 2 -> ((playerPose).bodyTransform()).rotation();
      case 6 -> ((playerPose).limbTransform(LimbBone.LEFT_UPPER_ARM)).rotation();
      case 10 -> ((playerPose).limbTransform(LimbBone.LEFT_THIGH)).rotation();
      case 1 -> ((playerPose).hipsTransform()).rotation();
      case 5 -> ((playerPose).limbTransform(LimbBone.RIGHT_FOREARM)).rotation();
      case 4 -> ((playerPose).limbTransform(LimbBone.RIGHT_UPPER_ARM)).rotation();
      case 8 -> ((playerPose).limbTransform(LimbBone.RIGHT_THIGH)).rotation();
      default -> throw new MatchException(null, null);
      case 9 -> ((playerPose).limbTransform(LimbBone.RIGHT_SHIN)).rotation();
    };
  }
}

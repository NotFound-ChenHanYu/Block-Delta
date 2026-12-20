//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.AnimationSnapshot;
import blockdelta.client.animation.ClipTiming;
import blockdelta.client.animation.FirstPersonHandPose;
import blockdelta.client.animation.FirstPersonPoseSampler;
import blockdelta.client.animation.SkeletonMeshData;
import blockdelta.client.animation.SkinnedBladeSegment;
import blockdelta.client.animation.SkinnedPoint;
import blockdelta.client.animation.WeaponAssets;
import blockdelta.client.render.MaterialHistory;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.weapon.WeaponDefinition;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class BladeGeometryCache {
  private static final Map<SkeletonMeshData, SkinnedBladeSegment>
      skinnedBladeSegmentBySkeletonMeshData;
  private static final MaterialHistory materialHistory;
  private static final Map<WeaponDefinition, MaterialHistory> materialHistoryByWeaponDefinition;

  private static SkinnedPoint skinnedPoint(
      final float[] array, final int[] array2, final float[] array3, final int n) {
    return new SkinnedPoint(
        new Vector3f(array[n * 3], array[n * 3 + 1], array[n * 3 + 2]),
        Arrays.copyOfRange(array2, n * 4, n * 4 + 4),
        Arrays.copyOfRange(array3, n * 4, n * 4 + 4));
  }

  private static SkinnedBladeSegment bladeSegment(
      final SkeletonMeshData skeletonMeshData, final String s) {
    final SkinnedMesh skinnedMesh =
        skeletonMeshData.alternateMeshes().stream()
            .filter(mesh -> mesh.material().equals(s))
            .findFirst()
            .orElseThrow();
    final float[] positions = (skinnedMesh).positions();
    final float[] array = {
      Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY
    };
    final float[] array2 = {
      Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY
    };
    for (int i = 0; i < positions.length; ++i) {
      final int n = i % 3;
      array[n] = Math.min(array[n], positions[i]);
      array2[n] = Math.max(array2[n], positions[i]);
    }
    int n2 = 0;
    for (int j = 1; j < 3; ++j) {
      if (array2[j] - array[j] > array2[n2] - array[n2]) {
        n2 = j;
      }
    }
    int n3 = 0;
    int n4 = 0;
    for (int k = 1; k < positions.length / 3; ++k) {
      if (positions[k * 3 + n2] < positions[n3 * 3 + n2]) {
        n3 = k;
      }
      if (positions[k * 3 + n2] > positions[n4 * 3 + n2]) {
        n4 = k;
      }
    }
    final int[] joints = (skinnedMesh).joints();
    final float[] weights = (skinnedMesh).weights();
    return new SkinnedBladeSegment(
        skinnedPoint(positions, joints, weights, n4), skinnedPoint(positions, joints, weights, n3));
  }

  private static MaterialHistory materialHistory(final WeaponDefinition weaponDefinition) {
    final JsonObject json;
    final JsonObject jsonObject = json = ((weaponDefinition).materials()).toJson();
    if (!(jsonObject).has("slashTrail")) {
      return BladeGeometryCache.materialHistory;
    }
    final JsonObject asJsonObject;
    final JsonObject jsonObject2 = asJsonObject = (jsonObject).getAsJsonObject("slashTrail");
    final String asString = ((jsonObject2).get("material")).getAsString();
    ((weaponDefinition).materials()).material(asString);
    final double asDouble = ((jsonObject2).get("historySeconds")).getAsDouble();
    if (Double.isFinite(asDouble) && asDouble > 0.0 && asDouble <= 0.25) {
      final HashMap hashMap = new HashMap();
      final Iterator iterator =
          ((Set) ((jsonObject2).getAsJsonObject("starts")).entrySet()).iterator();
      while ((iterator).hasNext()) {
        final Map.Entry entry = (Map.Entry) (iterator).next();
        final double asDouble2 = ((JsonElement) (entry).getValue()).getAsDouble();
        if (!Double.isFinite(asDouble2) || asDouble2 < 0.0) {
          throw new IllegalArgumentException("无效挥砍拖尾起点");
        }
        ((Map) hashMap).put((entry).getKey(), Double.valueOf(asDouble2));
      }
      return new MaterialHistory(
          asString,
          ((jsonObject2).get("bladeMaterial")).getAsString(),
          asDouble,
          Map.copyOf((Map) hashMap));
    }
    throw new IllegalArgumentException("无效挥砍拖尾长度");
  }

  private static void setPosition(final Vector3f vector3f, final float[] array, final int n) {
    array[n] = (vector3f).x;
    array[n + 1] = (vector3f).y;
    array[n + 2] = (vector3f).z;
  }

  private BladeGeometryCache() {}

  static {
    materialHistoryByWeaponDefinition = new ConcurrentHashMap<WeaponDefinition, MaterialHistory>();
    skinnedBladeSegmentBySkeletonMeshData =
        new ConcurrentHashMap<SkeletonMeshData, SkinnedBladeSegment>();
    materialHistory = new MaterialHistory("", "", 0.0, Map.of());
  }

  public static List<RenderMesh> applyBladeGeometry(
      final WeaponDefinition key,
      final String s,
      final AnimationSnapshot animationSnapshot,
      final FirstPersonHandPose firstPersonHandPose,
      final List<RenderMesh> c) {
    final int level = (RenderQuality.current()).level();
    if (level == 0 || !animationSnapshot.clip().startsWith("attack")) {
      return c;
    }
    final MaterialHistory materialHistory =
        BladeGeometryCache.materialHistoryByWeaponDefinition.computeIfAbsent(
            key, BladeGeometryCache::materialHistory);
    if (materialHistory == BladeGeometryCache.materialHistory) {
      return c;
    }
    final int int1 = Integer.parseInt(((animationSnapshot).clip()).substring(6));
    final ClipTiming clipTiming =
        ((key).animationForForm(s)).clips().get((animationSnapshot).clip());
    final double doubleValue =
        materialHistory
            .starts()
            .getOrDefault(key.clipAlias(s, animationSnapshot.clip()), Double.POSITIVE_INFINITY);
    final double min =
        Math.min(
            (((key).gameplayForForm(s)).attack(int1)).totalTime(), (clipTiming).restartStart());
    final double time = (animationSnapshot).time();
    if (time <= doubleValue + 0.001 || time >= min) {
      return c;
    }
    final WeaponAssets assetsForForm = (key).assetsForForm(s);
    final SkinnedBladeSegment skinnedBladeSegment =
        BladeGeometryCache.skinnedBladeSegmentBySkeletonMeshData.computeIfAbsent(
            (assetsForForm).alternateMesh(),
            skeletonMeshData -> bladeSegment(skeletonMeshData, (materialHistory).bladeMaterial()));
    final double max = Math.max(doubleValue, time - (materialHistory).history());
    final int max2 = Math.max(1, Math.min(level, (int) Math.ceil((time - max) * 75.0)));
    final Vector3f[] array = new Vector3f[max2 + 1];
    final Vector3f[] array2 = new Vector3f[max2 + 1];
    final Matrix4f invert = ((firstPersonHandPose).knife()).invert();
    final float[] array3 = new float[(max2 + 1) * 6];
    final float[] array4 = new float[array3.length];
    final float[] array5 = new float[(max2 + 1) * 4];
    final int[] array6 = new int[max2 * 6];
    final float b =
        (float) Math.min(1.0, Math.min((time - doubleValue) / 0.02, (min - time) / 0.04));
    for (int i = 0; i <= max2; ++i) {
      final double time2 = time - (time - max) * i / max2;
      final AnimationSnapshot animationSnapshot2 =
          new AnimationSnapshot(
              (animationSnapshot).clip(),
              time2,
              (animationSnapshot).serial(),
              (animationSnapshot).transition(),
              ((clipTiming).blendIn() == 0.0)
                  ? 1.0f
                  : ((float) Math.min(1.0, time2 / (clipTiming).blendIn())),
              1.0f,
              (animationSnapshot).idlePose(),
              (animationSnapshot).idleCamera());
      final Matrix4f mul =
          (new Matrix4f((Matrix4fc) invert))
              .mul(
                  (Matrix4fc)
                      (FirstPersonPoseSampler.sampleHandPose(key, s, animationSnapshot2)).knife());
      final Matrix4f[] meshBoneMatrices =
          (assetsForForm)
              .meshBoneMatrices(
                  (assetsForForm).alternateMesh(),
                  FirstPersonPoseSampler.sampleWeaponBones(assetsForForm, animationSnapshot2));
      array[i] = (mul).transformPosition(((skinnedBladeSegment).base()).skin(meshBoneMatrices));
      array2[i] = (mul).transformPosition(((skinnedBladeSegment).tip()).skin(meshBoneMatrices));
      setPosition(array[i], array3, i * 6);
      setPosition(array2[i], array3, i * 6 + 3);
      final float max3 =
          Math.max(
              0.00390625f,
              Math.min(
                  0.99609375f,
                  1.0f
                      - (1.0f - (float) Math.min(1.0, (time - time2) / (materialHistory).history()))
                          * Math.max(0.0f, b)));
      array5[i * 4] = max3;
      array5[i * 4 + 1] = 0.0f;
      array5[i * 4 + 2] = max3;
      array5[i * 4 + 3] = 1.0f;
    }
    if ((array2[0]).distanceSquared((Vector3fc) array2[max2])
            + (array[0]).distanceSquared((Vector3fc) array[max2])
        < 1.0E-6f) {
      return c;
    }
    for (int j = 0; j <= max2; ++j) {
      final Vector3f cross =
          ((new Vector3f((Vector3fc) array2[j])).sub((Vector3fc) array[j]))
              .cross(
                  (Vector3fc)
                      (new Vector3f((Vector3fc) array[(j == max2) ? (j - 1) : (j + 1)]))
                          .sub((Vector3fc) array[j]));
      if ((cross).lengthSquared() < 1.0E-12f) {
        (cross).set(0.0f, 0.0f, 1.0f);
      } else {
        (cross).normalize();
      }
      setPosition(cross, array4, j * 6);
      setPosition(cross, array4, j * 6 + 3);
      if (j < max2) {
        final int n = j * 2;
        final int n2 = j * 6;
        array6[n2 + 1] = (array6[n2] = n) + 1;
        array6[n2 + 2] = n + 3;
        array6[n2 + 4] = (array6[n2 + 3] = n) + 3;
        array6[n2 + 5] = n + 2;
      }
    }
    final ArrayList<RenderMesh> list = new ArrayList<RenderMesh>(c);
    list.add(new RenderMesh((materialHistory).material(), array3, array4, array5, array6));
    return List.copyOf(list);
  }
}

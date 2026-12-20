//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.CpuMeshSkinner;
import blockdelta.client.model.MeshSkinningContext;
import blockdelta.client.model.RenderMesh;
import blockdelta.client.model.SkinnedMesh;
import blockdelta.client.render.PropRenderSettings;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class PropPoseSampler {
  private static final Map<WeaponDefinition, Map<String, PropRenderSettings>>
      propRenderSettingsByWeaponDefinition;

  private static Map<String, PropRenderSettings> propSettings(final WeaponDefinition key) {
    return (PropPoseSampler.propRenderSettingsByWeaponDefinition)
        .computeIfAbsent(key, PropPoseSampler::loadPropSettings);
  }

  public static PropPoseSnapshot sampleProps(final PlayerPose playerPose) {
    final WeaponDefinition weaponDefinition =
        WeaponRegistry.weapons.stream()
            .filter(definition -> definition.weaponId().equals(playerPose.weaponId()))
            .findFirst()
            .orElse(null);
    if (weaponDefinition != null && !(propSettings(weaponDefinition)).isEmpty()) {
      final WeaponAssets assetsForForm = (weaponDefinition).assetsForForm((playerPose).formId());
      final BonePose sampleHandBones =
          (assetsForForm)
              .sampleHandBones(
                  (playerPose).clipName(), (playerPose).elapsedSeconds(), !hasProps(playerPose));
      return new PropPoseSnapshot(
          mountedPropPoses(weaponDefinition, assetsForForm, sampleHandBones, playerPose),
          mountedPropPoses(
              weaponDefinition, assetsForForm, sampleHandBones, (playerPose).mirrored()));
    }
    return null;
  }

  private PropPoseSampler() {}

  private static boolean hasProps(final PlayerPose playerPose) {
    String s = (playerPose).clipName();
    if ((s).startsWith("prone_")) {
      s = (s).substring(6);
    }
    return (s).startsWith("attack") || (s).startsWith("equip") || (s).startsWith("inspect");
  }

  private static MountedBonePose mountProp(
      final PropRenderSettings propRenderSettings,
      final WeaponAssets weaponAssets,
      final BonePose bones,
      final BonePose bonePose,
      final PlayerPose playerPose) {
    final boolean b = ((playerPose).weaponTransform()).determinant3x3() < 0.0f;
    final Vector3f scale = ((playerPose).weaponTransform()).getScale(new Vector3f());
    final Vector3f scale2 =
        ((bones).boneMatrix((propRenderSettings).bone())).getScale(new Vector3f());
    final float n = (b && (propRenderSettings).mirrorWithHand()) ? -1.0f : 1.0f;
    final Matrix4f matrix = ((playerPose).hipsTransform()).toMatrix();
    if ((propRenderSettings).upright()) {
      final Vector3f transformDirection =
          (matrix).transformDirection(new Vector3f(1.0f, 0.0f, 0.0f));
      ((matrix).translation((Vector3fc) (matrix).getTranslation(new Vector3f())))
          .rotateY((float) Math.atan2(-(transformDirection).z, (transformDirection).x));
    }
    ((((matrix)
                    .translate(
                        ((propRenderSettings).offset()).x * n,
                        ((propRenderSettings).offset()).y,
                        ((propRenderSettings).offset()).z))
                .rotateXYZ(
                    ((propRenderSettings).rotation()).x,
                    ((propRenderSettings).rotation()).y * n,
                    ((propRenderSettings).rotation()).z * n))
            .scale((scale).x * n, (scale).y, (scale).z))
        .scale((propRenderSettings).scale());
    if ((propRenderSettings).preserveBoneScale()) {
      (matrix).scale((Vector3fc) scale2);
    }
    (matrix).translate((Vector3fc) (propRenderSettings).origin());
    if ((propRenderSettings).groundClearance() > 0.0f) {
      final Vector3f vector3f = new Vector3f();
      float max = Float.NEGATIVE_INFINITY;
      final Iterator<Vector3f> iterator = ((propRenderSettings).bounds()).iterator();
      while ((iterator).hasNext()) {
        max =
            Math.max(max, ((matrix).transformPosition((Vector3fc) (iterator).next(), vector3f)).y);
      }
      final float n2 = max - (1.5f - (propRenderSettings).groundClearance());
      if (n2 > 0.0f) {
        (matrix).m31((matrix).m31() - n2);
      }
    }
    if (b && !(propRenderSettings).mirrorWithHand()) {
      (matrix).scale(-1.0f, 1.0f, 1.0f);
    }
    if (!((propRenderSettings).handForm()).equals((playerPose).formId())
        || !((propRenderSettings).handClips()).contains((playerPose).clipName())
        || !(weaponAssets).isThirdPersonClip((playerPose).clipName())) {
      return new MountedBonePose(matrix, bonePose);
    }
    final float min = Math.min((scale2).x, Math.min((scale2).y, (scale2).z));
    if (min < 0.001f) {
      return new MountedBonePose(matrix, bonePose);
    }
    final float max2 = Math.max(0.0f, Math.min(1.0f, (min - 0.001f) / 0.099f));
    if (max2 >= 1.0f) {
      return new MountedBonePose((playerPose).weaponTransform(), bones);
    }
    final float n3 = max2 * max2 * (3.0f - 2.0f * max2);
    return new MountedBonePose(
        interpolateMatrix(matrix, (playerPose).weaponTransform(), n3),
        (weaponAssets).blendPose(bonePose, bones, n3));
  }

  private static Map<String, MountedBonePose> mountedPropPoses(
      final WeaponDefinition weaponDefinition,
      final WeaponAssets weaponAssets,
      final BonePose bonePose,
      final PlayerPose playerPose) {
    final Map<String, PropRenderSettings> propSettings = propSettings(weaponDefinition);
    final HashMap hashMap = new HashMap();
    final BonePose bindPose = (weaponAssets).bindPose();
    final HashMap hashMap2 = new HashMap();
    final Iterator<SkinnedMesh> iterator =
        (((weaponAssets).primaryMesh()).alternateMeshes()).iterator();
    while ((iterator).hasNext()) {
      final SkinnedMesh skinnedMesh = (iterator).next();
      if (((Map) hashMap).containsKey((skinnedMesh).material())) {
        continue;
      }
      PropRenderSettings propRenderSettings = (propSettings).get((skinnedMesh).material());
      if (propRenderSettings == null && !hasProps(playerPose)) {
        final Iterator<PropRenderSettings> iterator2 = ((propSettings).values()).iterator();
        while ((iterator2).hasNext()) {
          final PropRenderSettings propRenderSettings2 = (iterator2).next();
          if (((propRenderSettings2).storedForm()).equals((playerPose).formId())
              && ((propRenderSettings2).storedMaterials()).contains((skinnedMesh).material())) {
            propRenderSettings = propRenderSettings2;
            break;
          }
        }
      }
      Matrix4f matrix4f;
      BonePose bones;
      if (propRenderSettings == null) {
        matrix4f = (playerPose).weaponTransform();
        bones = bonePose;
      } else {
        MountedBonePose mountProp = (MountedBonePose) ((Map) hashMap2).get(propRenderSettings);
        if (mountProp == null) {
          mountProp = mountProp(propRenderSettings, weaponAssets, bonePose, bindPose, playerPose);
          ((Map) hashMap2).put(propRenderSettings, mountProp);
        }
        matrix4f = (mountProp).mount();
        bones = (mountProp).bones();
      }
      final PoseTransition poseTransition = (playerPose).poseTransition();
      final MountedBonePose mountedBonePose =
          (poseTransition != null && (poseTransition).snapshot() != null)
              ? ((((poseTransition).snapshot()).propPoses).get((skinnedMesh).material()))
              : null;
      if (mountedBonePose != null) {
        matrix4f =
            interpolateMatrix((mountedBonePose).mount(), matrix4f, (poseTransition).progress());
        bones =
            (weaponAssets).blendPose((mountedBonePose).bones(), bones, (poseTransition).progress());
      }
      ((Map) hashMap)
          .put(
              (skinnedMesh).material(),
              new MountedBonePose(new Matrix4f((Matrix4fc) matrix4f), bones));
    }
    return (Map<String, MountedBonePose>) Map.copyOf((Map<?, ?>) (Map) hashMap);
  }

  private static Vector3f parseVector(final JsonArray jsonArray) {
    if ((jsonArray).size() != 3) {
      throw new IllegalArgumentException("挂件变换需要三个分量");
    }
    final Vector3f vector3f =
        new Vector3f(
            ((jsonArray).get(0)).getAsFloat(),
            ((jsonArray).get(1)).getAsFloat(),
            ((jsonArray).get(2)).getAsFloat());
    if (!(vector3f).isFinite()) {
      throw new IllegalArgumentException("无效世界挂件变换");
    }
    return vector3f;
  }

  public static List<RenderMesh> applyPropMeshes(
      final WeaponDefinition weaponDefinition,
      final WeaponAssets weaponAssets,
      final BonePose bonePose,
      final PlayerPose playerPose,
      final List<RenderMesh> list) {
    return (propSettings(weaponDefinition)).isEmpty()
        ? list
        : propMeshes(weaponDefinition, weaponAssets, bonePose, playerPose);
  }

  private static Matrix4f interpolateMatrix(
      final Matrix4f matrix4f, final Matrix4f matrix4f2, final float n) {
    final boolean b = (matrix4f).determinant3x3() < 0.0f;
    final Matrix4f matrix4f3 = new Matrix4f((Matrix4fc) matrix4f);
    final Matrix4f matrix4f4 = new Matrix4f((Matrix4fc) matrix4f2);
    if (b) {
      (matrix4f3).scale(-1.0f, 1.0f, 1.0f);
      (matrix4f4).scale(-1.0f, 1.0f, 1.0f);
    }
    final Matrix4f translationRotateScale =
        (new Matrix4f())
            .translationRotateScale(
                (Vector3fc)
                    ((matrix4f3).getTranslation(new Vector3f()))
                        .lerp((Vector3fc) (matrix4f4).getTranslation(new Vector3f()), n),
                (Quaternionfc)
                    (((matrix4f3).getUnnormalizedRotation(new Quaternionf())).normalize())
                        .slerp(
                            (Quaternionfc)
                                ((matrix4f4).getUnnormalizedRotation(new Quaternionf()))
                                    .normalize(),
                            n),
                (Vector3fc)
                    ((matrix4f3).getScale(new Vector3f()))
                        .lerp((Vector3fc) (matrix4f4).getScale(new Vector3f()), n));
    return b ? (translationRotateScale).scale(-1.0f, 1.0f, 1.0f) : translationRotateScale;
  }

  private static Map<String, PropRenderSettings> loadPropSettings(
      final WeaponDefinition weaponDefinition) {
    final JsonObject json;
    final JsonObject jsonObject = json = ((weaponDefinition).materials()).toJson();
    if (!(jsonObject).has("worldAttachments")) {
      return Map.of();
    }
    final HashMap hashMap = new HashMap();
    final Iterator iterator =
        ((Set) ((jsonObject).getAsJsonObject("worldAttachments")).entrySet()).iterator();
    while ((iterator).hasNext()) {
      final Map.Entry entry = (Map.Entry) (iterator).next();
      final JsonObject asJsonObject;
      final JsonObject jsonObject2 =
          asJsonObject = ((JsonElement) (entry).getValue()).getAsJsonObject();
      if (!(((jsonObject2).get("anchor")).getAsString()).equals("hips")) {
        throw new IllegalArgumentException("不支持的世界挂点");
      }
      ((weaponDefinition).materials()).material((String) (entry).getKey());
      final HashSet<String> set = new HashSet<String>();
      if ((jsonObject2).has("storedMaterials")) {
        final Iterator iterator2 = ((jsonObject2).getAsJsonArray("storedMaterials")).iterator();
        while ((iterator2).hasNext()) {
          final String asString = ((JsonElement) (iterator2).next()).getAsString();
          ((weaponDefinition).materials()).material(asString);
          ((Set<String>) set).add(asString);
        }
      }
      final String storedForm =
          (jsonObject2).has("storedForm") ? ((jsonObject2).get("storedForm")).getAsString() : "";
      if (!(storedForm).isEmpty() && !((weaponDefinition).forms()).contains(storedForm)) {
        throw new IllegalArgumentException("未知收纳形态");
      }
      final float n = (jsonObject2).has("scale") ? ((jsonObject2).get("scale")).getAsFloat() : 1.0f;
      if (!Float.isFinite(n) || n <= 0.0f) {
        throw new IllegalArgumentException("世界挂件比例无效");
      }
      final float n2 =
          (jsonObject2).has("groundClearance")
              ? ((jsonObject2).get("groundClearance")).getAsFloat()
              : 0.0f;
      if (!Float.isFinite(n2) || n2 < 0.0f || n2 >= 1.5f) {
        throw new IllegalArgumentException("世界挂件地面间隙无效");
      }
      final String handForm =
          (jsonObject2).has("handForm") ? ((jsonObject2).get("handForm")).getAsString() : "";
      if (!(handForm).isEmpty() && !((weaponDefinition).forms()).contains(handForm)) {
        throw new IllegalArgumentException("未知手持挂件形态");
      }
      final HashSet<String> set2 = new HashSet<String>();
      if ((jsonObject2).has("handClips")) {
        final Iterator iterator3 = ((jsonObject2).getAsJsonArray("handClips")).iterator();
        while ((iterator3).hasNext()) {
          final String asString2;
          final String s = asString2 = ((JsonElement) (iterator3).next()).getAsString();
          if (!(s).matches("[a-z0-9_]{1,32}")) {
            throw new IllegalArgumentException("无效手持挂件动作");
          }
          ((Set<String>) set2).add(s);
        }
      }
      final WeaponAssets assetsForForm =
          (weaponDefinition)
              .assetsForForm((handForm).isEmpty() ? (weaponDefinition).defaultForm() : handForm);
      final String asString3 = ((jsonObject2).get("bone")).getAsString();
      int bone = -1;
      for (int i = 0; i < ((assetsForForm).primaryMesh()).boneCount(); ++i) {
        if ((((assetsForForm).primaryMesh()).boneName(i)).equals(asString3)) {
          bone = i;
        }
      }
      if (bone < 0) {
        throw new IllegalArgumentException("缺少世界挂件骨骼：" + asString3);
      }
      final Vector3f vector3f = new Vector3f(Float.POSITIVE_INFINITY);
      final Vector3f vector3f2 = new Vector3f(Float.NEGATIVE_INFINITY);
      final Iterator<SkinnedMesh> iterator4 =
          (((assetsForForm).primaryMesh()).alternateMeshes()).iterator();
      while ((iterator4).hasNext()) {
        final SkinnedMesh skinnedMesh = (iterator4).next();
        if (!((skinnedMesh).material()).equals((entry).getKey())) {
          continue;
        }
        final float[] positions = (skinnedMesh).positions();
        for (int j = 0; j < positions.length; j += 3) {
          final Vector3f vector3f3 = new Vector3f(positions[j], positions[j + 1], positions[j + 2]);
          (vector3f).min((Vector3fc) vector3f3);
          (vector3f2).max((Vector3fc) vector3f3);
        }
      }
      final ArrayList<Vector3f> list = new ArrayList<Vector3f>();
      for (int k = 0; k < 8; ++k) {
        ((List<Vector3f>) list)
            .add(
                new Vector3f(
                    ((k & 0x1) == 0x0) ? (vector3f).x : (vector3f2).x,
                    ((k & 0x2) == 0x0) ? (vector3f).y : (vector3f2).y,
                    ((k & 0x4) == 0x0) ? (vector3f).z : (vector3f2).z));
      }
      ((Map) hashMap)
          .put(
              (entry).getKey(),
              new PropRenderSettings(
                  bone,
                  parseVector((jsonObject2).getAsJsonArray("offset")),
                  (parseVector((jsonObject2).getAsJsonArray("rotationDegrees"))).mul(0.017453292f),
                  parseVector((jsonObject2).getAsJsonArray("origin")),
                  !(jsonObject2).has("preserveBoneScale")
                      || ((jsonObject2).get("preserveBoneScale")).getAsBoolean(),
                  n,
                  storedForm,
                  Set.copyOf((Collection<? extends String>) (Collection) set),
                  !(jsonObject2).has("mirrorWithHand")
                      || ((jsonObject2).get("mirrorWithHand")).getAsBoolean(),
                  (jsonObject2).has("upright") && ((jsonObject2).get("upright")).getAsBoolean(),
                  n2,
                  handForm,
                  Set.copyOf((Collection<? extends String>) (Collection) set2),
                  (List<Vector3f>) List.copyOf((Collection<?>) (Collection) list)));
    }
    return (Map<String, PropRenderSettings>) Map.copyOf((Map<?, ?>) (Map) hashMap);
  }

  public static List<RenderMesh> propMeshes(
      final WeaponDefinition weaponDefinition,
      final WeaponAssets weaponAssets,
      final BonePose bonePose,
      final PlayerPose playerPose) {
    if ((propSettings(weaponDefinition)).isEmpty()) {
      return CpuMeshSkinner.skinAlternateMeshes(
          (weaponAssets).primaryMesh(),
          (weaponAssets).meshBoneMatrices((weaponAssets).primaryMesh(), bonePose));
    }
    final Map<String, MountedBonePose> mountedPropPoses =
        mountedPropPoses(weaponDefinition, weaponAssets, bonePose, playerPose);
    final Matrix4f invert = ((playerPose).weaponTransform()).invert();
    final ArrayList list = new ArrayList();
    final HashMap hashMap = new HashMap();
    final Iterator<SkinnedMesh> iterator = (((weaponAssets).primaryMesh()).meshes()).iterator();
    while ((iterator).hasNext()) {
      final SkinnedMesh skinnedMesh = (iterator).next();
      MeshSkinningContext skinningContext =
          (MeshSkinningContext) ((Map) hashMap).get((skinnedMesh).material());
      if (skinningContext == null) {
        final MountedBonePose mountedBonePose = (mountedPropPoses).get((skinnedMesh).material());
        final Matrix4f[] meshBoneMatrices =
            (weaponAssets)
                .meshBoneMatrices((weaponAssets).primaryMesh(), (mountedBonePose).bones());
        final Matrix4f mul =
            (new Matrix4f((Matrix4fc) invert)).mul((Matrix4fc) (mountedBonePose).mount());
        final Matrix4f[] array = meshBoneMatrices;
        for (int length = meshBoneMatrices.length, i = 0; i < length; ++i) {
          (array[i]).mulLocal((Matrix4fc) mul);
        }
        skinningContext = CpuMeshSkinner.createSkinningContext(meshBoneMatrices);
        ((Map) hashMap).put((skinnedMesh).material(), skinningContext);
      }
      ((List) list).add((skinningContext).skin(skinnedMesh));
    }
    return (List<RenderMesh>) List.copyOf((Collection<?>) (Collection) list);
  }

  static {
    propRenderSettingsByWeaponDefinition =
        new ConcurrentHashMap<WeaponDefinition, Map<String, PropRenderSettings>>();
  }
}

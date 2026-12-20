//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.AnimationSnapshot;
import blockdelta.client.animation.BonePose;
import blockdelta.client.animation.ClipTransition;
import blockdelta.client.animation.TimeRange;
import blockdelta.client.animation.WeaponAssets;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WeaponMeshSequence {
  private static final Map<WeaponDefinition, WeaponMeshSequence>
      weaponMeshSequenceByWeaponDefinition;
  private final Map<String, WeaponAnimationAssets> weaponAnimationAssetsByName;

  private WeaponMeshSequence(final WeaponDefinition weaponDefinition) throws IOException {
    final InputStream open =
        ProtectedResources.open(
            (Class) WeaponMeshSequence.class, weaponDefinition.resourcePath() + "props.json");
    try {
      if (open == null) {
        this.weaponAnimationAssetsByName = Map.of();
        if (open != null) {
          open.close();
        }
        return;
      }
      final byte[] nBytes = open.readNBytes(1048577);
      if (nBytes.length > 1048576) {
        throw new IOException("道具定义超过大小上限");
      }
      final JsonObject asJsonObject =
          JsonParser.parseString(new String(nBytes, StandardCharsets.UTF_8)).getAsJsonObject();
      if (asJsonObject.get("schemaVersion").getAsInt() != 1
          || !asJsonObject.get("coordinateSpace").getAsString().equals("camera")) {
        throw new IOException("不支持的道具定义格式或坐标系");
      }
      final JsonObject asJsonObject2 = asJsonObject.getAsJsonObject("props");
      if (asJsonObject2.size() > 32) {
        throw new IOException("道具数量超过上限");
      }
      final LinkedHashMap map = new LinkedHashMap();
      for (Map.Entry entry : asJsonObject2.entrySet()) {
        final String s = (String) entry.getKey();
        if (!s.matches("[a-z0-9_]+")) {
          throw new IOException("无效道具标识");
        }
        final JsonObject asJsonObject3 = ((JsonElement) entry.getValue()).getAsJsonObject();
        final String asString = asJsonObject3.get("resourceRoot").getAsString();
        if (!asString.equals("props/" + s + "/")) {
          throw new IOException("无效道具资源路径");
        }
        final WeaponAssets load = WeaponAssets.load(weaponDefinition.resourcePath() + asString);
        for (final SkinnedMesh skinnedMesh : load.alternateMesh().alternateMeshes()) {
          if (!weaponDefinition.materials().materials().containsKey(skinnedMesh.material())) {
            throw new IOException("缺少道具材质：" + skinnedMesh.material());
          }
        }
        final JsonObject asJsonObject4 = asJsonObject3.getAsJsonObject("clips");
        if (asJsonObject4.size() == 0 || asJsonObject4.size() > 64) {
          throw new IOException("无效道具动作数量");
        }
        final LinkedHashMap map2 = new LinkedHashMap();
        for (final Map.Entry entry2 : asJsonObject4.entrySet()) {
          final String s2 = (String) entry2.getKey();
          if (!s2.matches("[a-z0-9_]+") || !load.hasCameraClip(s2)) {
            throw new IOException("缺少道具动作：" + s2);
          }
          final JsonObject asJsonObject5 = ((JsonElement) entry2.getValue()).getAsJsonObject();
          final double asDouble = asJsonObject5.get("start").getAsDouble();
          final double asDouble2 = asJsonObject5.get("end").getAsDouble();
          if (!Double.isFinite(asDouble)
              || !Double.isFinite(asDouble2)
              || asDouble < 0.0
              || asDouble2 <= asDouble
              || asDouble2 > 600.0) {
            throw new IOException("无效道具显示时段");
          }
          map2.put(s2, new TimeRange(asDouble, asDouble2));
        }
        map.put(s, new WeaponAnimationAssets(load, Map.copyOf(map2)));
      }
      this.weaponAnimationAssetsByName = Map.copyOf(map);
      if (open != null) {
        open.close();
      }
    } catch (final Throwable t) {
      if (open != null) {
        try {
          open.close();
        } catch (final Throwable exception) {
          t.addSuppressed(exception);
        }
      }
      throw t;
    }
  }

  public List<RenderMesh> sampleMeshes(
      final WeaponDefinition weaponDefinition,
      final String s,
      final AnimationSnapshot animationSnapshot) {
    if ((RenderQuality.current()).usesMaterialEffects()
        && !this.weaponAnimationAssetsByName.isEmpty()) {
      final ArrayList list = new ArrayList();
      final Iterator<WeaponAnimationAssets> iterator =
          this.weaponAnimationAssetsByName.values().iterator();
      while (iterator.hasNext()) {
        final WeaponAnimationAssets weaponAnimationAssets = iterator.next();
        final BonePose samplePropBones =
            samplePropBones(weaponAnimationAssets, weaponDefinition, s, animationSnapshot, 0);
        if (samplePropBones != null) {
          ((List) list)
              .addAll(
                  CpuMeshSkinner.skinAlternateMeshes(
                      ((weaponAnimationAssets).assets()).alternateMesh(),
                      ((weaponAnimationAssets).assets())
                          .meshBoneMatrices(
                              ((weaponAnimationAssets).assets()).alternateMesh(),
                              samplePropBones)));
        }
      }
      return List.copyOf((Collection) list);
    }
    return List.of();
  }

  static {
    weaponMeshSequenceByWeaponDefinition =
        new ConcurrentHashMap<WeaponDefinition, WeaponMeshSequence>();
  }

  private static BonePose samplePropBones(
      final WeaponAnimationAssets weaponAnimationAssets,
      final WeaponDefinition weaponDefinition,
      final String s,
      final AnimationSnapshot animationSnapshot,
      final int n) {
    if (n > 32) {
      throw new IllegalArgumentException("道具动作过渡超过深度上限");
    }
    final String soundForClip = (weaponDefinition).clipAlias(s, (animationSnapshot).clip());
    final TimeRange timeRange = (weaponAnimationAssets).clips().get(soundForClip);
    if (timeRange != null
        && (animationSnapshot).time() >= (timeRange).start()
        && (animationSnapshot).time() < (timeRange).end()) {
      BonePose bonePose =
          ((weaponAnimationAssets).assets())
              .sampleBladeBones(soundForClip, (animationSnapshot).time(), false);
      if ((animationSnapshot).blendIn() < 1.0f && (animationSnapshot).transition() != null) {
        final ClipTransition transition = (animationSnapshot).transition();
        BonePose samplePropBones;
        if ((transition).sourceSnapshot() == null) {
          final String soundForClip2 = (weaponDefinition).clipAlias(s, (transition).clip());
          final TimeRange timeRange2 = (weaponAnimationAssets).clips().get(soundForClip2);
          samplePropBones =
              ((timeRange2 != null
                      && (transition).time() >= (timeRange2).start()
                      && (transition).time() < (timeRange2).end())
                  ? ((weaponAnimationAssets).assets())
                      .sampleBladeBones(soundForClip2, (transition).time(), false)
                  : null);
        } else {
          samplePropBones =
              samplePropBones(
                  weaponAnimationAssets, weaponDefinition, s, (transition).sourceSnapshot(), n + 1);
        }
        if (samplePropBones != null) {
          bonePose =
              ((weaponAnimationAssets).assets())
                  .interpolatePose(samplePropBones, bonePose, (animationSnapshot).blendIn());
        }
      }
      return bonePose;
    }
    return null;
  }

  public static WeaponMeshSequence forWeapon(final WeaponDefinition key) {
    return WeaponMeshSequence.weaponMeshSequenceByWeaponDefinition.computeIfAbsent(
        key,
        weaponDefinition -> {
          try {
            return new WeaponMeshSequence(weaponDefinition);
          } catch (final IOException cause) {
            throw new IllegalStateException(
                "武器道具读取失败：" + (weaponDefinition).itemIdentifier(), (Throwable) cause);
          }
        });
  }
}

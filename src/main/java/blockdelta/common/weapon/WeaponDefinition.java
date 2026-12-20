//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.client.animation.ClipTiming;
import blockdelta.client.animation.SkeletonMeshData;
import blockdelta.client.animation.WeaponAssets;
import blockdelta.client.model.CpuMeshSkinner;
import blockdelta.client.model.RenderMesh;
import blockdelta.client.model.SkinnedMesh;
import blockdelta.client.model.WeaponMeshSequence;
import blockdelta.client.render.MaterialLibrary;
import blockdelta.client.render.MaterialProperties;
import blockdelta.client.sound.SoundEventWindow;
import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WeaponDefinition {
  private final MaterialLibrary materials;
  private final Map<String, WeaponAssets> assetsByName;
  private final Map<String, String> resourceRootsByForm;
  private final WeaponAnimationSettings animationSettings;
  private final Map<String, Map<String, String>> completionForms;
  private final Map<String, Map<String, String>> boneFallbacksByForm;
  private final int weaponIndex;
  private final Map<String, Map<String, String>> clipAliasesByForm;
  private final String itemIdentifier;
  private final String defaultForm;
  private final Map<String, WeaponGameplayDefinition> gameplayByName;
  private final Map<String, WeaponAnimationSettings> animationSettingsByName;
  private final Map<String, String> soundEventMappings;
  private final String weaponId;
  private final WeaponGameplayDefinition gameplay;

  public WeaponAssets assetsForForm(final String s) {
    final String displayForm = this.displayForm(s);
    final WeaponAssets weaponAssets = (this.assetsByName).get(displayForm);
    if (weaponAssets != null) {
      return weaponAssets;
    }
    final WeaponDefinition weaponDefinition = this;
    synchronized ((weaponDefinition).assetsByName) {
      WeaponAssets loadAssets = (this.assetsByName).get(displayForm);
      if (loadAssets == null) {
        loadAssets = this.loadAssets(displayForm);
        (this.assetsByName).put(displayForm, loadAssets);
      }
      return loadAssets;
    }
  }

  public String completionForm(final String s, final String key) {
    return this.completionForms
        .getOrDefault(this.displayForm(s), Map.of())
        .getOrDefault(key, this.displayForm(s));
  }

  public List<RenderMesh> meshesForForm(final String s) {
    final String displayForm = this.displayForm(s);
    final WeaponAssets weaponAssets = (this.assetsByName).get(displayForm);
    if (weaponAssets != null) {
      return CpuMeshSkinner.skinPrimaryMeshes(
          (weaponAssets).primaryMesh(),
          (weaponAssets)
              .meshBoneMatrices(
                  (weaponAssets).primaryMesh(), (weaponAssets).sampleHandBones("idle", 0.0, true)));
    }
    try {
      final List<RenderMesh> loadMeshParts =
          WeaponAssets.loadMeshParts(
              this.resourcePath(),
              (this.resourceRootsByForm).get(displayForm),
              this.clipAlias(displayForm, "idle"));
      final Iterator<RenderMesh> iterator = (loadMeshParts).iterator();
      while ((iterator).hasNext()) {
        final RenderMesh renderMesh = (iterator).next();
        if (!((this.materials).materials()).containsKey((renderMesh).material())) {
          throw new IOException("缺少模型材质绑定：" + (renderMesh).material());
        }
      }
      return loadMeshParts;
    } catch (final IOException cause) {
      throw new IllegalStateException(
          "武器展示读取失败：" + this.itemIdentifier + "/" + displayForm, (Throwable) cause);
    }
  }

  public String displayForm(final String s) {
    return (s != null && (this.resourceRootsByForm).containsKey(s)) ? s : this.defaultForm;
  }

  public String identifier() {
    return "blockdelta:" + this.itemIdentifier;
  }

  public WeaponAssets defaultAssets() {
    return this.assetsForForm(this.defaultForm);
  }

  public Set<String> soundEvents() {
    final LinkedHashSet<String> set = new LinkedHashSet<>(this.soundEventMappings.values());
    ((this.soundEventMappings).values()).forEach(s -> set.add(s + ".remote"));
    return (Set<String>) Set.copyOf((Collection<?>) (Collection) set);
  }

  public MaterialLibrary materials() {
    return this.materials;
  }

  public WeaponDefinition(
      final String itemIdentifier, final String weaponId, final int weaponIndex) {
    this.assetsByName = new ConcurrentHashMap<String, WeaponAssets>();
    if (!itemIdentifier.matches("[a-z0-9_]+") || !weaponId.matches("[a-z0-9_]+")) {
      throw new IllegalArgumentException("无效武器标识");
    }
    if (weaponIndex < 1 || weaponIndex > 5) {
      throw new IllegalArgumentException("无效武器品质");
    }
    this.itemIdentifier = itemIdentifier;
    this.weaponId = weaponId;
    this.weaponIndex = weaponIndex;
    this.gameplay = WeaponGameplayProfiles.profile(weaponId);
    JsonObject jsonObject;
    try (final InputStream open =
            ProtectedResources.open(
                (Class) WeaponDefinition.class, this.resourcePath() + "forms.json");
        final InputStream openResource = this.openResource("playback.json")) {
      final JsonObject asJsonObject =
          JsonParser.parseReader(
                  (Reader) new InputStreamReader(openResource, StandardCharsets.UTF_8))
              .getAsJsonObject();
      jsonObject =
          (asJsonObject.has("stateBranches")
              ? asJsonObject.getAsJsonObject("stateBranches")
              : new JsonObject());
      final LinkedHashMap map = new LinkedHashMap();
      String resourceRoot;
      if (open == null) {
        resourceRoot = "default";
        map.put(resourceRoot, "");
      } else {
        final JsonObject asJsonObject2 =
            JsonParser.parseReader((Reader) new InputStreamReader(open, StandardCharsets.UTF_8))
                .getAsJsonObject();
        resourceRoot = asJsonObject2.get("default").getAsString();
        for (final Map.Entry entry : asJsonObject2.getAsJsonObject("forms").entrySet()) {
          final String asString = ((JsonElement) entry.getValue()).getAsString();
          if (!((String) entry.getKey()).matches("[a-z0-9_]+")
              || !asString.matches("(_[a-z0-9_]+)?")) {
            throw new IOException("无效武器形态");
          }
          map.put(entry.getKey(), asString);
        }
        if (!map.containsKey(resourceRoot)) {
          throw new IOException("缺少默认武器形态");
        }
      }
      final HashMap<String, Map<String, String>> map2 = new HashMap<String, Map<String, String>>();
      if (jsonObject.has("states")) {
        map.clear();
        resourceRoot = jsonObject.get("default").getAsString();
        for (final Map.Entry entry2 : jsonObject.getAsJsonObject("states").entrySet()) {
          if (!((String) entry2.getKey()).matches("[a-z0-9_]+")) {
            throw new IOException("无效动作状态");
          }
          map.put(entry2.getKey(), "");
          final HashMap<String, String> map3 = new HashMap<String, String>();
          for (final Map.Entry entry3 :
              ((JsonElement) entry2.getValue()).getAsJsonObject().entrySet()) {
            final String asString2 = ((JsonElement) entry3.getValue()).getAsString();
            if (!((String) entry3.getKey()).matches("[a-z0-9_]+")
                || !asString2.matches("[a-z0-9_]+")) {
              throw new IOException("无效动作别名");
            }
            map3.put((String) entry3.getKey(), asString2);
          }
          map2.put((String) entry2.getKey(), (Map<String, String>) Map.copyOf((Map<?, ?>) map3));
        }
        if (!map.containsKey(resourceRoot)) {
          throw new IOException("缺少默认动作状态");
        }
      }
      this.defaultForm = resourceRoot;
      this.resourceRootsByForm = (Map<String, String>) Map.copyOf((Map<?, ?>) map);
      this.clipAliasesByForm = (Map<String, Map<String, String>>) Map.copyOf((Map<?, ?>) map2);
      final HashMap<String, Map<String, String>> map4 = new HashMap<String, Map<String, String>>();
      if (asJsonObject.has("thirdPersonBoneFallbacks")) {
        for (final Map.Entry entry4 :
            asJsonObject.getAsJsonObject("thirdPersonBoneFallbacks").entrySet()) {
          if (!map.containsKey(entry4.getKey())) {
            throw new IOException("缺少第三人称骨回退形态：" + (String) entry4.getKey());
          }
          final HashMap<String, String> map5 = new HashMap<String, String>();
          for (final Map.Entry entry5 :
              ((JsonElement) entry4.getValue()).getAsJsonObject().entrySet()) {
            final String asString3 = ((JsonElement) entry5.getValue()).getAsString();
            if (!((String) entry5.getKey()).matches("[a-z0-9_]+")
                || !asString3.matches("[a-z0-9_]+")) {
              throw new IOException("无效第三人称骨回退标识");
            }
            map5.put((String) entry5.getKey(), asString3);
          }
          map4.put((String) entry4.getKey(), (Map<String, String>) Map.copyOf((Map<?, ?>) map5));
        }
      }
      this.boneFallbacksByForm = (Map<String, Map<String, String>>) Map.copyOf((Map<?, ?>) map4);
      final HashMap<String, Map<String, String>> map6 = new HashMap<String, Map<String, String>>();
      if (jsonObject.has("completionForms")) {
        for (final Map.Entry entry6 : jsonObject.getAsJsonObject("completionForms").entrySet()) {
          final HashMap<String, String> map7 = new HashMap<String, String>();
          for (final Map.Entry entry7 :
              ((JsonElement) entry6.getValue()).getAsJsonObject().entrySet()) {
            final String asString4 = ((JsonElement) entry7.getValue()).getAsString();
            if (!map.containsKey(asString4)) {
              throw new IOException("缺少动作完成目标状态：" + asString4);
            }
            map7.put((String) entry7.getKey(), asString4);
          }
          map6.put((String) entry6.getKey(), (Map<String, String>) Map.copyOf((Map<?, ?>) map7));
        }
      }
      this.completionForms = (Map<String, Map<String, String>>) Map.copyOf((Map<?, ?>) map6);
    } catch (final IOException cause) {
      throw new IllegalStateException("武器形态读取失败：" + itemIdentifier, (Throwable) cause);
    }
    try {
      final InputStream openResource2 = this.openResource("playback.json");
      try {
        final InputStream openResource3 = this.openResource("effects.json");
        try {
          final InputStream openResource4 = this.openResource("sounds-manifest.json");
          try {
            final WeaponAnimationSettings read = WeaponAnimationSettings.read(openResource2);
            final HashMap<String, WeaponGameplayDefinition> map8 =
                new HashMap<String, WeaponGameplayDefinition>();
            final HashMap<String, WeaponAnimationSettings> map9 =
                new HashMap<String, WeaponAnimationSettings>();
            for (String key : this.resourceRootsByForm.keySet()) {
              WeaponGameplayDefinition value = this.gameplay;
              if (jsonObject.has("profiles") && jsonObject.getAsJsonObject("profiles").has(key)) {
                value =
                    WeaponGameplayProfiles.profileForForm(
                        weaponId, jsonObject.getAsJsonObject("profiles").get(key).getAsString());
              }
              if (jsonObject.has("appendBaseAttackStages")
                  && jsonObject.getAsJsonObject("appendBaseAttackStages").has(key)) {
                final ArrayList attacks = new ArrayList<MeleeAttackDefinition>(value.attacks());
                final Iterator iterator9 =
                    jsonObject
                        .getAsJsonObject("appendBaseAttackStages")
                        .getAsJsonArray(key)
                        .iterator();
                while (iterator9.hasNext()) {
                  attacks.add(this.gameplay.attack(((JsonElement) iterator9.next()).getAsInt()));
                }
                value =
                    new WeaponGameplayDefinition(
                        value.name(),
                        value.lore(),
                        value.fireInterval(),
                        value.equipTime(),
                        (List<MeleeAttackDefinition>) attacks,
                        value.stageIntervalsOnly());
              }
              final HashMap clips = new HashMap<String, ClipTiming>(read.clips());
              for (final Map.Entry entry8 :
                  (this.clipAliasesByForm.getOrDefault(key, Map.of())).entrySet()) {
                final ClipTiming value2 = read.clips().get(entry8.getValue());
                if (value2 == null) {
                  throw new IOException("缺少动作别名目标：" + (String) entry8.getValue());
                }
                clips.put((String) entry8.getKey(), value2);
              }
              for (int n = value.attacks().size() + 1; clips.containsKey("attack" + n); ++n) {
                clips.remove("attack" + n);
              }
              final WeaponAnimationSettings weaponAnimationSettings =
                  new WeaponAnimationSettings(
                      read.weaponFov(),
                      read.fireInterval(),
                      read.equipTime(),
                      read.inputBufferLifetime(),
                      this.clipAliasesByForm.containsKey(key)
                          ? 0.0
                          : read.specialEquipProbability(),
                      read.finishBlendDuration(),
                      (Map<String, ClipTiming>) clips,
                      read.specialInspectProbability());
              map8.put(key, value);
              map9.put(key, value.applyAttackTimings(weaponAnimationSettings));
            }
            this.gameplayByName =
                (Map<String, WeaponGameplayDefinition>) Map.copyOf((Map<?, ?>) map8);
            this.animationSettingsByName =
                (Map<String, WeaponAnimationSettings>) Map.copyOf((Map<?, ?>) map9);
            for (final Map.Entry entry9 : this.boneFallbacksByForm.entrySet()) {
              for (final String s : ((Map<String, String>) entry9.getValue()).keySet()) {
                if (!(this.animationSettingsByName.get(entry9.getKey())).clips().containsKey(s)) {
                  throw new IOException("缺少第三人称骨回退对应动作：" + (String) entry9.getKey() + "/" + s);
                }
              }
            }
            this.animationSettings = this.animationSettingsByName.get(this.defaultForm);
            this.materials = new MaterialLibrary(openResource3);
            final LinkedHashMap map10 = new LinkedHashMap();
            for (final Map.Entry entry10 :
                JsonParser.parseReader(
                        (Reader) new InputStreamReader(openResource4, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("events")
                    .entrySet()) {
              final String asString5 =
                  ((JsonElement) entry10.getValue())
                      .getAsJsonObject()
                      .get("soundEvent")
                      .getAsString();
              if (!asString5.matches("blockdelta:[a-z0-9_./-]+")) {
                throw new IOException("无效武器音效标识：" + asString5);
              }
              map10.put(entry10.getKey(), asString5);
            }
            this.soundEventMappings = (Map<String, String>) Map.copyOf((Map<?, ?>) map10);
            final Iterator<ClipTiming> iterator14 = read.clips().values().iterator();
            while (iterator14.hasNext()) {
              for (final SoundEventWindow soundEventWindow : (iterator14.next()).sounds()) {
                if (!this.soundEventMappings.containsKey(soundEventWindow.event())) {
                  throw new IOException("缺少音效映射：" + soundEventWindow.event());
                }
              }
            }
            if (openResource4 != null) {
              openResource4.close();
            }
          } catch (final Throwable t3) {
            if (openResource4 != null) {
              try {
                openResource4.close();
              } catch (final Throwable exception3) {
                t3.addSuppressed(exception3);
              }
            }
            throw t3;
          }
          if (openResource3 != null) {
            openResource3.close();
          }
        } catch (final Throwable t4) {
          if (openResource3 != null) {
            try {
              openResource3.close();
            } catch (final Throwable exception4) {
              t4.addSuppressed(exception4);
            }
          }
          throw t4;
        }
        if (openResource2 != null) {
          openResource2.close();
        }
      } catch (final Throwable t5) {
        if (openResource2 != null) {
          try {
            openResource2.close();
          } catch (final Throwable exception5) {
            t5.addSuppressed(exception5);
          }
        }
        throw t5;
      }
    } catch (final IOException cause2) {
      throw new IllegalStateException("武器定义读取失败：" + itemIdentifier, (Throwable) cause2);
    }
  }

  public String remoteSoundEvent(final String s) {
    final String resolveForm = this.soundEvent(s);
    if (resolveForm == null) {
      throw new IllegalArgumentException("未知动作音效：" + s);
    }
    return resolveForm + ".remote";
  }

  public WeaponAnimationSettings animationForForm(final String s) {
    return (this.animationSettingsByName).get(this.displayForm(s));
  }

  public Map<String, String> soundEventMappings() {
    return this.soundEventMappings;
  }

  private WeaponAssets loadAssets(final String s) {
    try {
      final String s2 = (this.resourceRootsByForm).get(s);
      final Map<String, String> map = this.clipAliasesByForm.getOrDefault(s, Map.of());
      final Map<String, String> map2 = this.boneFallbacksByForm.getOrDefault(s, Map.of());
      WeaponAssets withAliases = null;
      final Iterator<Map.Entry<String, WeaponAssets>> iterator =
          ((this.assetsByName).entrySet()).iterator();
      while ((iterator).hasNext()) {
        final Map.Entry entry = (Map.Entry) iterator.next();
        if ((s2).equals((this.resourceRootsByForm).get((entry).getKey()))) {
          withAliases = ((WeaponAssets) (entry).getValue()).withAliases(map, map2);
          break;
        }
      }
      if (withAliases == null) {
        withAliases = new WeaponAssets(this.resourcePath(), s2, map, map2);
      }
      final Iterator<MeleeAttackDefinition> iterator2 =
          ((this.gameplayForForm(s)).attacks()).iterator();
      while ((iterator2).hasNext()) {
        final String s3 = "attack" + ((iterator2).next()).stage();
        if (!(withAliases).hasHandClip(s3)) {
          throw new IOException("缺少数值对应的手部攻击动作：" + s3);
        }
      }
      final Iterator<SkeletonMeshData> iterator3 =
          (List.of((withAliases).alternateMesh(), (withAliases).primaryMesh())).iterator();
      while ((iterator3).hasNext()) {
        final Iterator<SkinnedMesh> iterator4 = (((iterator3).next()).alternateMeshes()).iterator();
        while ((iterator4).hasNext()) {
          final SkinnedMesh skinnedMesh = (iterator4).next();
          if (!((this.materials).materials()).containsKey((skinnedMesh).material())) {
            throw new IOException("缺少模型材质绑定：" + (skinnedMesh).material());
          }
        }
      }
      return withAliases;
    } catch (final IOException cause) {
      throw new IllegalStateException(
          "武器模型读取失败：" + this.itemIdentifier + "/" + s, (Throwable) cause);
    }
  }

  public String soundEvent(final String s) {
    return (this.soundEventMappings).get(s);
  }

  public String resourcePath() {
    return "/assets/blockdelta/weapon/" + this.weaponId + "/";
  }

  public Set<String> textureNames() {
    final Iterator<String> iterator = ((this.resourceRootsByForm).keySet()).iterator();
    while ((iterator).hasNext()) {
      this.assetsForForm((iterator).next());
    }
    WeaponMeshSequence.forWeapon(this);
    final LinkedHashSet<String> set = new LinkedHashSet<String>();
    final Iterator<Map.Entry<String, MaterialProperties>> iterator2 =
        (((this.materials).materials()).entrySet()).iterator();
    while ((iterator2).hasNext()) {
      final Map.Entry entry = (Map.Entry) iterator2.next();
      final String s;
      if (((s = (String) (entry).getKey())).equals("screen")) {
        ((Set<String>) set).add("screen");
        ((Set<String>) set).add("screen01");
        ((Set<String>) set).add("screen02");
        ((Set<String>) set).add("circuit");
        ((Set<String>) set).add("space");
      } else {
        final MaterialProperties materialProperties = (MaterialProperties) (entry).getValue();
        ((Set<String>) set).add((materialProperties).texture("blade", "blade"));
        ((Set<String>) set).add((materialProperties).texture("normal", "normal"));
        ((Set<String>) set).add((materialProperties).texture("mra", "mra"));
        ((Set<String>) set).add((materialProperties).texture("special_mask", "special_mask"));
        ((Set<String>) set).add((materialProperties).texture("energy_pattern", "energy_pattern"));
        ((Set<String>) set).add((materialProperties).texture("flow_pattern", "energy_pattern"));
        ((Set<String>) set).add((materialProperties).texture("noise_pattern", "energy_pattern"));
      }
    }
    return (Set<String>) Set.copyOf((Collection<?>) set);
  }

  public WeaponAnimationSettings animationSettings() {
    return this.animationSettings;
  }

  public String texturePath(final String s) {
    return "blockdelta:textures/weapon/" + this.weaponId + "/" + s + ".png";
  }

  public WeaponGameplayDefinition gameplay() {
    return this.gameplayForForm(this.defaultForm);
  }

  public Set<String> forms() {
    return (this.resourceRootsByForm).keySet();
  }

  public String defaultForm() {
    return this.defaultForm;
  }

  public String clipAlias(final String s, final String s2) {
    return this.clipAliasesByForm.getOrDefault(this.displayForm(s), Map.of()).getOrDefault(s2, s2);
  }

  public Map<String, String> thirdPersonBoneFallbacks(final String s) {
    return this.boneFallbacksByForm.getOrDefault(this.displayForm(s), Map.of());
  }

  public String itemIdentifier() {
    return this.itemIdentifier;
  }

  public int weaponIndex() {
    return this.weaponIndex;
  }

  public WeaponGameplayDefinition gameplayForForm(final String s) {
    return (this.gameplayByName).get(this.displayForm(s));
  }

  private InputStream openResource(final String s) throws IOException {
    final InputStream open =
        ProtectedResources.open((Class) WeaponDefinition.class, this.resourcePath() + s);
    if (open == null) {
      throw new IOException("缺少武器定义资源：" + s);
    }
    return open;
  }

  public String weaponId() {
    return this.weaponId;
  }

  public WeaponDefinition(final String s, final String s2) {
    this(s, s2, 5);
  }
}

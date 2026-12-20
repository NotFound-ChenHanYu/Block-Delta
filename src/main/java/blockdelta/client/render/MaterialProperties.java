//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MaterialProperties {
  private final int colorMaskChannel;
  private final String effectName;
  private final Map<String, Float> scalarParameters;
  private final boolean emissive;
  private final boolean translucent;
  private final Map<String, ColorRgba> vectorParameters;
  private final boolean cullFaces;
  private final int maskChannel;
  private final int emissiveMaskChannel;
  private final Map<String, JsonElement> jsonElementByName;
  private final float alphaCutout;
  private final JsonObject json;

  public boolean translucent() {
    return this.translucent;
  }

  public int maskChannel() {
    return this.maskChannel;
  }

  public boolean cullFaces() {
    return this.cullFaces;
  }

  public Map<String, JsonElement> parameters() {
    final Map<String, JsonElement> copy = new LinkedHashMap<>();
    this.jsonElementByName.forEach((name, value) -> copy.put(name, value.deepCopy()));
    return Collections.unmodifiableMap(copy);
  }

  public String effectName() {
    return this.effectName;
  }

  public String texture(final String s, final String obj) {
    final JsonElement value = (objectOrEmpty(this.json, "bindings")).get(s);
    final String s3;
    final String s2 =
        s3 =
            ((value != null && !(value).isJsonNull())
                ? (value).getAsString()
                : (Objects.requireNonNull(obj)));
    if (!(s2).matches("[a-z0-9_]+")) {
      throw new IllegalArgumentException("无效材质纹理绑定：" + s2);
    }
    return s2;
  }

  public float scalar(final String key, final float f) {
    requireFinite(f, key);
    return this.scalarParameters.getOrDefault(key, f);
  }

  private static JsonObject objectOrEmpty(final JsonObject jsonObject, final String s) {
    final JsonElement value = (jsonObject).get(s);
    return (value != null && !(value).isJsonNull()) ? (value).getAsJsonObject() : new JsonObject();
  }

  public JsonElement parameter(final String s) {
    final JsonElement jsonElement = this.jsonElementByName.get(s);
    return (jsonElement == null) ? null : (jsonElement).deepCopy();
  }

  public ColorRgba vector(final String key, final ColorRgba obj) {
    return this.vectorParameters.getOrDefault(key, Objects.requireNonNull(obj, "默认材质向量不能为空"));
  }

  public JsonObject toJson() {
    return (this.json).deepCopy();
  }

  public static float requireFinite(final float f, final String s) {
    if (!Float.isFinite(f)) {
      throw new IllegalArgumentException("材质参数必须有限：" + s);
    }
    return f;
  }

  private int integer(final String s, final int n) {
    final JsonElement value = (this.json).get(s);
    final double n2 =
        (value != null && !(value).isJsonNull()) ? (value).getAsDouble() : ((double) n);
    if (Double.isFinite(n2) && n2 >= 0.0 && n2 <= 3.0 && n2 == Math.floor(n2)) {
      return (int) n2;
    }
    throw new IllegalArgumentException("无效材质遮罩通道：" + s);
  }

  private boolean booleanParameter(final String s, final boolean b) {
    final JsonElement value = (this.json).get(s);
    return (value != null && !(value).isJsonNull()) ? (value).getAsBoolean() : b;
  }

  public boolean emissive() {
    return this.emissive;
  }

  public float alphaCutout() {
    return this.alphaCutout;
  }

  public int emissiveMaskChannel() {
    return this.emissiveMaskChannel;
  }

  public Map<String, ColorRgba> vectorParameters() {
    return this.vectorParameters;
  }

  public Map<String, Float> scalarParameters() {
    return this.scalarParameters;
  }

  public int colorMaskChannel() {
    return this.colorMaskChannel;
  }

  public MaterialProperties(final JsonObject obj) {
    this.json = (Objects.requireNonNull(obj, "材质定义不能为空")).deepCopy();
    this.maskChannel = this.integer("gemMaskChannel", 2);
    this.colorMaskChannel = this.integer("bloodMaskChannel", 1);
    this.emissiveMaskChannel = this.integer("bloodScanMaskChannel", 2);
    final JsonElement value = (this.json).get("alphaCutoff");
    this.alphaCutout =
        ((value == null || (value).isJsonNull())
            ? 0.1f
            : requireFinite((value).getAsFloat(), "alphaCutoff"));
    final JsonElement value2 = (this.json).get("profile");
    this.effectName =
        ((value2 == null || (value2).isJsonNull()) ? "energy" : (value2).getAsString());
    this.cullFaces = this.booleanParameter("opacityFromMraAlpha", false);
    this.translucent = this.booleanParameter("translucent", false);
    this.emissive = this.booleanParameter("baseAlphaIsOpacity", true);
    if (this.alphaCutout < 0.0f || this.alphaCutout > 1.0f) {
      throw new IllegalArgumentException("无效材质透明裁剪阈值");
    }
    final LinkedHashMap linkedHashMap = new LinkedHashMap();
    final Iterator iterator = ((Set) (objectOrEmpty(this.json, "scalars")).entrySet()).iterator();
    while ((iterator).hasNext()) {
      final Map.Entry entry = (Map.Entry) (iterator).next();
      ((Map) linkedHashMap)
          .put(
              (entry).getKey(),
              Float.valueOf(
                  requireFinite(
                      ((JsonElement) (entry).getValue()).getAsFloat(), (String) (entry).getKey())));
    }
    this.scalarParameters = Collections.unmodifiableMap((Map) linkedHashMap);
    final LinkedHashMap<String, ColorRgba> linkedHashMap2 = new LinkedHashMap<String, ColorRgba>();
    final Iterator iterator2 = ((Set) (objectOrEmpty(this.json, "vectors")).entrySet()).iterator();
    while ((iterator2).hasNext()) {
      final Map.Entry entry2 = (Map.Entry) (iterator2).next();
      final JsonArray asJsonArray = ((JsonElement) (entry2).getValue()).getAsJsonArray();
      if ((asJsonArray).size() != 4) {
        throw new IllegalArgumentException("材质向量必须包含四个分量：" + (String) (entry2).getKey());
      }
      linkedHashMap2.put(
          (String) (entry2).getKey(),
          new ColorRgba(
              ((asJsonArray).get(0)).getAsFloat(),
              ((asJsonArray).get(1)).getAsFloat(),
              ((asJsonArray).get(2)).getAsFloat(),
              ((asJsonArray).get(3)).getAsFloat()));
    }
    this.vectorParameters = Collections.unmodifiableMap(linkedHashMap2);
    final LinkedHashMap<String, JsonElement> linkedHashMap3 =
        new LinkedHashMap<String, JsonElement>();
    final Iterator iterator3 = ((Set) (objectOrEmpty(this.json, "textures")).entrySet()).iterator();
    while ((iterator3).hasNext()) {
      final Map.Entry entry3 = (Map.Entry) (iterator3).next();
      linkedHashMap3.put(
          (String) (entry3).getKey(), ((JsonElement) (entry3).getValue()).deepCopy());
    }
    this.jsonElementByName = Collections.unmodifiableMap(linkedHashMap3);
  }
}

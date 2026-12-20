//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.ScalarCurve;
import blockdelta.client.animation.ScalarKeyframe;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MaterialLibrary {
  private static final MaterialProperties material;
  private final JsonObject json;
  private final Map<String, MaterialProperties> materials;
  private final Map<String, Map<String, ScalarCurve>> scalarCurveByName;

  public Map<String, MaterialProperties> materials() {
    return this.materials;
  }

  private static JsonObject objectOrEmpty(final JsonObject jsonObject, final String s) {
    final JsonElement value = (jsonObject).get(s);
    return (value != null && !(value).isJsonNull()) ? (value).getAsJsonObject() : new JsonObject();
  }

  private static double number(final JsonObject jsonObject, final String s, final double n) {
    final JsonElement value = (jsonObject).get(s);
    final double n2 = (value != null && !(value).isJsonNull()) ? (value).getAsDouble() : n;
    requireFinite(n2, s);
    if (!Float.isFinite((float) n2)) {
      throw new IllegalArgumentException("材质参数超出浮点范围：" + s);
    }
    return n2;
  }

  public MaterialProperties material(final String s) {
    final MaterialProperties materialProperties = this.materials.get(s);
    if (materialProperties == null) {
      throw new IllegalArgumentException("未知材质：" + s);
    }
    return materialProperties;
  }

  public MaterialLibrary(final InputStream obj) {
    this(
        JsonParser.parseReader(
                (Reader)
                    new InputStreamReader(
                        Objects.requireNonNull(obj, "材质资源流不能为空"), StandardCharsets.UTF_8))
            .getAsJsonObject());
  }

  public MaterialAnimationState sampleAnimation(final String key, final double n, final double n2) {
    requireFinite(n, "材质动作时间");
    requireFinite(n2, "材质全局时间");
    final Map<String, ScalarCurve> map =
        this.scalarCurveByName.getOrDefault(
            key, this.scalarCurveByName.getOrDefault("idle", Map.of()));
    final MaterialProperties materialProperties =
        (MaterialProperties) ((Map) this.materials).getOrDefault("blade", MaterialLibrary.material);
    final MaterialProperties materialProperties2 =
        (MaterialProperties)
            ((Map) this.materials).getOrDefault("screen", MaterialLibrary.material);
    final float sampleCurveOrDefault =
        sampleCurveOrDefault(map, "EnergyOn", n, (materialProperties).scalar("EnergyOn", 0.0f));
    final float sampleCurveOrDefault2 =
        sampleCurveOrDefault(
            map, "ScanManualOn", n, (materialProperties).scalar("ScanManualOn", 0.0f));
    final float sampleCurveOrDefault3 =
        sampleCurveOrDefault(
            map, "ScanManualProgress", n, (materialProperties).scalar("ScanManualProgress", 0.0f));
    final double a = n2 * (materialProperties).scalar("ScanSpeed", 0.1f);
    final float n3 = (float) (a - Math.floor(a));
    float sampleCurveOrDefault4 = n3 + (sampleCurveOrDefault3 - n3) * sampleCurveOrDefault2;
    final Iterator<MaterialProperties> iterator = this.materials.values().iterator();
    while (iterator.hasNext()) {
      final MaterialProperties materialProperties3 = iterator.next();
      if (((materialProperties3).effectName()).equals("blood")) {
        sampleCurveOrDefault4 =
            sampleCurveOrDefault(
                map, "ScanOffset", n, (materialProperties3).scalar("ScanOffset", 0.0f));
        break;
      }
    }
    return new MaterialAnimationState(
        (float) n2,
        sampleCurveOrDefault(
                map,
                "EnergyIntensity_Pattern",
                n,
                (materialProperties).scalar("EnergyIntensity_Pattern", 3.0f))
            * sampleCurveOrDefault,
        sampleCurveOrDefault4,
        sampleCurveOrDefault(
            map,
            "SparkleBaseIntensity",
            n,
            (materialProperties).scalar("SparkleBaseIntensity", 1.0f)),
        sampleCurveOrDefault(
                map,
                "EnergyIntensity_Line",
                n,
                (materialProperties).scalar("EnergyIntensity_Line", 0.0f))
            * sampleCurveOrDefault,
        sampleCurveOrDefault,
        (materialProperties2).scalar("Progress", 1.15f),
        sampleCurveOrDefault(
            map, "ScreenEmissiveStr", n, (materialProperties2).scalar("ScreenEmissiveStr", 2.0f)),
        sampleCurveOrDefault(
            map, "EnergyWidth", n, (materialProperties).scalar("EnergyWidth", 0.01f)));
  }

  public MaterialLibrary(final JsonObject obj) {
    this.json = (Objects.requireNonNull(obj, "材质曲线不能为空")).deepCopy();
    final LinkedHashMap linkedHashMap = new LinkedHashMap();
    final Iterator iterator = ((Set) (objectOrEmpty(this.json, "materials")).entrySet()).iterator();
    while ((iterator).hasNext()) {
      final Map.Entry entry = (Map.Entry) (iterator).next();
      ((Map) linkedHashMap)
          .put(
              (entry).getKey(),
              new MaterialProperties(((JsonElement) (entry).getValue()).getAsJsonObject()));
    }
    this.materials = Collections.unmodifiableMap((Map) linkedHashMap);
    final LinkedHashMap<String, Map<String, ScalarCurve>> linkedHashMap2 = new LinkedHashMap<>();
    final Iterator iterator2 = ((Set) (objectOrEmpty(this.json, "clips")).entrySet()).iterator();
    while ((iterator2).hasNext()) {
      final Map.Entry entry2 = (Map.Entry) (iterator2).next();
      final LinkedHashMap<String, ScalarCurve> linkedHashMap3 =
          new LinkedHashMap<String, ScalarCurve>();
      final Iterator iterator3 =
          ((Set)
                  (objectOrEmpty(((JsonElement) (entry2).getValue()).getAsJsonObject(), "curves"))
                      .entrySet())
              .iterator();
      while ((iterator3).hasNext()) {
        final Map.Entry entry3 = (Map.Entry) (iterator3).next();
        linkedHashMap3.put(
            (String) (entry3).getKey(),
            parseCurve(((JsonElement) (entry3).getValue()).getAsJsonObject()));
      }
      linkedHashMap2.put((String) (entry2).getKey(), Collections.unmodifiableMap(linkedHashMap3));
    }
    this.scalarCurveByName = Collections.unmodifiableMap(linkedHashMap2);
  }

  private static float sampleCurveOrDefault(
      final Map<String, ScalarCurve> map, final String s, final double n, final float n2) {
    final ScalarCurve scalarCurve = map.get(s);
    return (scalarCurve == null) ? n2 : (scalarCurve).sample(n);
  }

  static {
    material = new MaterialProperties(new JsonObject());
  }

  private static ScalarCurve parseCurve(final JsonObject jsonObject) {
    final JsonObject asJsonObject = (jsonObject).getAsJsonObject("FloatCurve");
    final ArrayList list = new ArrayList();
    final JsonElement value = (asJsonObject).get("Keys");
    if (value != null && !(value).isJsonNull()) {
      final Iterator iterator = ((value).getAsJsonArray()).iterator();
      while ((iterator).hasNext()) {
        final JsonObject asJsonObject2;
        final JsonObject jsonObject2 =
            asJsonObject2 = ((JsonElement) (iterator).next()).getAsJsonObject();
        final String textOrDefault = textOrDefault(jsonObject2, "InterpMode", "RCIM_Linear");
        if (!List.of("RCIM_Linear", "RCIM_Constant", "RCIM_Cubic").contains(textOrDefault)) {
          throw new IllegalArgumentException("不支持的材质曲线插值：" + textOrDefault);
        }
        ((List) list)
            .add(
                new ScalarKeyframe(
                    number(jsonObject2, "Time", 0.0),
                    (float) number(jsonObject2, "Value", 0.0),
                    textOrDefault,
                    (float) number(jsonObject2, "ArriveTangent", 0.0),
                    (float) number(jsonObject2, "LeaveTangent", 0.0)));
      }
    }
    ((List) list).sort(Comparator.comparingDouble(ScalarKeyframe::time));
    return new ScalarCurve(
        List.copyOf((Collection) list), (float) number(asJsonObject, "DefaultValue", 0.0));
  }

  public float sampleCurve(final String key, final String s, final double n) {
    requireFinite(n, "曲线时间");
    final ScalarCurve scalarCurve =
        this.scalarCurveByName
            .getOrDefault(key, this.scalarCurveByName.getOrDefault("idle", Map.of()))
            .get(s);
    if (scalarCurve == null) {
      throw new IllegalArgumentException("未知材质曲线：" + s);
    }
    return (scalarCurve).sample(n);
  }

  private static String textOrDefault(
      final JsonObject jsonObject, final String s, final String s2) {
    final JsonElement value = (jsonObject).get(s);
    return (value == null || (value).isJsonNull()) ? s2 : (value).getAsString();
  }

  private static void requireFinite(final double d, final String s) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException(s + "必须有限");
    }
  }

  public JsonObject toJson() {
    return (this.json).deepCopy();
  }
}

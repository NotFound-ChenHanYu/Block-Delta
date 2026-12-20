//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.render.HandCollisionSettings;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class HandCollisionTracks {
  private final float leftHandRadius;
  private final HandCollisionSettings leftHandTrack;
  private final HandCollisionSettings rightHandTrack;
  private final Map<String, List<TrailSettings>> leftClipCollisions;
  private static final int MAX_TRACK_SAMPLES = 2048;
  public static final HandCollisionTracks handCollisionTracks;
  private final Map<String, String> clipAliases;
  private static final int MAX_HAND_BONES = 32;
  private final Map<String, List<TrailSettings>> rightClipCollisions;

  private HandCollisionTracks(
      final HandCollisionSettings rightHandTrack,
      final HandCollisionSettings leftHandTrack,
      final float leftHandRadius,
      final Map<String, List<TrailSettings>> rightClipCollisions,
      final Map<String, List<TrailSettings>> leftClipCollisions,
      final Map<String, String> clipAliases) {
    this.rightHandTrack = rightHandTrack;
    this.leftHandTrack = leftHandTrack;
    this.leftHandRadius = leftHandRadius;
    this.rightClipCollisions = rightClipCollisions;
    this.leftClipCollisions = leftClipCollisions;
    this.clipAliases = clipAliases;
  }

  private static double finiteNumber(final JsonElement jsonElement) {
    final JsonPrimitive asJsonPrimitive = (jsonElement).getAsJsonPrimitive();
    if (!(asJsonPrimitive).isNumber() || !Double.isFinite((asJsonPrimitive).getAsDouble())) {
      throw new IllegalArgumentException();
    }
    return (asJsonPrimitive).getAsDouble();
  }

  public Vector3f sampleHandOffset(
      final AnimationSnapshot animationSnapshot,
      final FirstPersonHandPose firstPersonHandPose,
      final Vector3f vector3f,
      final boolean b) {
    final Vector3f vector3f2 = new Vector3f();
    final HandCollisionSettings handCollisionSettings =
        b ? this.rightHandTrack : this.leftHandTrack;
    if (handCollisionSettings != null) {
      final Vector3f transformPosition;
      ((vector3f2).set((Vector3fc) (handCollisionSettings).offset()))
          .mul(
              1.0f
                  - clampUnit(
                      (((transformPosition =
                                      (((firstPersonHandPose).knife()).invert())
                                          .transformPosition(new Vector3f((Vector3fc) vector3f))))
                                  .distance((Vector3fc) (handCollisionSettings).reference())
                              - (handCollisionSettings).fullDistance())
                          / ((handCollisionSettings).releaseDistance()
                              - (handCollisionSettings).fullDistance())));
    }
    final Map<String, List<TrailSettings>> map =
        b ? this.rightClipCollisions : this.leftClipCollisions;
    if (!(map).isEmpty()) {
      this.applyActiveTrails(map, animationSnapshot, vector3f2, 1.0f);
    }
    return vector3f2;
  }

  static {
    handCollisionTracks = new HandCollisionTracks(null, null, 1.0f, Map.of(), Map.of(), Map.of());
  }

  public float handScale(final boolean b) {
    return b ? 1.0f : this.leftHandRadius;
  }

  private static HandCollisionSettings parseCollisionSettings(
      final JsonObject jsonObject, final String s) {
    if (!(jsonObject).has(s)) {
      return null;
    }
    final JsonObject asJsonObject = (jsonObject).getAsJsonObject(s);
    final double number = number(asJsonObject, "fullDistance");
    final double number2 = number(asJsonObject, "releaseDistance");
    if (number >= 0.0 && number2 > number && number2 <= 0.25) {
      return new HandCollisionSettings(
          vectorOrDefault(asJsonObject, "reference", 0.5f),
          parseVector(asJsonObject, "offset"),
          number,
          number2);
    }
    throw new IllegalArgumentException();
  }

  public HandCollisionTracks withAliases(final Map<String, String> map) {
    return (this == HandCollisionTracks.handCollisionTracks)
        ? this
        : new HandCollisionTracks(
            this.rightHandTrack,
            this.leftHandTrack,
            this.leftHandRadius,
            this.rightClipCollisions,
            this.leftClipCollisions,
            Map.copyOf((Map<? extends String, ? extends String>) (Map) map));
  }

  private void applyTrailOffset(
      final Map<String, List<TrailSettings>> map,
      final String s,
      final double n,
      final Vector3f vector3f,
      final float n2) {
    if (n2 == 0.0f) {
      return;
    }
    final List list = (List) (map).get(((Map) this.clipAliases).getOrDefault(s, s));
    if (list == null) {
      return;
    }
    final Iterator iterator = (list).iterator();
    while ((iterator).hasNext()) {
      final TrailSettings trailSettings = (TrailSettings) (iterator).next();
      if (n < (trailSettings).start()) {
        return;
      }
      if (n <= (trailSettings).end()) {
        (vector3f)
            .fma(
                n2
                    * clampUnit(
                        Math.min(n - (trailSettings).start(), (trailSettings).end() - n)
                            / (trailSettings).fade()),
                (Vector3fc) (trailSettings).sampleOffset(n));
      }
    }
  }

  private void applyActiveTrails(
      final Map<String, List<TrailSettings>> map,
      final AnimationSnapshot animationSnapshot,
      final Vector3f vector3f,
      float n) {
    n *= (animationSnapshot).blendOut();
    if ((animationSnapshot).blendIn() < 1.0f && (animationSnapshot).transition() != null) {
      final ClipTransition transition = (animationSnapshot).transition();
      final float n2 = n * (1.0f - (animationSnapshot).blendIn());
      if ((transition).sourceSnapshot() == null) {
        this.applyTrailOffset(map, (transition).clip(), (transition).time(), vector3f, n2);
      } else {
        this.applyActiveTrails(map, (transition).sourceSnapshot(), vector3f, n2);
      }
      n *= (animationSnapshot).blendIn();
    }
    this.applyTrailOffset(map, (animationSnapshot).clip(), (animationSnapshot).time(), vector3f, n);
  }

  private static Vector3f parseVector(final JsonObject jsonObject, final String s) {
    return vectorOrDefault(jsonObject, s, 0.2f);
  }

  public static HandCollisionTracks read(final InputStream in, final Map<String, Double> map)
      throws IOException {
    try {
      final InputStreamReader inputStreamReader = new InputStreamReader(in, StandardCharsets.UTF_8);
      try {
        final JsonObject asJsonObject;
        final JsonObject jsonObject =
            asJsonObject = (JsonParser.parseReader((Reader) inputStreamReader)).getAsJsonObject();
        if (number(jsonObject, "formatVersion") != 1.0) {
          throw new IllegalArgumentException();
        }
        final HandCollisionSettings collisionSettings =
            parseCollisionSettings(jsonObject, "nearGrip");
        final HandCollisionSettings collisionSettings2 =
            parseCollisionSettings(jsonObject, "leftNearGrip");
        final float n =
            (jsonObject).has("leftHandScale")
                ? ((float) number(jsonObject, "leftHandScale"))
                : 1.0f;
        if (n <= 0.0f || n > 1.0f) {
          throw new IllegalArgumentException();
        }
        final Map<String, List<TrailSettings>> trails = readTrails(jsonObject, "clips", map);
        final Map<String, List<TrailSettings>> trails2 = readTrails(jsonObject, "leftClips", map);
        final HandCollisionTracks handCollisionTracks =
            (collisionSettings == null
                    && collisionSettings2 == null
                    && n == 1.0f
                    && (trails).isEmpty()
                    && (trails2).isEmpty())
                ? HandCollisionTracks.handCollisionTracks
                : new HandCollisionTracks(
                    collisionSettings, collisionSettings2, n, trails, trails2, Map.of());
        (inputStreamReader).close();
        return handCollisionTracks;
      } catch (final Throwable t) {
        try {
          (inputStreamReader).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final RuntimeException cause) {
      throw new IOException("无效的第一人称握持校正", cause);
    }
  }

  private static Map<String, List<TrailSettings>> readTrails(
      final JsonObject jsonObject, final String s, final Map<String, Double> map) {
    final HashMap hashMap = new HashMap();
    if ((jsonObject).has(s)) {
      final Iterator iterator = ((Set) ((jsonObject).getAsJsonObject(s)).entrySet()).iterator();
      while ((iterator).hasNext()) {
        final Map.Entry entry = (Map.Entry) (iterator).next();
        final Double n = map.get(entry.getKey());
        if (n == null) {
          throw new IllegalArgumentException();
        }
        final JsonArray asJsonArray = ((JsonElement) (entry).getValue()).getAsJsonArray();
        if ((asJsonArray).isEmpty() || (asJsonArray).size() > 32) {
          throw new IllegalArgumentException();
        }
        final ArrayList list = new ArrayList<TrailSettings>((asJsonArray).size());
        double n2 = 0.0;
        final Iterator iterator2 = (asJsonArray).iterator();
        while ((iterator2).hasNext()) {
          final JsonObject asJsonObject;
          final JsonObject jsonObject2 =
              asJsonObject = ((JsonElement) (iterator2).next()).getAsJsonObject();
          final double number = number(jsonObject2, "start");
          final double number2 = number(jsonObject2, "end");
          final double number3 = number(jsonObject2, "fade");
          if (number < n2
              || number2 > Double.valueOf(n)
              || number3 <= 0.0
              || number3 * 2.0 > number2 - number) {
            throw new IllegalArgumentException();
          }
          final Vector3f offset =
              (jsonObject2).has("offset") ? parseVector(jsonObject2, "offset") : null;
          final ArrayList<TranslationKeyframe> list2 = new ArrayList<TranslationKeyframe>();
          if ((jsonObject2).has("samples")) {
            final JsonArray asJsonArray2 = (jsonObject2).getAsJsonArray("samples");
            if (offset != null || (asJsonArray2).size() < 2 || (asJsonArray2).size() > 2048) {
              throw new IllegalArgumentException();
            }
            double n3 = Double.NEGATIVE_INFINITY;
            final Iterator iterator3 = (asJsonArray2).iterator();
            while ((iterator3).hasNext()) {
              final JsonObject asJsonObject2;
              final JsonObject jsonObject3 =
                  asJsonObject2 = ((JsonElement) (iterator3).next()).getAsJsonObject();
              final double number4 = number(jsonObject3, "time");
              if (number4 < number || number4 > number2 || number4 <= n3) {
                throw new IllegalArgumentException();
              }
              (list2).add(new TranslationKeyframe(number4, parseVector(jsonObject3, "offset")));
              n3 = number4;
            }
            if (((list2).get(0)).time() != number
                || ((list2).get((list2).size() - 1)).time() != number2) {
              throw new IllegalArgumentException();
            }
          } else if (offset == null) {
            throw new IllegalArgumentException();
          }
          ((ArrayList<TrailSettings>) list)
              .add(
                  new TrailSettings(
                      number,
                      number2,
                      number3,
                      offset,
                      (List<TranslationKeyframe>) List.copyOf((Collection<?>) (Collection) list2)));
          n2 = number2;
        }
        (hashMap).put((entry).getKey(), List.copyOf((Collection<?>) (Collection) list));
      }
    }
    return (Map<String, List<TrailSettings>>) Map.copyOf((Map<?, ?>) (Map) hashMap);
  }

  private static float clampUnit(final double b) {
    final float n = (float) Math.max(0.0, Math.min(1.0, b));
    return n * n * (3.0f - 2.0f * n);
  }

  public Vector3f sampleOffset(
      final AnimationSnapshot animationSnapshot,
      final FirstPersonHandPose firstPersonHandPose,
      final Vector3f vector3f) {
    return this.sampleHandOffset(animationSnapshot, firstPersonHandPose, vector3f, true);
  }

  private static Vector3f vectorOrDefault(
      final JsonObject jsonObject, final String s, final float n) {
    final JsonArray asJsonArray = (jsonObject).getAsJsonArray(s);
    if ((asJsonArray).size() != 3) {
      throw new IllegalArgumentException();
    }
    final Vector3f vector3f =
        new Vector3f(
            (float) finiteNumber((asJsonArray).get(0)),
            (float) finiteNumber((asJsonArray).get(1)),
            (float) finiteNumber((asJsonArray).get(2)));
    if ((vector3f).isFinite() && (vector3f).lengthSquared() <= n * n) {
      return vector3f;
    }
    throw new IllegalArgumentException();
  }

  private static double number(final JsonObject jsonObject, final String s) {
    return finiteNumber((jsonObject).get(s));
  }
}

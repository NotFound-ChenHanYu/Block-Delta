//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public final class SkeletonAnimationTiming {
  public final int[] parentIndices;
  private final Map<String, TimeSamples> timeSamplesByName;
  public final String resourcePath;

  public static SkeletonAnimationTiming read(
      final InputStream in, final SkeletonMeshData skeletonMeshData) throws IOException {
    if (in == null) {
      return null;
    }
    try {
      try {
        final InputStreamReader inputStreamReader =
            new InputStreamReader(in, StandardCharsets.UTF_8);
        try {
          final JsonObject asJsonObject;
          final JsonObject jsonObject =
              asJsonObject = (JsonParser.parseReader((Reader) inputStreamReader)).getAsJsonObject();
          if (((jsonObject).get("formatVersion")).getAsInt() != 1) {
            throw new IOException("Invalid mechanical animation version");
          }
          final String asString;
          final String s = asString = ((jsonObject).get("loop")).getAsString();
          if (!(s).matches("[a-z0-9_]+")) {
            throw new IOException("Invalid mechanical loop");
          }
          final JsonArray asJsonArray = (jsonObject).getAsJsonArray("bones");
          if ((asJsonArray).isEmpty() || (asJsonArray).size() > (skeletonMeshData).boneCount()) {
            throw new IOException("Invalid mechanical bone count");
          }
          final int[] array = new int[(asJsonArray).size()];
          final HashSet set = new HashSet();
          for (int i = 0; i < array.length; ++i) {
            int j = -1;
            for (int k = 0; k < (skeletonMeshData).boneCount(); ++k) {
              if (((skeletonMeshData).boneName(k)).equals(((asJsonArray).get(i)).getAsString())) {
                j = k;
              }
            }
            if (j < 0 || (skeletonMeshData).parentBone(j) < 0 || !(set).add(Integer.valueOf(j))) {
              throw new IOException("Invalid mechanical bone");
            }
            array[i] = j;
          }
          final HashMap<String, TimeSamples> hashMap = new HashMap<String, TimeSamples>();
          final Iterator iterator =
              ((Set) ((jsonObject).getAsJsonObject("clips")).entrySet()).iterator();
          while ((iterator).hasNext()) {
            final Map.Entry entry = (Map.Entry) (iterator).next();
            if (!((String) (entry).getKey()).matches("[a-z0-9_]+")) {
              throw new IOException("Invalid mechanical clip");
            }
            final JsonObject asJsonObject2;
            final JsonObject jsonObject2 =
                asJsonObject2 = ((JsonElement) (entry).getValue()).getAsJsonObject();
            final double asDouble = ((jsonObject2).get("sampleRate")).getAsDouble();
            final JsonArray asJsonArray2 = (jsonObject2).getAsJsonArray("phase");
            if (!Double.isFinite(asDouble)
                || asDouble <= 0.0
                || asDouble > 2000.0
                || (asJsonArray2).size() < 2
                || (asJsonArray2).size() > 36000) {
              throw new IOException("Invalid mechanical phase timing");
            }
            final double[] times = new double[(asJsonArray2).size()];
            for (int l = 0; l < times.length; ++l) {
              times[l] = ((asJsonArray2).get(l)).getAsDouble();
              if (!Double.isFinite(times[l])
                  || times[l] < 0.0
                  || times[l] > 3600.0
                  || (l > 0 && times[l] < times[l - 1])) {
                throw new IOException("Invalid mechanical phase");
              }
            }
            ((Map<String, TimeSamples>) hashMap)
                .put((String) (entry).getKey(), new TimeSamples(asDouble, times));
          }
          final SkeletonAnimationTiming skeletonAnimationTiming =
              new SkeletonAnimationTiming(s, array, hashMap);
          (inputStreamReader).close();
          if (in != null) {
            (in).close();
          }
          return skeletonAnimationTiming;
        } catch (final Throwable t) {
          try {
            (inputStreamReader).close();
          } catch (final Throwable t2) {
            (t).addSuppressed(t2);
          }
          throw t;
        }
      } catch (final Throwable t3) {
        if (in != null) {
          try {
            (in).close();
          } catch (final Throwable t4) {
            (t3).addSuppressed(t4);
          }
        }
        throw t3;
      }
    } catch (final IllegalArgumentException | IllegalStateException | NullPointerException cause) {
      throw new IOException("Invalid mechanical animation", (Throwable) cause);
    }
  }

  public double duration(final String s, final double n) {
    final TimeSamples timeSamples =
        (this.timeSamplesByName).get((s).startsWith("prone_") ? (s).substring(6) : s);
    if (timeSamples == null) {
      return Math.max(0.0, n);
    }
    final double b = Math.max(0.0, n) * (timeSamples).rate();
    final int n2 = (int) Math.min((timeSamples).times().length - 1, b);
    return (timeSamples).times()[n2]
        + ((timeSamples).times()[Math.min(n2 + 1, (timeSamples).times().length - 1)]
                - (timeSamples).times()[n2])
            * Math.min(1.0, b - (double) n2);
  }

  private SkeletonAnimationTiming(
      final String resourcePath, final int[] parentIndices, final Map<String, TimeSamples> map) {
    this.resourcePath = resourcePath;
    this.parentIndices = parentIndices;
    this.timeSamplesByName = Map.copyOf((Map<? extends String, ? extends TimeSamples>) (Map) map);
  }
}

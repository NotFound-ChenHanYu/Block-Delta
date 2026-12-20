//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record PalmRigSettings(
    float rightPalmLengthMeters,
    float leftPalmLengthMeters,
    Vector3f rightPalmOffset,
    Vector3f leftPalmOffset) {
  private static final Vector3f DEFAULT_LEFT_PALM_OFFSET;
  private static final Vector3f DEFAULT_RIGHT_PALM_OFFSET;

  public Vector3f palmPosition(final Matrix4f matrix4f, final boolean b) {
    return (matrix4f)
        .transformPosition(
            (Vector3fc) (b ? this.rightPalmOffset : this.leftPalmOffset), new Vector3f());
  }

  private static Vector3f parseVector(final JsonObject jsonObject, final String s) {
    if (!(jsonObject).has(s) || !((jsonObject).getAsJsonObject(s)).has("palmOffset")) {
      return null;
    }
    final JsonArray asJsonArray = ((jsonObject).getAsJsonObject(s)).getAsJsonArray("palmOffset");
    if ((asJsonArray).size() != 3) {
      throw new IllegalArgumentException("无效手掌偏移");
    }
    return new Vector3f(
        ((asJsonArray).get(0)).getAsFloat(),
        ((asJsonArray).get(1)).getAsFloat(),
        ((asJsonArray).get(2)).getAsFloat());
  }

  private static Vector3f normalizedOrDefault(final Vector3f vector3f, final Vector3f vector3f2) {
    if (vector3f == null) {
      return new Vector3f((Vector3fc) vector3f2);
    }
    if ((vector3f).isFinite()
        && (vector3f).lengthSquared() >= 1.0E-6f
        && (vector3f).lengthSquared() <= 0.09f) {
      return new Vector3f((Vector3fc) vector3f);
    }
    throw new IllegalArgumentException("无效手掌偏移");
  }

  public Vector3f leftPalmOffset() {
    return new Vector3f((Vector3fc) this.leftPalmOffset);
  }

  public float leftPalmLengthMeters() {
    return this.leftPalmLengthMeters;
  }

  static {
    DEFAULT_RIGHT_PALM_OFFSET = new Vector3f(-0.07459683f, -0.01210031f, 0.01639169f);
    DEFAULT_LEFT_PALM_OFFSET = new Vector3f(0.07459683f, 0.01210031f, -0.01639187f);
  }

  public Vector3f rightPalmOffset() {
    return new Vector3f((Vector3fc) this.rightPalmOffset);
  }

  public PalmRigSettings(final float rightPalmLengthMeters, final float leftPalmLengthMeters) {
    this(rightPalmLengthMeters, leftPalmLengthMeters, null, null);
  }

  public float rightPalmLengthMeters() {
    return this.rightPalmLengthMeters;
  }

  public static PalmRigSettings read(final InputStream in) throws IOException {
    if (in == null) {
      return new PalmRigSettings(0.10378361f, 0.10378351f);
    }
    try {
      final InputStreamReader inputStreamReader = new InputStreamReader(in, StandardCharsets.UTF_8);
      try {
        final JsonObject asJsonObject;
        final JsonObject jsonObject =
            asJsonObject = (JsonParser.parseReader((Reader) inputStreamReader)).getAsJsonObject();
        final PalmRigSettings palmRigSettings =
            new PalmRigSettings(
                ((jsonObject).get("rightPalmLengthMeters")).getAsFloat(),
                ((jsonObject).get("leftPalmLengthMeters")).getAsFloat(),
                parseVector(jsonObject, "right"),
                parseVector(jsonObject, "left"));
        (inputStreamReader).close();
        return palmRigSettings;
      } catch (final Throwable t) {
        try {
          (inputStreamReader).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final RuntimeException cause) {
      throw new IOException("武器握持参数无效", cause);
    }
  }

  public float palmLength(final boolean b) {
    return b ? this.rightPalmLengthMeters : this.leftPalmLengthMeters;
  }

  public PalmRigSettings {
    for (final float f : new float[] {rightPalmLengthMeters, leftPalmLengthMeters}) {
      if (!Float.isFinite(f) || f <= 0.0f || f > 0.3f) {
        throw new IllegalArgumentException("无效手掌长度");
      }
    }
    rightPalmOffset =
        normalizedOrDefault(rightPalmOffset, PalmRigSettings.DEFAULT_RIGHT_PALM_OFFSET);
    leftPalmOffset = normalizedOrDefault(leftPalmOffset, PalmRigSettings.DEFAULT_LEFT_PALM_OFFSET);
  }
}

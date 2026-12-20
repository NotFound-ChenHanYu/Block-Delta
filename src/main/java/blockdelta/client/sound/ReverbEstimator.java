//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.client.AcousticRayTracer;
import blockdelta.common.world.Vector3dValue;

public final class ReverbEstimator {
  public static final int REVERB_RAY_COUNT;
  public static final int OCCLUSION_RAY_COUNT;
  private static final double RAY_DISTANCE = 12.0;
  private static final Vector3dValue[] vector3dValues;

  public static boolean isFinite(final float f) {
    return Float.isFinite(f) && f >= 0.0f && f <= 1.0f;
  }

  public static AcousticFilterParameters estimateFilter(
      final Vector3dValue vector3dValue,
      final Vector3dValue vector3dValue2,
      final ReverbParameters reverbParameters,
      final AcousticRayTracer acousticRayTracer,
      final boolean b) {
    final double n = (vector3dValue2).x() - (vector3dValue).x();
    final double n2 = (vector3dValue2).z() - (vector3dValue).z();
    final double sqrt = Math.sqrt(n * n + n2 * n2);
    final Vector3dValue vector3dValue3 =
        (sqrt < 0.001)
            ? new Vector3dValue(0.18, 0.0, 0.0)
            : new Vector3dValue(-n2 / sqrt * 0.18, 0.0, n / sqrt * 0.18);
    double n3 = 0.0;
    for (int i = -1; i <= 1; ++i) {
      final AcousticRayResult trace =
          (acousticRayTracer).trace(vector3dValue, (vector3dValue2).add((vector3dValue3).scale(i)));
      n3 += ((trace == null) ? 1.0 : ((double) (trace).transmission()));
    }
    double b2 = n3 / 3.0;
    if (b) {
      b2 *= 0.45;
    }
    return new AcousticFilterParameters(
        (float) Math.max(0.06, b2),
        (float) Math.max(0.04, b2 * b2),
        (reverbParameters).wetGain(),
        (reverbParameters).decaySeconds());
  }

  public static ReverbParameters estimateReverb(
      final Vector3dValue vector3dValue, final AcousticRayTracer acousticRayTracer) {
    int n = 0;
    double n2 = 0.0;
    double n3 = 0.0;
    final Vector3dValue[] vector3dValues = ReverbEstimator.vector3dValues;
    for (int length = vector3dValues.length, i = 0; i < length; ++i) {
      final AcousticRayResult trace =
          (acousticRayTracer)
              .trace(vector3dValue, (vector3dValue).add((vector3dValues[i]).scale(12.0)));
      if (trace != null) {
        ++n;
        n2 += Math.min(12.0, (trace).distance());
        n3 += (trace).reflectivity();
      }
    }
    if (n == 0) {
      return ReverbParameters.reverbParameters;
    }
    final double n4 = n / 6.0;
    final double n5 = n3 / n;
    return new ReverbParameters(
        (float) (Math.max(0.0, (n4 - 0.25) / 0.75) * n5 * 0.28),
        (float) Math.max(0.2, Math.min(2.8, 0.2 + n2 / n * n4 * n5 * 0.22)));
  }

  static {
    REVERB_RAY_COUNT = 6;
    OCCLUSION_RAY_COUNT = 3;
    vector3dValues =
        new Vector3dValue[] {
          new Vector3dValue(1.0, 0.0, 0.0),
          new Vector3dValue(-1.0, 0.0, 0.0),
          new Vector3dValue(0.0, 1.0, 0.0),
          new Vector3dValue(0.0, -1.0, 0.0),
          new Vector3dValue(0.0, 0.0, 1.0),
          new Vector3dValue(0.0, 0.0, -1.0)
        };
  }

  private ReverbEstimator() {}
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import java.util.List;

public record ScalarCurve(List<ScalarKeyframe> keys, float fallback) {
  public float sample(final double n) {
    if ((this.keys).isEmpty()) {
      return this.fallback;
    }
    if (n <= ((this.keys).get(0)).time()) {
      return ((this.keys).get(0)).value();
    }
    int i = 1;
    while (i < (this.keys).size()) {
      final ScalarKeyframe scalarKeyframe = (this.keys).get(i);
      if (n > (scalarKeyframe).time()) {
        ++i;
      } else {
        if (n == (scalarKeyframe).time()) {
          return (scalarKeyframe).value();
        }
        final ScalarKeyframe scalarKeyframe2 = (this.keys).get(i - 1);
        final double n2 = (scalarKeyframe).time() - (scalarKeyframe2).time();
        if (n2 <= 0.0) {
          return (scalarKeyframe).value();
        }
        final float n3 = (float) ((n - (scalarKeyframe2).time()) / n2);
        if (((scalarKeyframe2).interpolation()).equals("RCIM_Constant")) {
          return (scalarKeyframe2).value();
        }
        if (((scalarKeyframe2).interpolation()).equals("RCIM_Cubic")) {
          final float n4 = n3 * n3;
          final float n5 = n4 * n3;
          return (2.0f * n5 - 3.0f * n4 + 1.0f) * (scalarKeyframe2).value()
              + (n5 - 2.0f * n4 + n3) * (float) n2 * (scalarKeyframe2).leave()
              + (-2.0f * n5 + 3.0f * n4) * (scalarKeyframe).value()
              + (n5 - n4) * (float) n2 * (scalarKeyframe).arrive();
        }
        return (scalarKeyframe2).value()
            + ((scalarKeyframe).value() - (scalarKeyframe2).value()) * n3;
      }
    }
    return ((this.keys).get((this.keys).size() - 1)).value();
  }

  public List<ScalarKeyframe> keys() {
    return this.keys;
  }

  public float fallback() {
    return this.fallback;
  }
}

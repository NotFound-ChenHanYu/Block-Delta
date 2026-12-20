//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import java.util.List;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record TrailSettings(
    double start, double end, double fade, Vector3f offset, List<TranslationKeyframe> samples) {
  public double fade() {
    return this.fade;
  }

  public Vector3f sampleOffset(final double n) {
    if (this.offset != null) {
      return this.offset;
    }
    int n2 = 0;
    int n3 = (this.samples).size() - 1;
    while (n3 - n2 > 1) {
      final int n4 = n2 + n3 >>> 1;
      if (n < ((this.samples).get(n4)).time()) {
        n3 = n4;
      } else {
        n2 = n4;
      }
    }
    final TranslationKeyframe translationKeyframe = (this.samples).get(n2);
    final TranslationKeyframe translationKeyframe2 = (this.samples).get(n3);
    return (new Vector3f((Vector3fc) (translationKeyframe).offset()))
        .lerp(
            (Vector3fc) (translationKeyframe2).offset(),
            (float)
                Math.max(
                    0.0,
                    Math.min(
                        1.0,
                        (n - (translationKeyframe).time())
                            / ((translationKeyframe2).time() - (translationKeyframe).time()))));
  }

  public double start() {
    return this.start;
  }

  public List<TranslationKeyframe> samples() {
    return this.samples;
  }

  public double end() {
    return this.end;
  }

  public Vector3f offset() {
    return this.offset;
  }
}

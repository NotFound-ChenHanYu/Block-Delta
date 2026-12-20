//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Vector3f;

public record TranslationKeyframe(double time, Vector3f offset) {
  public Vector3f offset() {
    return this.offset;
  }

  public double time() {
    return this.time;
  }
}

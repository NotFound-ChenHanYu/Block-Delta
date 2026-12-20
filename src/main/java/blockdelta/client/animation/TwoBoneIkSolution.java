//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public record TwoBoneIkSolution(
    Vector3f start,
    Vector3f middle,
    Vector3f end,
    Quaternionf upperRotation,
    Quaternionf lowerRotation) {
  public Vector3f middle() {
    return this.middle;
  }

  public Vector3f start() {
    return this.start;
  }

  public Quaternionf upperRotation() {
    return this.upperRotation;
  }

  public Quaternionf lowerRotation() {
    return this.lowerRotation;
  }

  public Vector3f end() {
    return this.end;
  }
}

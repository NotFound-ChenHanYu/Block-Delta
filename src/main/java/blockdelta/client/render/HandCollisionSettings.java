//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import org.joml.Vector3f;

public record HandCollisionSettings(
    Vector3f reference, Vector3f offset, double fullDistance, double releaseDistance) {
  public Vector3f offset() {
    return this.offset;
  }

  public double releaseDistance() {
    return this.releaseDistance;
  }

  public Vector3f reference() {
    return this.reference;
  }

  public double fullDistance() {
    return this.fullDistance;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Vector3f;

public record BoneChannel(String name, Vector3f pivot, int offset) {
  public Vector3f pivot() {
    return this.pivot;
  }

  public int offset() {
    return this.offset;
  }

  public String name() {
    return this.name;
  }
}

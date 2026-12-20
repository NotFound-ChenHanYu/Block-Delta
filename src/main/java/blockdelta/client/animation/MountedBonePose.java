//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;

public record MountedBonePose(Matrix4f mount, BonePose bones) {
  public BonePose bones() {
    return this.bones;
  }

  public Matrix4f mount() {
    return this.mount;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;

public record SkeletonBone(String name, int parent, BoneTransform bind, Matrix4f inverseBind) {
  public int parent() {
    return this.parent;
  }

  public Matrix4f inverseBind() {
    return this.inverseBind;
  }

  public String name() {
    return this.name;
  }

  public BoneTransform bind() {
    return this.bind;
  }
}

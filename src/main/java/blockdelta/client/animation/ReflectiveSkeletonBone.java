//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ReflectiveSkeletonBone {
  public ReflectiveSkeletonBone reflectiveSkeletonBone;
  public int hierarchyDepth;
  public final String name;
  public final int poseArrayOffset;
  public final Vector3f bindRotation;
  public final Quaternionf rotation;
  public final Vector3f bindPivot;
  public PlayerBone playerBone;

  public ReflectiveSkeletonBone(
      final int poseArrayOffset,
      final String name,
      final Vector3f bindPivot,
      final Vector3f bindRotation) {
    this.rotation = new Quaternionf();
    this.poseArrayOffset = poseArrayOffset;
    this.name = name;
    this.bindPivot = bindPivot;
    this.bindRotation = bindRotation;
  }
}

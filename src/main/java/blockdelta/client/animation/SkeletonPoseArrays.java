//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SkeletonPoseArrays {
  public final Quaternionf[] rotations;
  public final Vector3f[] scales;
  public final Vector3f[] translations;

  public SkeletonPoseArrays(final int n) {
    this.translations = new Vector3f[n];
    this.rotations = new Quaternionf[n];
    this.scales = new Vector3f[n];
  }
}

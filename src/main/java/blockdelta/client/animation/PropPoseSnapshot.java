//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import java.util.Map;

public final class PropPoseSnapshot {
  public final Map<String, MountedBonePose> propPoses;
  private final Map<String, MountedBonePose> mirroredPropPoses;

  public PropPoseSnapshot(
      final Map<String, MountedBonePose> propPoses,
      final Map<String, MountedBonePose> mirroredPropPoses) {
    this.propPoses = propPoses;
    this.mirroredPropPoses = mirroredPropPoses;
  }

  public PropPoseSnapshot copy() {
    return new PropPoseSnapshot(this.mirroredPropPoses, this.propPoses);
  }
}

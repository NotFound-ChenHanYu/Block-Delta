//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record PoseTransition(PlayerPose from, float progress, PropPoseSnapshot snapshot) {
  public PoseTransition {
    if (from == null || !Float.isFinite(progress) || progress < 0.0f || progress > 1.0f) {
      throw new IllegalArgumentException("挂件收尾姿态无效");
    }
  }
}

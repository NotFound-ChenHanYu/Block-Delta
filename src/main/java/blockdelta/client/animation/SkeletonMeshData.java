//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.MeshLevelOfDetail;
import blockdelta.client.model.SkinnedMesh;
import blockdelta.common.config.RenderQuality;
import java.util.Collection;
import java.util.List;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class SkeletonMeshData {
  private final Vector3f boundsMin;
  private final Vector3f boundsMax;
  private final MeshLevelOfDetail levelOfDetail;
  public final SkeletonBone[] bones;
  public final int[] jointIndices;
  private final List<SkinnedMesh> alternateMeshes;

  public int boneCount() {
    return this.bones.length;
  }

  public Vector3f boundsMax() {
    return new Vector3f((Vector3fc) this.boundsMax);
  }

  public Vector3f boundsMin() {
    return new Vector3f((Vector3fc) this.boundsMin);
  }

  public int parentBone(final int n) {
    return (this.bones[n]).parent();
  }

  public List<SkinnedMesh> meshes() {
    final RenderQuality next = RenderQuality.current();
    return (this.levelOfDetail != null && next != RenderQuality.VERY_HIGH)
        ? (this.levelOfDetail).meshesForQuality(next)
        : this.alternateMeshes;
  }

  public SkeletonMeshData(
      final List<SkinnedMesh> list,
      final Vector3f vector3f,
      final Vector3f vector3f2,
      final SkeletonBone[] boneCount,
      final int[] jointIndices,
      final MeshLevelOfDetail levelOfDetail) {
    this.alternateMeshes = List.copyOf((Collection<? extends SkinnedMesh>) (Collection) list);
    this.boundsMin = new Vector3f((Vector3fc) vector3f);
    this.boundsMax = new Vector3f((Vector3fc) vector3f2);
    this.bones = boneCount;
    this.jointIndices = jointIndices;
    this.levelOfDetail = levelOfDetail;
  }

  public int[] boneParents() {
    return this.jointIndices.clone();
  }

  public List<SkinnedMesh> alternateMeshes() {
    return this.alternateMeshes;
  }

  public String boneName(final int n) {
    return (this.bones[n]).name();
  }
}

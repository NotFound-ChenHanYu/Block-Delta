//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.SkeletonMeshData;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix4f;

public final class CpuMeshSkinner {
  private static List<RenderMesh> skinMeshes(final List<SkinnedMesh> list, final Matrix4f[] array) {
    final MeshSkinningContext skinningContext = createSkinningContext(array);
    final ArrayList coll = new ArrayList(list.size());
    final Iterator iterator = list.iterator();
    while (iterator.hasNext()) {
      coll.add(skinningContext.skin((SkinnedMesh) iterator.next()));
    }
    return List.copyOf(coll);
  }

  public static List<RenderMesh> skinPrimaryMeshes(
      final SkeletonMeshData skeletonMeshData, final Matrix4f[] array) {
    return skinMeshes(skeletonMeshData.alternateMeshes(), array);
  }

  public static List<RenderMesh> skinAlternateMeshes(
      final SkeletonMeshData skeletonMeshData, final Matrix4f[] array) {
    return skinMeshes(skeletonMeshData.meshes(), array);
  }

  public static MeshSkinningContext createSkinningContext(final Matrix4f[] array) {
    return new MeshSkinningContext(array);
  }

  private CpuMeshSkinner() {}
}

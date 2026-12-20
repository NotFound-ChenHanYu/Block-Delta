//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.LimbTrackPair;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;

public final class ModelPartMeshExtractor {
  private static final Map<ModelPart, Optional<LimbTrackPair>> splitMeshCache;
  private static final Map<ModelPart, Optional<LimbTrackPair>> defaultMeshCache;

  static {
    splitMeshCache = new WeakHashMap<ModelPart, Optional<LimbTrackPair>>();
    defaultMeshCache = new WeakHashMap<ModelPart, Optional<LimbTrackPair>>();
  }

  public static LimbTrackPair extractLimbMeshes(final ModelPart key) {
    return ModelPartMeshExtractor.defaultMeshCache
        .computeIfAbsent(key, modelPart -> Optional.ofNullable(extractDefaultLimbMeshes(modelPart)))
        .orElse(null);
  }

  private static LimbTrackPair extractDefaultLimbMeshes(final ModelPart modelPart) {
    final MeshCapturingVertexConsumer meshCapturingVertexConsumer =
        new MeshCapturingVertexConsumer();
    final PoseStack.Pose last = new PoseStack().last();
    final int[] array = {0};
    final boolean[] array2 = {false};
    modelPart.visit(
        new PoseStack(),
        (pose2, s, n, cube) -> {
          if (!s.isEmpty() || cube.getClass() != ModelPart.Cube.class) {
            array2[0] = true;
          } else {
            final int n2 = 0;
            ++array[n2];
            cube.compile(last, (VertexConsumer) meshCapturingVertexConsumer, 0, 0, -1);
          }
        });
    if (array2[0] || array[0] != 1 || meshCapturingVertexConsumer.meshFaces.size() != 6) {
      return null;
    }
    float min = Float.POSITIVE_INFINITY;
    float max = Float.NEGATIVE_INFINITY;
    final Iterator<MeshFace> iterator = meshCapturingVertexConsumer.meshFaces.iterator();
    while (iterator.hasNext()) {
      for (final TexturedVertex texturedVertex : (iterator.next()).vertices()) {
        min = Math.min(min, texturedVertex.y());
        max = Math.max(max, texturedVertex.y());
      }
    }
    if (min > 0.0f || min < -0.125f || max < 0.75f || max > 0.875f) {
      return null;
    }
    return LimbMeshSplitter.splitDefault(meshCapturingVertexConsumer.meshFaces);
  }

  public static LimbTrackPair extractLimbMeshes(final ModelPart key, final boolean b) {
    return ModelPartMeshExtractor.splitMeshCache
        .computeIfAbsent(key, modelPart -> Optional.ofNullable(splitLimbMeshes(modelPart, b)))
        .orElse(null);
  }

  private static LimbTrackPair splitLimbMeshes(final ModelPart modelPart, final boolean b) {
    final MeshCapturingVertexConsumer meshCapturingVertexConsumer =
        new MeshCapturingVertexConsumer();
    final PoseStack.Pose pose = new PoseStack().last();
    modelPart.visit(
        new PoseStack(),
        (pose2, s, n, cube) -> {
          if (s.isEmpty()) {
            cube.compile(pose, (VertexConsumer) meshCapturingVertexConsumer, 0, 0, -1);
          }
        });
    if (meshCapturingVertexConsumer.meshFaces.isEmpty()) {
      return null;
    }
    float min = Float.POSITIVE_INFINITY;
    float max = Float.NEGATIVE_INFINITY;
    final Iterator<MeshFace> iterator = meshCapturingVertexConsumer.meshFaces.iterator();
    while (iterator.hasNext()) {
      for (final TexturedVertex texturedVertex : (iterator.next()).vertices()) {
        min = Math.min(min, texturedVertex.x());
        max = Math.max(max, texturedVertex.x());
      }
    }
    final float centerX = (min + max) * 0.5f;
    final ArrayList<MeshFace> list = new ArrayList<>();
    for (final MeshFace meshFace : meshCapturingVertexConsumer.meshFaces) {
      list.add(
          new MeshFace(
              meshFace.vertices().stream()
                  .map(vertex ->
                      new TexturedVertex(
                          vertex.x() - centerX, vertex.y(), vertex.z(), vertex.u(), vertex.v()))
                  .toList(),
              meshFace.nx(),
              meshFace.ny(),
              meshFace.nz()));
    }
    return LimbMeshSplitter.splitAtJoints(list, b ? -0.125f : 0.0f, b ? 0.25f : 0.375f);
  }

  private ModelPartMeshExtractor() {}
}

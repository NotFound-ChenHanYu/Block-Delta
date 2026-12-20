//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.LimbTrackPair;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class LimbMeshSplitter {
  private static List<TexturedVertex> clipVertices(
      final List<TexturedVertex> list, final float y, final boolean b) {
    final ArrayList list2 = new ArrayList();
    TexturedVertex texturedVertex = list.get(list.size() - 1);
    boolean b2 = b ? ((texturedVertex).y() <= y && true) : ((texturedVertex).y() >= y && true);
    final Iterator<TexturedVertex> iterator = list.iterator();
    while (iterator.hasNext()) {
      final TexturedVertex texturedVertex2 = iterator.next();
      final boolean b3 = b ? ((texturedVertex2).y() <= y) : ((texturedVertex2).y() >= y);
      if (b3 != b2) {
        final float n = (y - (texturedVertex).y()) / ((texturedVertex2).y() - (texturedVertex).y());
        ((List) list2)
            .add(
                new TexturedVertex(
                    intersectPlane((texturedVertex).x(), (texturedVertex2).x(), n),
                    y,
                    intersectPlane((texturedVertex).z(), (texturedVertex2).z(), n),
                    intersectPlane((texturedVertex).u(), (texturedVertex2).u(), n),
                    intersectPlane((texturedVertex).v(), (texturedVertex2).v(), n)));
      }
      if (b3) {
        ((List) list2).add(texturedVertex2);
      }
      texturedVertex = texturedVertex2;
      b2 = b3;
    }
    return list2;
  }

  public static LimbTrackPair splitAtJoints(
      final List<MeshFace> list, final float n, final float n2) {
    return splitMeshes(list, n, n2, 0.0f);
  }

  private LimbMeshSplitter() {}

  private static LimbTrackPair splitMeshes(
      final List<MeshFace> list, final float f, final float f2, final float n) {
    if (Float.isFinite(f) && Float.isFinite(f2) && f2 > f && !list.isEmpty()) {
      final MeshBuilder meshBuilder = new MeshBuilder();
      final MeshBuilder meshBuilder2 = new MeshBuilder();
      MeshFace meshFace = null;
      MeshFace meshFace2 = null;
      final Iterator<MeshFace> iterator = list.iterator();
      while (iterator.hasNext()) {
        final MeshFace meshFace3 = iterator.next();
        (meshBuilder)
            .appendPolygon(
                clipVertices((meshFace3).vertices(), f2 + n, true),
                (meshFace3).nx(),
                (meshFace3).ny(),
                (meshFace3).nz(),
                f);
        (meshBuilder2)
            .appendPolygon(
                clipVertices((meshFace3).vertices(), f2 - n, false),
                (meshFace3).nx(),
                (meshFace3).ny(),
                (meshFace3).nz(),
                f2);
        if ((meshFace3).ny() < -0.5f) {
          meshFace = meshFace3;
        }
        if ((meshFace3).ny() > 0.5f) {
          meshFace2 = meshFace3;
        }
      }
      if (meshFace2 != null) {
        (meshBuilder)
            .appendPolygon(filterVertices((meshFace2).vertices(), f2 + n), 0.0f, 1.0f, 0.0f, f);
      }
      if (meshFace != null) {
        (meshBuilder2)
            .appendPolygon(filterVertices((meshFace).vertices(), f2 - n), 0.0f, -1.0f, 0.0f, f2);
      }
      return new LimbTrackPair((meshBuilder).build(), (meshBuilder2).build());
    }
    throw new IllegalArgumentException("无效肢体切分范围");
  }

  private static List<TexturedVertex> filterVertices(
      final List<TexturedVertex> list, final float n) {
    return list.stream()
        .map(vertex -> new TexturedVertex(vertex.x(), n, vertex.z(), vertex.u(), vertex.v()))
        .toList();
  }

  public static LimbTrackPair splitDefault(final List<MeshFace> list) {
    return splitMeshes(list, 0.0f, 0.375f, 0.015625f);
  }

  private static float intersectPlane(final float n, final float n2, final float n3) {
    return n + (n2 - n) * n3;
  }
}

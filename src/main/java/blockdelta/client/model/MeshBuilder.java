//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class MeshBuilder {
  private final List<Float> positions;
  private final List<Float> normals;
  private final List<Float> textureCoordinates;
  private final List<Integer> triangleIndices;

  public MeshBuilder() {
    this.positions = new ArrayList<Float>();
    this.normals = new ArrayList<Float>();
    this.textureCoordinates = new ArrayList<Float>();
    this.triangleIndices = new ArrayList<Integer>();
  }

  public void appendPolygon(
      final List<TexturedVertex> list,
      final float f,
      final float f2,
      final float f3,
      final float n) {
    if (list.size() < 3) {
      return;
    }
    final int i = this.positions.size() / 3;
    final Iterator<TexturedVertex> iterator = list.iterator();
    while (iterator.hasNext()) {
      final TexturedVertex texturedVertex = iterator.next();
      this.positions.add(Float.valueOf((texturedVertex).x()));
      this.positions.add(Float.valueOf((texturedVertex).y() - n));
      this.positions.add(Float.valueOf((texturedVertex).z()));
      this.normals.add(Float.valueOf(f));
      this.normals.add(Float.valueOf(f2));
      this.normals.add(Float.valueOf(f3));
      this.textureCoordinates.add(Float.valueOf((texturedVertex).u()));
      this.textureCoordinates.add(Float.valueOf((texturedVertex).v()));
    }
    for (int n2 = 1; n2 + 1 < list.size(); ++n2) {
      this.triangleIndices.add(Integer.valueOf(i));
      this.triangleIndices.add(Integer.valueOf(i + n2));
      this.triangleIndices.add(Integer.valueOf(i + n2 + 1));
    }
  }

  public RenderMesh build() {
    return new RenderMesh(
        "skin",
        toFloatArray(this.positions),
        toFloatArray(this.normals),
        toFloatArray(this.textureCoordinates),
        (this.triangleIndices.stream().mapToInt(Integer::intValue)).toArray());
  }

  private static float[] toFloatArray(final List<Float> list) {
    final float[] array = new float[list.size()];
    for (int i = 0; i < array.length; ++i) {
      array[i] = Float.valueOf(Float.valueOf(list.get(i)));
    }
    return array;
  }
}

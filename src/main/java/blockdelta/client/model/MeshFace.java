//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import java.util.List;

public record MeshFace(List<TexturedVertex> vertices, float nx, float ny, float nz) {
  public float nx() {
    return this.nx;
  }

  public float nz() {
    return this.nz;
  }

  public MeshFace(
      final List<TexturedVertex> vertices, final float nx, final float ny, final float nz) {
    final List<TexturedVertex> copy = List.copyOf(vertices);
    if (copy.size() != 4 || !Float.isFinite(nx) || !Float.isFinite(ny) || !Float.isFinite(nz)) {
      throw new IllegalArgumentException("无效肢体表面");
    }
    this.vertices = copy;
    this.nx = nx;
    this.ny = ny;
    this.nz = nz;
  }

  public List<TexturedVertex> vertices() {
    return this.vertices;
  }

  public float ny() {
    return this.ny;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

public record TexturedVertex(float x, float y, float z, float u, float v) {
  public float y() {
    return this.y;
  }

  public float x() {
    return this.x;
  }

  public float u() {
    return this.u;
  }

  public TexturedVertex {
    if (!Float.isFinite(x)
        || !Float.isFinite(y)
        || !Float.isFinite(z)
        || !Float.isFinite(u)
        || !Float.isFinite(v)) {
      throw new IllegalArgumentException("无效肢体顶点");
    }
  }

  public float v() {
    return this.v;
  }

  public float z() {
    return this.z;
  }
}

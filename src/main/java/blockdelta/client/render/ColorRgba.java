//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

public record ColorRgba(float x, float y, float z, float w) {
  public float x() {
    return this.x;
  }

  public float z() {
    return this.z;
  }

  public ColorRgba {
    MaterialProperties.requireFinite(x, "x");
    MaterialProperties.requireFinite(y, "y");
    MaterialProperties.requireFinite(z, "z");
    MaterialProperties.requireFinite(w, "w");
  }

  public float w() {
    return this.w;
  }

  public float[] values() {
    return new float[] {this.x, this.y, this.z, this.w};
  }

  public float y() {
    return this.y;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

public record Vector3dValue(double x, double y, double z) {
  public double y() {
    return this.y;
  }

  public Vector3dValue scale(final double n) {
    return new Vector3dValue(this.x * n, this.y * n, this.z * n);
  }

  public Vector3dValue {
    if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
      throw new IllegalArgumentException("Invalid acoustic position");
    }
  }

  public double z() {
    return this.z;
  }

  public Vector3dValue add(final Vector3dValue vector3dValue) {
    return new Vector3dValue(
        this.x + (vector3dValue).x(), this.y + (vector3dValue).y(), this.z + (vector3dValue).z());
  }

  public double x() {
    return this.x;
  }
}

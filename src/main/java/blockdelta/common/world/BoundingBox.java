//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

import org.joml.Vector3d;

public record BoundingBox(
    double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
  public double maxX() {
    return this.maxX;
  }

  public double maxZ() {
    return this.maxZ;
  }

  public double minX() {
    return this.minX;
  }

  public double minY() {
    return this.minY;
  }

  public Vector3d corner(final int n) {
    return new Vector3d(
        ((n & 0x1) == 0x0) ? this.minX : this.maxX,
        ((n & 0x2) == 0x0) ? this.minY : this.maxY,
        ((n & 0x4) == 0x0) ? this.minZ : this.maxZ);
  }

  public double minZ() {
    return this.minZ;
  }

  public double maxY() {
    return this.maxY;
  }

  public BoundingBox {
    final double[] array = {minX, minY, minZ, maxX, maxY, maxZ};
    for (int length = array.length, i = 0; i < length; ++i) {
      if (!Double.isFinite(array[i])) {
        throw new IllegalArgumentException("无效碰撞边界");
      }
    }
    if (maxX < minX || maxY < minY || maxZ < minZ) {
      throw new IllegalArgumentException("碰撞边界顺序错误");
    }
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.world;

import blockdelta.common.weapon.MeleeAttackDefinition;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class MeleeAttackVolume {
  private final double halfWidth;
  private final double halfDepth;
  private final Vector3d center;
  private static final double EPSILON = 1.0E-8;
  private final Vector3d axisY;
  private final Vector3d axisZ;
  private final Vector3d axisX;
  private final double halfHeight;

  private Vector3d worldToLocal(final Vector3d vector3d) {
    return (((new Vector3d((Vector3dc) this.center)).fma((vector3d).x, (Vector3dc) this.axisX))
            .fma((vector3d).y, (Vector3dc) this.axisY))
        .fma((vector3d).z, (Vector3dc) this.axisZ);
  }

  public boolean intersects(final BoundingBox boundingBox) {
    final Vector3d sub =
        (new Vector3d(
                ((boundingBox).minX() + (boundingBox).maxX()) * 0.5,
                ((boundingBox).minY() + (boundingBox).maxY()) * 0.5,
                ((boundingBox).minZ() + (boundingBox).maxZ()) * 0.5))
            .sub((Vector3dc) this.center);
    final Vector3d vector3d =
        new Vector3d(
            ((boundingBox).maxX() - (boundingBox).minX()) * 0.5,
            ((boundingBox).maxY() - (boundingBox).minY()) * 0.5,
            ((boundingBox).maxZ() - (boundingBox).minZ()) * 0.5);
    final Vector3d[] array = {this.axisX, this.axisY, this.axisZ};
    final Vector3d[] array2 = {
      new Vector3d(1.0, 0.0, 0.0), new Vector3d(0.0, 1.0, 0.0), new Vector3d(0.0, 0.0, 1.0)
    };
    final Vector3d[] array3 = array;
    for (int length = array.length, i = 0; i < length; ++i) {
      if (this.intersectsTriangle(array3[i], sub, vector3d)) {
        return false;
      }
    }
    final Vector3d[] array4 = array2;
    for (int length2 = array2.length, j = 0; j < length2; ++j) {
      if (this.intersectsTriangle(array4[j], sub, vector3d)) {
        return false;
      }
    }
    final Vector3d[] array5 = array;
    for (int length3 = array.length, k = 0; k < length3; ++k) {
      final Vector3d vector3d2 = array5[k];
      final Vector3d[] array6 = array2;
      for (int length4 = array2.length, l = 0; l < length4; ++l) {
        final Vector3d cross = (new Vector3d((Vector3dc) vector3d2)).cross((Vector3dc) array6[l]);
        if ((cross).lengthSquared() > 1.0E-12 && this.intersectsTriangle(cross, sub, vector3d)) {
          return false;
        }
      }
    }
    return true;
  }

  public boolean contains(final double n, final double n2, final double n3) {
    final double n4 = n - (this.center).x;
    final double n5 = n2 - (this.center).y;
    final double n6 = n3 - (this.center).z;
    return Math.abs((this.axisX).dot(n4, n5, n6)) <= this.halfWidth + 1.0E-8
        && Math.abs((this.axisY).dot(n4, n5, n6)) <= this.halfHeight + 1.0E-8
        && Math.abs((this.axisZ).dot(n4, n5, n6)) <= this.halfDepth + 1.0E-8;
  }

  private void collectIntersections(
      final List<Vector3d> list,
      final BoundingBox boundingBox,
      final Vector3d vector3d,
      final Vector3d vector3d2,
      final boolean b) {
    final double[] array2;
    final double[] array = array2 = new double[] {0.0, 1.0};
    if (clipAxis(array, (vector3d).x, (vector3d2).x, (boundingBox).minX(), (boundingBox).maxX())
        && clipAxis(array, (vector3d).y, (vector3d2).y, (boundingBox).minY(), (boundingBox).maxY())
        && clipAxis(
            array, (vector3d).z, (vector3d2).z, (boundingBox).minZ(), (boundingBox).maxZ())) {
      final double[] array3 = array;
      for (int length = array.length, i = 0; i < length; ++i) {
        Vector3d vector3d3 =
            (new Vector3d((Vector3dc) vector3d)).lerp((Vector3dc) vector3d2, array3[i]);
        if (b) {
          vector3d3 = this.worldToLocal(vector3d3);
        }
        int n = 0;
        final Iterator<Vector3d> iterator = (list).iterator();
        while ((iterator).hasNext()) {
          if (((iterator).next()).distanceSquared((Vector3dc) vector3d3)
              <= 1.0000000000000001E-16) {
            n = 1;
            break;
          }
        }
        if (n == 0) {
          (list).add(vector3d3);
        }
      }
    }
  }

  private static boolean clipAxis(
      final double[] array, final double n, final double n2, final double n3, final double n4) {
    final double a = n2 - n;
    if (Math.abs(a) < 1.0E-12) {
      return n >= n3 - 1.0E-8 && n <= n4 + 1.0E-8;
    }
    final double n5 = (n3 - n) / a;
    final double n6 = (n4 - n) / a;
    array[0] = Math.max(array[0], Math.min(n5, n6));
    array[1] = Math.min(array[1], Math.max(n5, n6));
    return array[0] <= array[1];
  }

  public BoundingBox bounds() {
    final double n =
        Math.abs((this.axisX).x) * this.halfWidth
            + Math.abs((this.axisY).x) * this.halfHeight
            + Math.abs((this.axisZ).x) * this.halfDepth;
    final double n2 =
        Math.abs((this.axisX).y) * this.halfWidth
            + Math.abs((this.axisY).y) * this.halfHeight
            + Math.abs((this.axisZ).y) * this.halfDepth;
    final double n3 =
        Math.abs((this.axisX).z) * this.halfWidth
            + Math.abs((this.axisY).z) * this.halfHeight
            + Math.abs((this.axisZ).z) * this.halfDepth;
    return new BoundingBox(
        (this.center).x - n,
        (this.center).y - n2,
        (this.center).z - n3,
        (this.center).x + n,
        (this.center).y + n2,
        (this.center).z + n3);
  }

  private Vector3d localToWorld(final Vector3d vector3d) {
    (vector3d).sub((Vector3dc) this.center);
    return new Vector3d(
        (vector3d).dot((Vector3dc) this.axisX),
        (vector3d).dot((Vector3dc) this.axisY),
        (vector3d).dot((Vector3dc) this.axisZ));
  }

  private boolean intersectsTriangle(
      final Vector3d vector3d, final Vector3d vector3d2, final Vector3d vector3d3) {
    return Math.abs((vector3d).dot((Vector3dc) vector3d2))
        > Math.abs((vector3d).dot((Vector3dc) this.axisX)) * this.halfWidth
            + Math.abs((vector3d).dot((Vector3dc) this.axisY)) * this.halfHeight
            + Math.abs((vector3d).dot((Vector3dc) this.axisZ)) * this.halfDepth
            + (Math.abs((vector3d).x) * (vector3d3).x
                + Math.abs((vector3d).y) * (vector3d3).y
                + Math.abs((vector3d).z) * (vector3d3).z)
            + 1.0E-9;
  }

  public List<Vector3d> intersectionPoints(final BoundingBox boundingBox) {
    if (!this.intersects(boundingBox)) {
      return List.of();
    }
    final BoundingBox boundingBox2 =
        new BoundingBox(
            -this.halfWidth,
            -this.halfHeight,
            -this.halfDepth,
            this.halfWidth,
            this.halfHeight,
            this.halfDepth);
    final ArrayList list = new ArrayList();
    for (int i = 0; i < 8; ++i) {
      final Vector3d worldToLocal = this.worldToLocal((boundingBox2).corner(i));
      final Vector3d localToWorld = this.localToWorld((boundingBox).corner(i));
      for (int j = 1; j <= 4; j <<= 1) {
        if ((i & j) == 0x0) {
          this.collectIntersections(
              list,
              boundingBox,
              worldToLocal,
              this.worldToLocal((boundingBox2).corner(i | j)),
              false);
          this.collectIntersections(
              list,
              boundingBox2,
              localToWorld,
              this.localToWorld((boundingBox).corner(i | j)),
              true);
        }
      }
    }
    if ((list).isEmpty()) {
      return List.of();
    }
    final Vector3d e = new Vector3d();
    final Iterator iterator = (list).iterator();
    while ((iterator).hasNext()) {
      (e).add((Vector3dc) (Vector3d) (iterator).next());
    }
    (e).div((double) (list).size());
    final ArrayList list2 = new ArrayList<Vector3d>((list).size() + 1);
    ((ArrayList<Vector3dc>) list2).add((Vector3dc) e);
    final Iterator iterator2 = (list).iterator();
    while ((iterator2).hasNext()) {
      ((ArrayList<Vector3d>) list2).add(((Vector3d) (iterator2).next()).lerp((Vector3dc) e, 0.001));
    }
    return (List<Vector3d>) list2;
  }

  public MeleeAttackVolume(
      final Vector3d vector3d,
      final Vector3d vector3d2,
      final MeleeAttackDefinition meleeAttackDefinition) {
    if (!(vector3d).isFinite()
        || !(vector3d2).isFinite()
        || (vector3d2).lengthSquared() < 1.0E-12) {
      throw new IllegalArgumentException("无效攻击方向");
    }
    this.axisZ = (new Vector3d((Vector3dc) vector3d2)).normalize();
    this.axisX = new Vector3d((this.axisZ).z, 0.0, -(this.axisZ).x);
    if ((this.axisX).lengthSquared() < 1.0E-12) {
      (this.axisX).set(1.0, 0.0, 0.0);
    }
    (this.axisX).normalize();
    this.axisY = ((new Vector3d((Vector3dc) this.axisZ)).cross((Vector3dc) this.axisX)).normalize();
    this.center =
        (new Vector3d((Vector3dc) vector3d))
            .fma((meleeAttackDefinition).reach() * 0.5, (Vector3dc) this.axisZ);
    this.halfWidth = (meleeAttackDefinition).width() * 0.5 + (meleeAttackDefinition).radius();
    this.halfHeight = (meleeAttackDefinition).height() * 0.5 + (meleeAttackDefinition).radius();
    this.halfDepth = (meleeAttackDefinition).reach() * 0.5 + (meleeAttackDefinition).radius();
  }
}

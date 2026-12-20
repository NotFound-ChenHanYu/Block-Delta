//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.ModelJsonKeys;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ReflectiveArmPoseAdapter {
  private final Map<Object, ArmBindPair> armBindPairByName;
  private final Set<Object> unsupportedModels;
  private final ModelJsonKeys modelJsonKeys;

  public Matrix4f applyArmPose(
      final Object o,
      final boolean b,
      final Matrix4f matrix4f,
      final Matrix4f matrix4f2,
      final float f) {
    if (o == null
        || (this.unsupportedModels).contains(o)
        || !(matrix4f).isFinite()
        || !(matrix4f2).isFinite()
        || !Float.isFinite(f)
        || f <= 0.0f
        || f > 2.0f) {
      return null;
    }
    try {
      ArmBindPair bindPair = (this.armBindPairByName).get(o);
      if (bindPair == null) {
        bindPair = this.bindPair(o);
        (this.armBindPairByName).put(o, bindPair);
      }
      final InverseBoneBind inverseBoneBind = b ? (bindPair).right() : (bindPair).left();
      final Vector3f translation = (matrix4f).getTranslation(new Vector3f());
      final Vector3f translation2 = (matrix4f2).getTranslation(new Vector3f());
      final float distance = (translation).distance((Vector3fc) translation2);
      if (distance < 1.0E-4f) {
        return null;
      }
      final Matrix4f bindMatrix = bindMatrix(translation, translation2, matrix4f);
      if (bindMatrix == null) {
        return null;
      }
      final float n = distance / (inverseBoneBind).length();
      final Matrix4f mul =
          ((bindMatrix).scale(n * f, n, n * f)).mul((Matrix4fc) (inverseBoneBind).inverse());
      return (mul).isFinite() ? mul : null;
    } catch (final ReflectiveOperationException
        | IllegalArgumentException
        | ClassCastException
        | LinkageError reflectiveOperationException) {
      (this.unsupportedModels).add(o);
      return null;
    }
  }

  private ArmBindPair bindPair(final Object o) throws ReflectiveOperationException {
    final Class<?> class1;
    final Class<?> clazz = class1 = o.getClass();
    final Object invoke =
        (((Class<?>) clazz).getMethod((this.modelJsonKeys).poses(), (Class<?>[]) new Class[0]))
            .invoke(o, new Object[0]);
    final Object invoke2 =
        (((Class<?>) clazz).getMethod((this.modelJsonKeys).bones(), (Class<?>[]) new Class[0]))
            .invoke(o, new Object[0]);
    if (invoke instanceof final float[] array) {
      if (invoke2 instanceof final Map map) {
        if (!(map).isEmpty() && (map).size() <= 4096) {
          if (array.length == (map).size() * 12) {
            final IdentityHashMap identityHashMap = new IdentityHashMap();
            final Iterator iterator = ((map).values()).iterator();
            while ((iterator).hasNext()) {
              final Object next = (iterator).next();
              if (next == null) {
                throw new IllegalArgumentException("Missing first-person arm bone");
              }
              final Class<?> class2;
              final Class<?> clazz2 = class2 = next.getClass();
              final Field declaredField =
                  ((Class<?>) clazz2).getDeclaredField((this.modelJsonKeys).offset());
              (declaredField).setAccessible(true);
              final int int1 = (declaredField).getInt(next);
              if (int1 < 0 || int1 % 12 != 0 || int1 + 12 > array.length) {
                throw new IllegalArgumentException("Invalid first-person arm pose offset");
              }
              final Vector3f div =
                  (new Vector3f(
                          readFloat(next, (this.modelJsonKeys).pivotX()),
                          readFloat(next, (this.modelJsonKeys).pivotY()),
                          readFloat(next, (this.modelJsonKeys).pivotZ())))
                      .div(16.0f);
              if (!(div).isFinite()) {
                throw new IllegalArgumentException("Invalid first-person arm pivot");
              }
              ((Map) identityHashMap)
                  .put(
                      next,
                      new BoneChannel(
                          ((((String)
                                          (((Class<?>) clazz2)
                                                  .getMethod(
                                                      (this.modelJsonKeys).name(),
                                                      (Class<?>[]) new Class[0]))
                                              .invoke(next, new Object[0]))
                                      .replace("_", ""))
                                  .replace("-", ""))
                              .toLowerCase(Locale.ROOT),
                          div,
                          int1));
            }
            return new ArmBindPair(
                findArmBind(
                    (((Class<?>) clazz)
                            .getMethod((this.modelJsonKeys).rightHand(), (Class<?>[]) new Class[0]))
                        .invoke(o, new Object[0]),
                    identityHashMap,
                    array,
                    true),
                findArmBind(
                    (((Class<?>) clazz)
                            .getMethod((this.modelJsonKeys).leftHand(), (Class<?>[]) new Class[0]))
                        .invoke(o, new Object[0]),
                    identityHashMap,
                    array,
                    false));
          }
        }
      }
    }
    throw new IllegalArgumentException("Invalid first-person arm skeleton");
  }

  private static float readFloat(final Object obj, final String s)
      throws ReflectiveOperationException {
    return ((Number)
            (((Class<?>) obj.getClass()).getMethod(s, (Class<?>[]) new Class[0]))
                .invoke(obj, new Object[0]))
        .floatValue();
  }

  private static InverseBoneBind findArmBind(
      final Object o, final Map<Object, BoneChannel> map, final float[] array, final boolean b) {
    if (o instanceof final List list) {
      if ((list).size() >= 2 && (list).size() <= 128) {
        final Matrix4f matrix4f = new Matrix4f();
        Vector3f transformPosition = null;
        Vector3f transformPosition2 = null;
        final String s = b ? "right" : "left";
        final Set<Object> setFromMap =
            Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        final Iterator iterator = (list).iterator();
        while ((iterator).hasNext()) {
          final Object next = (iterator).next();
          final BoneChannel boneChannel = (map).get(next);
          if (boneChannel == null || (setFromMap).add(next)) {
            throw new IllegalArgumentException("Invalid first-person hand chain");
          }
          final int offset = (boneChannel).offset();
          for (int i = 0; i < 12; ++i) {
            if (!Float.isFinite(array[offset + i])) {
              throw new IllegalArgumentException("Invalid first-person arm pose");
            }
          }
          final Vector3f pivot = (boneChannel).pivot();
          (((((matrix4f)
                              .translate(
                                  -array[offset + 3] / 16.0f,
                                  array[offset + 4] / 16.0f,
                                  array[offset + 5] / 16.0f))
                          .translate((Vector3fc) pivot))
                      .rotateZYX(array[offset + 2], array[offset + 1], array[offset]))
                  .scale(array[offset + 6], array[offset + 7], array[offset + 8]))
              .translate(-(pivot).x, -(pivot).y, -(pivot).z);
          if (((boneChannel).name()).equals(s + "forearm")
              || ((boneChannel).name()).equals(s + "lowerarm")) {
            transformPosition = (matrix4f).transformPosition((Vector3fc) pivot, new Vector3f());
          }
          transformPosition2 = (matrix4f).transformPosition((Vector3fc) pivot, new Vector3f());
        }
        if (transformPosition == null
            || transformPosition2 == null
            || (transformPosition2).distanceSquared((Vector3fc) transformPosition) < 1.0E-6f) {
          throw new IllegalArgumentException("Missing first-person forearm or hand locator");
        }
        final Matrix4f bindMatrix = bindMatrix(transformPosition2, transformPosition, matrix4f);
        if (bindMatrix == null) {
          throw new IllegalArgumentException("Invalid first-person arm binding");
        }
        return new InverseBoneBind(
            (bindMatrix).invert(), (transformPosition2).distance((Vector3fc) transformPosition));
      }
    }
    throw new IllegalArgumentException("Missing first-person hand chain");
  }

  private static Matrix4f bindMatrix(
      final Vector3f vector3f, final Vector3f vector3f2, final Matrix4f matrix4f) {
    final Vector3f normalize =
        ((new Vector3f((Vector3fc) vector3f)).sub((Vector3fc) vector3f2)).normalize();
    final Vector3f transformDirection;
    final Vector3f vector3f3 =
        transformDirection = (matrix4f).transformDirection(0.0f, 0.0f, 1.0f, new Vector3f());
    (vector3f3)
        .sub(
            (Vector3fc)
                (new Vector3f((Vector3fc) normalize)).mul((vector3f3).dot((Vector3fc) normalize)));
    if ((vector3f3).lengthSquared() < 1.0E-10f) {
      ((vector3f3).set((Vector3fc) (matrix4f).transformDirection(1.0f, 0.0f, 0.0f, new Vector3f())))
          .cross((Vector3fc) normalize);
    }
    if ((vector3f3).lengthSquared() < 1.0E-10f) {
      return null;
    }
    (vector3f3).normalize();
    final Vector3f normalize2 =
        ((new Vector3f((Vector3fc) normalize)).cross((Vector3fc) vector3f3)).normalize();
    (((vector3f3).set((Vector3fc) normalize2)).cross((Vector3fc) normalize)).normalize();
    return ((((((((((new Matrix4f()).m00((normalize2).x)).m01((normalize2).y)).m02((normalize2).z))
                                .m10((normalize).x))
                            .m11((normalize).y))
                        .m12((normalize).z))
                    .m20((vector3f3).x))
                .m21((vector3f3).y))
            .m22((vector3f3).z))
        .setTranslation((Vector3fc) vector3f);
  }

  public ReflectiveArmPoseAdapter(final ModelJsonKeys modelJsonKeys) {
    this.armBindPairByName = new WeakHashMap<Object, ArmBindPair>();
    this.unsupportedModels =
        Collections.newSetFromMap((Map<Object, Boolean>) (Map) new WeakHashMap<Object, Boolean>());
    this.modelJsonKeys = modelJsonKeys;
  }
}

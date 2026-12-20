//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class ExternalWeaponAnimationCompatibility {
  private static final Map<Object, Boolean> animationSuppressedPlayers;
  private static Method stopAllAnimationsMethod;
  private static boolean compatibilityInitialized;
  private static Method stopAnimationMethod;
  private static Object[] animationParts;
  private static final List<Class<?>> compatibleItemTypes;

  public static boolean isExternalWeaponItem(final Object o) {
    final Iterator<Class<?>> iterator =
        (blockdelta.client.ExternalWeaponAnimationCompatibility.compatibleItemTypes).iterator();
    while ((iterator).hasNext()) {
      if (((Class) (iterator).next()).isInstance(o)) {
        return true;
      }
    }
    return false;
  }

  public static void suppressEquipmentAnimations(final Object o, final boolean b) {
    final boolean equals =
        Boolean.valueOf(Boolean.TRUE)
            .equals(
                ((Map)
                        blockdelta.client.ExternalWeaponAnimationCompatibility
                            .animationSuppressedPlayers)
                    .get(o));
    if (b) {
      blockdelta.client.ExternalWeaponAnimationCompatibility.animationSuppressedPlayers.put(
          o, Boolean.TRUE);
    } else {
      (blockdelta.client.ExternalWeaponAnimationCompatibility.animationSuppressedPlayers).remove(o);
    }
    if (!b || equals) {
      return;
    }
    initializeAnimationIntegration();
    try {
      if (blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod != null
          && ((blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod)
                  .getParameterTypes()[0])
              .isInstance(o)) {
        (blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod)
            .invoke(null, o, 0);
      }
      if (blockdelta.client.ExternalWeaponAnimationCompatibility.stopAnimationMethod != null
          && ((blockdelta.client.ExternalWeaponAnimationCompatibility.stopAnimationMethod)
                  .getParameterTypes()[0])
              .isInstance(o)) {
        final Object[] pronePartValues =
            blockdelta.client.ExternalWeaponAnimationCompatibility.animationParts;
        for (int length = pronePartValues.length, i = 0; i < length; ++i) {
          (blockdelta.client.ExternalWeaponAnimationCompatibility.stopAnimationMethod)
              .invoke(null, o, pronePartValues[i], 0);
        }
      }
    } catch (final ReflectiveOperationException | LinkageError reflectiveOperationException) {
      (System.getLogger("Block Delta"))
          .log(
              System.Logger.Level.WARNING,
              "Could not release optional equipment animation layers",
              reflectiveOperationException);
      blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod = null;
      blockdelta.client.ExternalWeaponAnimationCompatibility.stopAnimationMethod = null;
    }
  }

  static {
    compatibleItemTypes = compatibleClasses();
    animationSuppressedPlayers = new WeakHashMap<Object, Boolean>();
  }

  private static List<Class<?>> compatibleClasses() {
    final ArrayList list = new ArrayList();
    final Iterator<String> iterator =
        (List.of(
                "com.tacz.guns.api.item.IGun",
                "me.xjqsh.lrtactical.api.item.IMeleeWeapon",
                "me.xjqsh.lrtactical.api.item.IThrowable",
                "me.xjqsh.lrtactical.api.item.IConsumable"))
            .iterator();
    while ((iterator).hasNext()) {
      final String s = (iterator).next();
      try {
        ((List) list)
            .add(
                Class.forName(
                    s,
                    false,
                    (blockdelta.client.ExternalWeaponAnimationCompatibility.class)
                        .getClassLoader()));
      } catch (final ClassNotFoundException | LinkageError classNotFoundException) {
      }
    }
    return (List<Class<?>>) List.copyOf((Collection<?>) (Collection) list);
  }

  private static void initializeAnimationIntegration() {
    if (blockdelta.client.ExternalWeaponAnimationCompatibility.compatibilityInitialized) {
      return;
    }
    blockdelta.client.ExternalWeaponAnimationCompatibility.compatibilityInitialized = true;
    try {
      for (final Method method :
          ((Class<?>)
                  Class.forName(
                      "com.tacz.guns.compat.playeranimator.PlayerAnimatorCompat",
                      false,
                      (blockdelta.client.ExternalWeaponAnimationCompatibility.class)
                          .getClassLoader()))
              .getMethods()) {
        if (((method).getName()).equals("stopAllAnimation")
            && Modifier.isStatic((method).getModifiers())
            && (method).getParameterCount() == 2
            && (method).getParameterTypes()[1] == Integer.TYPE) {
          blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod = method;
        }
      }
    } catch (final ClassNotFoundException | LinkageError classNotFoundException) {
    }
    if (blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod == null) {
      try {
        for (final Method method2 :
            ((Class<?>)
                    Class.forName(
                        "com.tacz.guns.compat.playeranimator.animation.AnimationManager",
                        false,
                        (blockdelta.client.ExternalWeaponAnimationCompatibility.class)
                            .getClassLoader()))
                .getMethods()) {
          if (((method2).getName()).equals("stopAllAnimation")
              && Modifier.isStatic((method2).getModifiers())
              && (method2).getParameterCount() == 2
              && (method2).getParameterTypes()[1] == Integer.TYPE) {
            blockdelta.client.ExternalWeaponAnimationCompatibility.stopAllAnimationsMethod =
                method2;
          }
        }
      } catch (final ClassNotFoundException | LinkageError classNotFoundException2) {
      }
    }
    try {
      for (final Method method3 :
          ((Class<?>)
                  Class.forName(
                      "me.xjqsh.lrtactical.compat.player_animator.PlayerAnimatorIntegration",
                      false,
                      (blockdelta.client.ExternalWeaponAnimationCompatibility.class)
                          .getClassLoader()))
              .getMethods()) {
        if (((method3).getName()).equals("stopAnimation")
            && Modifier.isStatic((method3).getModifiers())
            && (method3).getParameterCount() == 3
            && ((method3).getParameterTypes()[1]).isEnum()
            && (method3).getParameterTypes()[2] == Integer.TYPE) {
          blockdelta.client.ExternalWeaponAnimationCompatibility.stopAnimationMethod = method3;
          blockdelta.client.ExternalWeaponAnimationCompatibility.animationParts =
              ((Class<Object>) (method3).getParameterTypes()[1]).getEnumConstants();
          break;
        }
      }
    } catch (final ClassNotFoundException | LinkageError classNotFoundException3) {
    }
  }

  private ExternalWeaponAnimationCompatibility() {}
}

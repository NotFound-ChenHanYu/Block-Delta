//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import java.lang.reflect.InvocationTargetException;
import java.util.function.BooleanSupplier;

public final class ClientRuntimeRegistration {
  private static boolean initialized;

  private ClientRuntimeRegistration() {}

  public static synchronized void registerRuntimeFlag(final BooleanSupplier booleanSupplier) {
    if (ClientRuntimeRegistration.initialized) {
      return;
    }
    ClientRuntimeRegistration.initialized = true;
    try {
      (((Class<?>)
                  Class.forName(
                      "punchy.api.PunchyApi",
                      false,
                      (ClientRuntimeRegistration.class).getClassLoader()))
              .getMethod("disable", (Class<?>[]) new Class[] {String.class, BooleanSupplier.class}))
          .invoke(null, "blockdelta:first_person", booleanSupplier);
    } catch (final ClassNotFoundException ex) {
    } catch (final ReflectiveOperationException | LinkageError reflectiveOperationException) {
      (System.getLogger("Block Delta"))
          .log(
              System.Logger.Level.WARNING,
              "Could not initialize optional first-person animation compatibility",
              ((reflectiveOperationException instanceof InvocationTargetException)
                  ? ((InvocationTargetException) reflectiveOperationException).getCause()
                  : reflectiveOperationException));
    }
  }
}

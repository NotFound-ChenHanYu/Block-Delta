//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class IrisShaderIntegration {
  private static final ShaderPackReflection shaderApi;
  private static final ThreadLocal<Boolean> threadLocal;

  public static boolean assignEntity(final Object o, final boolean b) {
    if (IrisShaderIntegration.shaderApi == null
        || (IrisShaderIntegration.shaderApi).assign() == null
        || !((IrisShaderIntegration.shaderApi).assign()).getParameterTypes()[0].isInstance(o)) {
      return false;
    }
    try {
      ((IrisShaderIntegration.shaderApi).assign())
          .invoke(
              (IrisShaderIntegration.shaderApi).api(),
              o,
              b
                  ? (IrisShaderIntegration.shaderApi).hand()
                  : (IrisShaderIntegration.shaderApi).entities());
      return true;
    } catch (final ReflectiveOperationException
        | RuntimeException
        | LinkageError reflectiveOperationException) {
      return false;
    }
  }

  public static boolean isShadowPass() {
    return Boolean.valueOf(Boolean.valueOf((IrisShaderIntegration.threadLocal).get()));
  }

  private static ShaderPackReflection loadShaderApi() {
    try {
      final Class<?> forName;
      final Class<?> clazz = forName = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
      final Object invoke =
          (clazz.getMethod("getInstance", (Class<?>[]) new Class[0])).invoke(null, new Object[0]);
      final Method method = clazz.getMethod("isShaderPackInUse", (Class<?>[]) new Class[0]);
      Method method2 = null;
      try {
        method2 = clazz.getMethod("isRenderingShadowPass", (Class<?>[]) new Class[0]);
      } catch (final NoSuchMethodException ex) {
      }
      try {
        final Class<?> forName2 = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
        for (final Method assign : clazz.getMethods()) {
          if (((assign).getName()).equals("assignPipeline")
              && (assign).getParameterCount() == 2
              && (assign).getParameterTypes()[1] == forName2) {
            return new ShaderPackReflection(
                invoke,
                assign,
                method,
                method2,
                (forName2.getField("HAND")).get(null),
                (forName2.getField("ENTITIES")).get(null));
          }
        }
      } catch (final ReflectiveOperationException
          | RuntimeException
          | LinkageError reflectiveOperationException) {
      }
      return new ShaderPackReflection(invoke, null, method, method2, null, null);
    } catch (final ClassNotFoundException ex2) {
      return null;
    } catch (final ReflectiveOperationException cause) {
      throw new IllegalStateException("Unable to initialize Iris compatibility", cause);
    }
  }

  public static AutoCloseable handRenderingScope() {
    if (IrisShaderIntegration.shaderApi == null) {
      return () -> {};
    }
    try {
      final Class<?> forName = Class.forName("net.irisshaders.iris.vertices.ImmediateState");
      final Field[] array = {
        forName.getField("bypass"),
        forName.getField("isRenderingLevel"),
        forName.getField("safeToMultiply"),
        forName.getField("renderWithExtendedVertexFormat")
      };
      final boolean[] array2 = new boolean[array.length];
      for (int i = 0; i < array.length; ++i) {
        array2[i] = (array[i]).getBoolean(null);
      }
      final boolean previousState = IrisShaderIntegration.threadLocal.get();
      for (int j = 0; j < array.length; ++j) {
        (array[j]).setBoolean(null, j == 0);
      }
      IrisShaderIntegration.threadLocal.set(true);
      return () -> {
        int k = 0;
        while (k < array.length) {
          final Field field = array[k];
          field.setBoolean(null, array2[k]);
          ++k;
        }
        IrisShaderIntegration.threadLocal.set(previousState);
      };
    } catch (final ReflectiveOperationException cause) {
      throw new IllegalStateException(
          "Unable to preserve Block Delta shaders during Iris hand rendering", cause);
    }
  }

  public static void setActiveEntity(final Object o, final boolean b) {
    assignEntity(o, b);
  }

  public static boolean shadersEnabled() {
    if (IrisShaderIntegration.shaderApi == null) {
      return false;
    }
    try {
      return Boolean.valueOf(
          (Boolean)
              ((IrisShaderIntegration.shaderApi).active())
                  .invoke((IrisShaderIntegration.shaderApi).api(), new Object[0]));
    } catch (final ReflectiveOperationException cause) {
      throw new IllegalStateException("Unable to query Iris shader state", cause);
    }
  }

  static {
    shaderApi = loadShaderApi();
    threadLocal = ThreadLocal.withInitial(() -> false);
  }

  public static boolean isIrisAvailable() {
    if (IrisShaderIntegration.shaderApi == null
        || (IrisShaderIntegration.shaderApi).shadowPass() == null) {
      return false;
    }
    try {
      return !Boolean.valueOf(Boolean.TRUE)
          .equals(
              ((IrisShaderIntegration.shaderApi).shadowPass())
                  .invoke((IrisShaderIntegration.shaderApi).api(), new Object[0]));
    } catch (final ReflectiveOperationException
        | RuntimeException
        | LinkageError reflectiveOperationException) {
      return false;
    }
  }

  private IrisShaderIntegration() {}
}

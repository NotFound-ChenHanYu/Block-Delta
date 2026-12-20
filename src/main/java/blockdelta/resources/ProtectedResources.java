package blockdelta.resources;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;

/**
 * Resource lookup after the authenticated BDR2 assets have been restored to the classpath. The
 * original implementation decrypted the same resources through a temporary native-backed archive;
 * callers now receive ordinary streams.
 */
public final class ProtectedResources {
  private ProtectedResources() {}

  /** Opens a resource with the normal relative/absolute Class lookup rules. */
  public static InputStream open(Class<?> anchor, String resource) throws IOException {
    return Objects.requireNonNull(anchor).getResourceAsStream(resource);
  }

  /** Opens a resource using the supplied loader and its normal name rules. */
  public static InputStream openClassLoader(ClassLoader loader, String resource)
      throws IOException {
    return Objects.requireNonNull(loader).getResourceAsStream(resource);
  }

  /**
   * Looks up a formerly protected resource by its absolute archive name. An unrelated or missing
   * resource returns null, as in the original API.
   */
  public static InputStream openProtected(String resource) throws IOException {
    if (resource == null || !wasProtected(resource)) {
      return null;
    }
    return ProtectedResources.class.getResourceAsStream("/" + resource);
  }

  private static boolean wasProtected(String resource) {
    String path = resource.toLowerCase(Locale.ROOT);
    if (path.startsWith("assets/blockdelta/textures/")
        || path.startsWith("assets/blockdelta/sounds/")
        || path.startsWith("assets/blockdelta/shaders/")
        || path.equals("assets/blockdelta/sounds.json")) {
      return true;
    }
    boolean model =
        path.startsWith("assets/blockdelta/weapon/")
            || path.startsWith("assets/blockdelta/consumable/")
            || path.startsWith("assets/blockdelta/player/");
    return model && (path.endsWith(".bin") || path.endsWith(".lod") || path.endsWith(".json"));
  }

  /**
   * There is no shared archive handle or temporary file to release. Streams remain owned by their
   * callers and must still be closed by those callers.
   */
  public static void close() {}
}

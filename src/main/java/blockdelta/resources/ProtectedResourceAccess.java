//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class ProtectedResourceAccess {
  private static final byte[] REFERENCE_MAGIC;

  private static InputStream decodeProtectedStream(final InputStream in) throws IOException {
    final PushbackInputStream pushbackInputStream =
        new PushbackInputStream(in, ProtectedResourceAccess.REFERENCE_MAGIC.length + 1);
    try {
      final byte[] nBytes =
          pushbackInputStream.readNBytes(ProtectedResourceAccess.REFERENCE_MAGIC.length + 1);
      if (Arrays.equals(nBytes, ProtectedResourceAccess.REFERENCE_MAGIC)) {
        pushbackInputStream.close();
        return null;
      }
      pushbackInputStream.unread(nBytes);
      return pushbackInputStream;
    } catch (final IOException | RuntimeException ex) {
      try {
        pushbackInputStream.close();
      } catch (final IOException exception) {
        ((Throwable) ex).addSuppressed(exception);
      }
      throw ex;
    }
  }

  public static InputStream openResource(final String s, final InputStream inputStream)
      throws IOException {
    final InputStream decodeProtectedStream = decodeProtectedStream(inputStream);
    if (decodeProtectedStream != null) {
      return decodeProtectedStream;
    }
    final String s2 = "/assets/blockdelta/" + s;
    final InputStream open = ProtectedResources.open((Class) ProtectedResourceAccess.class, s2);
    if (open != null) {
      final InputStream decodeProtectedStream2 = decodeProtectedStream(open);
      if (decodeProtectedStream2 != null) {
        return decodeProtectedStream2;
      }
    }
    throw new IOException("Protected resource unavailable: " + s2);
  }

  public static boolean isProtectedPath(final String s) {
    return s.startsWith("textures/")
        || s.startsWith("sounds/")
        || s.startsWith("shaders/")
        || s.equals("sounds.json");
  }

  static {
    REFERENCE_MAGIC = "BDR2REF1".getBytes(StandardCharsets.US_ASCII);
  }

  private ProtectedResourceAccess() {}
}

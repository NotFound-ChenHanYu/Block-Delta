//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import java.io.IOException;
import java.io.InputStream;

@FunctionalInterface
public interface ResourceStreamProvider {
  InputStream open(final String p0) throws IOException;
}

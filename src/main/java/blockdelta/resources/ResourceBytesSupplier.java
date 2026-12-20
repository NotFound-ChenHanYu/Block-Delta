//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import java.io.IOException;

@FunctionalInterface
public interface ResourceBytesSupplier {
  byte[] get() throws IOException;
}

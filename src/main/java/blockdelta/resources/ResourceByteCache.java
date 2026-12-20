//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ResourceByteCache {
  private static final int MAX_ENTRY_BYTES = 33554432;
  private static final long MAX_CACHE_BYTES = 134217728L;
  private final Map<String, byte[]> entries;
  private long cachedBytes;

  public ResourceByteCache() {
    this.entries = new LinkedHashMap<String, byte[]>(16, 0.75f, true);
  }

  public synchronized byte[] getOrLoad(
      final String s, final ResourceBytesSupplier resourceBytesSupplier) throws IOException {
    final byte[] array = (this.entries).get(s);
    if (array != null) {
      return array;
    }
    final byte[] value = (resourceBytesSupplier).get();
    if (value.length > 33554432) {
      return value;
    }
    while (this.cachedBytes + value.length > 134217728L && !(this.entries).isEmpty()) {
      final Map.Entry entry =
          (Map.Entry) ((Iterator<?>) ((this.entries).entrySet()).iterator()).next();
      this.cachedBytes -= ((byte[]) (entry).getValue()).length;
      (this.entries).remove((entry).getKey());
    }
    (this.entries).put(s, value);
    this.cachedBytes += value.length;
    return value;
  }

  public synchronized void clear() {
    (this.entries).clear();
    this.cachedBytes = 0L;
  }
}

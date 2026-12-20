//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.UUID;

public interface SpatialAudioBackend {
  Object play(final UUID p0, final String p1, final boolean p2, final float p3);

  void stop(final Object p0);
}

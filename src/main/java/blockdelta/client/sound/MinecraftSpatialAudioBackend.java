//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.UUID;

public class MinecraftSpatialAudioBackend implements SpatialAudioBackend {
  @Override
  public Object play(final UUID uuid, final String s, final boolean b, final float n) {
    return SpatialAudioRuntime.playFollowingSound(uuid, s, b, n);
  }

  @Override
  public void stop(final Object o) {
    SpatialAudioRuntime.stopSound(o);
  }
}

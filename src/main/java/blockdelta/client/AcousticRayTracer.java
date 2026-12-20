//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.sound.AcousticRayResult;
import blockdelta.common.world.Vector3dValue;

@FunctionalInterface
public interface AcousticRayTracer {
  AcousticRayResult trace(final Vector3dValue p0, final Vector3dValue p1);
}

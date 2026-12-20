//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.common.weapon.WeaponDefinition;

@FunctionalInterface
public interface ClipDurationProvider {
  double duration(final WeaponDefinition p0, final String p1, final String p2);
}

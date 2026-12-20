//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.TimeRange;
import blockdelta.client.animation.WeaponAssets;
import java.util.Map;

public record WeaponAnimationAssets(WeaponAssets assets, Map<String, TimeRange> clips) {
  public Map<String, TimeRange> clips() {
    return this.clips;
  }

  public WeaponAssets assets() {
    return this.assets;
  }
}

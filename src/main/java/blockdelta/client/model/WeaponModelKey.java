//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.common.config.RenderQuality;
import blockdelta.common.weapon.WeaponDefinition;

public record WeaponModelKey(WeaponDefinition weapon, String form, RenderQuality quality) {
  public String form() {
    return this.form;
  }

  public RenderQuality quality() {
    return this.quality;
  }

  public WeaponDefinition weapon() {
    return this.weapon;
  }
}

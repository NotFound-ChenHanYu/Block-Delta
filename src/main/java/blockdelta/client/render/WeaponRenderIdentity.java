//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.common.weapon.WeaponDefinition;

public record WeaponRenderIdentity(WeaponDefinition weapon, String form) {
  public String form() {
    return this.form;
  }

  public WeaponDefinition weapon() {
    return this.weapon;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Map;

public record WeaponProfiles(
    Map<String, WeaponGameplayDefinition> profiles,
    Map<String, Map<String, WeaponGameplayDefinition>> states) {
  public Map<String, Map<String, WeaponGameplayDefinition>> states() {
    return this.states;
  }

  public Map<String, WeaponGameplayDefinition> profiles() {
    return this.profiles;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record EquippedItemState<T>(
    T stack, String identity, blockdelta.common.weapon.DrawnWeaponState state) {
  public String identity() {
    return this.identity;
  }

  public blockdelta.common.weapon.DrawnWeaponState state() {
    return this.state;
  }

  public T stack() {
    return this.stack;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record HeldItemIdentity(Object instance, int slot, boolean offhand) {
  public int slot() {
    return this.slot;
  }

  public boolean offhand() {
    return this.offhand;
  }

  public Object instance() {
    return this.instance;
  }
}

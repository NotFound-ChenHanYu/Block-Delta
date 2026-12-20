//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

public record PendingMeleeAttack(
    MeleeAttackDefinition attack, long request, double hitAt, double expiresAt) {
  public long request() {
    return this.request;
  }

  public double expiresAt() {
    return this.expiresAt;
  }

  public MeleeAttackDefinition attack() {
    return this.attack;
  }

  public double hitAt() {
    return this.hitAt;
  }
}

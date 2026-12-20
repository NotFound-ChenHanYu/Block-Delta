//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Objects;

public final class EquippedWeaponCombat {
  private Object equippedInstance;
  private String formId;
  private Object levelIdentity;
  private long lastRequestSequence;
  private WeaponDefinition weapon;
  private int selectedSlot;
  private MeleeComboController meleeComboController;
  private static final long NO_REQUEST_SEQUENCE = -1L;

  public void equip(
      final WeaponDefinition weaponDefinition,
      final int n,
      final Object o,
      final boolean b,
      final double n2) {
    this.selectWeapon(
        weaponDefinition,
        (weaponDefinition == null) ? null : (weaponDefinition).defaultForm(),
        n,
        o,
        b,
        n2);
  }

  public MeleeAttackDefinition attackAt(final double n) {
    return (this.meleeComboController == null) ? null : (this.meleeComboController).attackAt(n);
  }

  private double retryAfter(final double n) {
    return (this.meleeComboController == null) ? 0.0 : (this.meleeComboController).retryAfter(n);
  }

  public void update(
      WeaponDefinition weaponDefinition,
      final String s,
      Object o,
      final int selectedSlot,
      final Object o2,
      final boolean b,
      final double n) {
    if (!b) {
      weaponDefinition = null;
    }
    if (weaponDefinition == null) {
      o = null;
    }
    final String b2 = (weaponDefinition == null) ? null : (weaponDefinition).displayForm(s);
    final boolean b3 =
        weaponDefinition != this.weapon
            || selectedSlot != this.selectedSlot
            || !Objects.equals(this.equippedInstance, o2)
            || !Objects.equals(this.levelIdentity, o);
    if (b3 || !Objects.equals(this.formId, b2)) {
      this.weapon = weaponDefinition;
      this.selectedSlot = selectedSlot;
      this.equippedInstance = o2;
      this.formId = b2;
      this.levelIdentity = o;
      if (b3) {
        this.meleeComboController =
            ((weaponDefinition == null)
                ? null
                : new MeleeComboController(
                    (weaponDefinition).gameplayForForm(this.formId),
                    (weaponDefinition).animationForForm(this.formId),
                    n));
      } else if (this.meleeComboController != null) {
        (this.meleeComboController)
            .updateDefinitions(
                (weaponDefinition).gameplayForForm(this.formId),
                (weaponDefinition).animationForForm(this.formId));
      }
    }
  }

  public EquippedWeaponCombat() {
    this.selectedSlot = -1;
    this.lastRequestSequence = NO_REQUEST_SEQUENCE;
  }

  public void selectWeapon(
      final WeaponDefinition weaponDefinition,
      final String s,
      final int n,
      final Object o,
      final boolean b,
      final double n2) {
    this.update(weaponDefinition, s, null, n, o, b, n2);
  }

  public ActionAcceptance requestAttack(
      final String anObject,
      final int n,
      final int n2,
      final long lastRequestSequence,
      final double n3) {
    if (lastRequestSequence < 0L || lastRequestSequence <= this.lastRequestSequence) {
      return new ActionAcceptance(false, this.retryAfter(n3));
    }
    this.lastRequestSequence = lastRequestSequence;
    if (this.meleeComboController == null
        || this.selectedSlot != n
        || !((this.weapon).identifier()).equals(anObject)) {
      return new ActionAcceptance(false, this.retryAfter(n3));
    }
    return (this.meleeComboController).requestAttack(n2, lastRequestSequence, n3);
  }
}

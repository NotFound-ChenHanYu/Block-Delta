//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class EquippedItemController<T> {
  private int selectedSlot;
  private EquippedItemState<T> offhandItemState;
  private final Supplier<String> stringSupplier;
  private final ItemIdentityAdapter<T> identityAdapter;
  private Object activeOwnerIdentity;
  private boolean initialized;
  private final BooleanSupplier initialDrawnState;
  private EquippedItemState<T> activeItemState;

  private boolean matchesItem(final EquippedItemState<T> equippedItemState, final T t) {
    return (this.identityAdapter).isWeaponStack(t)
        && ((equippedItemState).stack() == t
            || ((equippedItemState).identity()).equals((this.identityAdapter).instanceId(t)));
  }

  private void clearItemState(final EquippedItemState<T> equippedItemState) {
    if (equippedItemState == null) {
      return;
    }
    ((equippedItemState).state()).cancelScheduledDraw();
    (this.identityAdapter).clearIdentity((equippedItemState).stack());
  }

  public void updateEquippedItems(
      final Object activeOwnerIdentity,
      final T stack,
      final T stack2,
      final int selectedSlot,
      final boolean b,
      final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效黑伤装备时钟");
    }
    final boolean b2 = !this.initialized || this.activeOwnerIdentity != activeOwnerIdentity;
    final boolean b3 =
        b2
            || this.selectedSlot != selectedSlot
            || (this.activeItemState != null && !this.matchesItem(this.activeItemState, stack));
    final boolean b4 =
        b2
            || (this.offhandItemState != null && !this.matchesItem(this.offhandItemState, stack2))
            || stack == stack2;
    if (b3) {
      this.clearItemState(this.activeItemState);
      this.activeItemState = null;
    }
    if (b4) {
      this.clearItemState(this.offhandItemState);
      this.offhandItemState = null;
    }
    this.activeOwnerIdentity = activeOwnerIdentity;
    this.selectedSlot = selectedSlot;
    this.initialized = true;
    if (this.activeItemState == null && (this.identityAdapter).isWeaponStack(stack)) {
      this.activeItemState = this.identifyItem(stack);
    }
    if (this.offhandItemState == null
        && stack != stack2
        && (this.identityAdapter).isWeaponStack(stack2)) {
      this.offhandItemState = this.identifyItem(stack2);
    }
    if (this.activeItemState != null && (this.activeItemState).stack() != stack) {
      this.activeItemState =
          new EquippedItemState<T>(
              stack, (this.activeItemState).identity(), (this.activeItemState).state());
    }
    if (this.offhandItemState != null && (this.offhandItemState).stack() != stack2) {
      this.offhandItemState =
          new EquippedItemState<T>(
              stack2, (this.offhandItemState).identity(), (this.offhandItemState).state());
    }
    if (this.activeItemState != null) {
      if (b) {
        ((this.activeItemState).state()).update(d);
      } else {
        ((this.activeItemState).state()).cancelScheduledDraw();
      }
      this.synchronizeItemData(this.activeItemState);
    }
    if (this.offhandItemState != null) {
      ((this.offhandItemState).state()).cancelScheduledDraw();
      this.synchronizeItemData(this.offhandItemState);
    }
  }

  public EquippedItemController(
      final ItemIdentityAdapter<T> obj, final Supplier<String> obj2, final BooleanSupplier obj3) {
    this.selectedSlot = -1;
    this.identityAdapter = Objects.requireNonNull(obj);
    this.stringSupplier = Objects.requireNonNull(obj2);
    this.initialDrawnState = Objects.requireNonNull(obj3);
  }

  public boolean isEquipped(final T t) {
    return (this.activeItemState != null && (this.activeItemState).stack() == t)
        || (this.offhandItemState != null && (this.offhandItemState).stack() == t);
  }

  private EquippedItemState<T> identifyItem(final T stack) {
    final String identity = Objects.requireNonNull((this.stringSupplier).get());
    if ((identity).isEmpty()) {
      throw new IllegalArgumentException("无效黑伤装备身份");
    }
    return new EquippedItemState<T>(
        stack,
        identity,
        new blockdelta.common.weapon.DrawnWeaponState((this.initialDrawnState).getAsBoolean()));
  }

  public blockdelta.common.weapon.DrawnWeaponState activeItemState() {
    return (this.activeItemState == null) ? null : (this.activeItemState).state();
  }

  private void synchronizeItemData(final EquippedItemState<T> equippedItemState) {
    (this.identityAdapter)
        .setIdentity(
            equippedItemState.stack(),
            (equippedItemState).identity(),
            ((equippedItemState).state()).form());
  }
}

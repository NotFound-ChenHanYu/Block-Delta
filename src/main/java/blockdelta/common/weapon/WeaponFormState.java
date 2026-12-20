//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.List;

public final class WeaponFormState {
  public final FormCycleState formCycleState;
  public boolean wasEquipped;
  public int lastSelectedSlot;
  public long lastFormRevision;
  private static final long NO_FORM_REVISION = -1L;

  public WeaponFormState(final String s) {
    this.lastSelectedSlot = -1;
    this.lastFormRevision = NO_FORM_REVISION;
    this.formCycleState = new FormCycleState(List.of("normal", "angel"), s);
  }
}

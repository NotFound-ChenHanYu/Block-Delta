//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Collection;
import java.util.List;

public final class FormCycleState {
  private final List<String> availableForms;
  private int selectedFormIndex;
  private int pendingIndex;
  private long revision;

  public void queueNextForm() {
    this.pendingIndex = (this.pendingIndex + 1) % (this.availableForms).size();
    ++this.revision;
  }

  public void applyPendingForm() {
    this.selectedFormIndex =
        (this.selectedFormIndex + this.pendingIndex) % (this.availableForms).size();
    this.pendingIndex = 0;
    ++this.revision;
  }

  public long revision() {
    return this.revision;
  }

  public String form() {
    return (this.availableForms).get(this.selectedFormIndex);
  }

  public int pendingIndex() {
    return this.pendingIndex;
  }

  public FormCycleState(final List<String> list, final String s) {
    this.availableForms = List.copyOf((Collection<? extends String>) list);
    this.selectedFormIndex = (this.availableForms).indexOf(s);
    if ((this.availableForms).isEmpty()
        || this.selectedFormIndex < 0
        || this.availableForms.stream().distinct().count() != (this.availableForms).size()) {
      throw new IllegalArgumentException("无效武器形态循环");
    }
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

import java.util.Objects;

public record EquipSelection(blockdelta.common.config.EquipMode mode, double specialProbability) {
  public boolean chooseSpecial(final double d) {
    if (Double.isFinite(d) && d >= 0.0 && d < 1.0) {
      return this.mode == blockdelta.common.config.EquipMode.SPECIAL
          || (this.mode == blockdelta.common.config.EquipMode.RANDOM
              && d < this.specialProbability);
    }
    throw new IllegalArgumentException("Invalid random sample");
  }

  public blockdelta.common.config.EquipMode mode() {
    return this.mode;
  }

  public double specialProbability() {
    return this.specialProbability;
  }

  public EquipSelection {
    Objects.requireNonNull(mode);
    if (!Double.isFinite(specialProbability)
        || specialProbability < 0.0
        || specialProbability > 1.0) {
      throw new IllegalArgumentException("Invalid special equip probability");
    }
  }
}

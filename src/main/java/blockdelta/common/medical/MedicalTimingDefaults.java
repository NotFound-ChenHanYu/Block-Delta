//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

public final class MedicalTimingDefaults {
  public static final int KEY_FILTER_SCHEMA = 1;
  public static final int PREPARATION_TICKS;
  public static final int CAPACITY_UNITS;
  public static final int MAX_USE_DURATION_TICKS;
  public static final String ITEM_IDENTIFIER;

  public static boolean deliversHealingAtTick(final int n) {
    return (MedicalItemType.OUTDOOR_MEDICAL_BOX).healingUnitsAtTick(n) > 0;
  }

  static {
    MAX_USE_DURATION_TICKS = 72000;
    ITEM_IDENTIFIER = (MedicalItemType.OUTDOOR_MEDICAL_BOX).identifier();
    CAPACITY_UNITS = (MedicalItemType.OUTDOOR_MEDICAL_BOX).capacityUnits();
    PREPARATION_TICKS = (MedicalItemType.OUTDOOR_MEDICAL_BOX).preparationTicks();
  }

  private MedicalTimingDefaults() {}
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

public enum MedicalItemType {
  STRONG_INJECTOR("strong_injector", 60, 12, 60, 2),
  FIELD_FIRST_AID_KIT("field_first_aid_kit", 220, 20, 120, 3),
  OUTDOOR_MEDICAL_BOX("medical_box", 350, 20, 80, 4),
  BATTLEFIELD_MEDICAL_BOX("battlefield_medical_box", 800, 30, 70, 5);

  public static final float UNITS_PER_HEALTH_POINT = 5.0f;
  private final int preparationTicks;
  private final int healingUnitsPerSecond;
  private final int capacityUnits;
  private final int rarity;
  private final String itemId;
  public static final int MAX_USE_DURATION_TICKS = 72000;

  public int capacityUnits() {
    return this.capacityUnits;
  }

  public int preparationTicks() {
    return this.preparationTicks;
  }

  public int rarity() {
    return this.rarity;
  }

  public String itemId() {
    return this.itemId;
  }

  public String identifier() {
    return "blockdelta:" + this.itemId;
  }

  public int healingUnitsAtTick(final int n, final int n2) {
    if (n2 < 0 || n2 > 1200) {
      throw new IllegalArgumentException("Invalid medical preparation duration");
    }
    if (n <= n2) {
      return 0;
    }
    final long n3 = n - (long) n2;
    return (int)
        (n3 * this.healingUnitsPerSecond / 20L - (n3 - 1L) * this.healingUnitsPerSecond / 20L);
  }

  public int healingUnitsAtTick(final int n) {
    return this.healingUnitsAtTick(n, this.preparationTicks);
  }

  public int remainingTreatmentTicks(final int n, final int n2, final int n3) {
    if (n < 0 || n2 < 0 || n2 > 1200 || n3 < 0 || n3 > this.capacityUnits) {
      throw new IllegalArgumentException("Invalid medical treatment duration");
    }
    if (n3 == 0) {
      return 0;
    }
    return (int)
        Math.max(
            0L,
            n2
                + ((Math.max(0L, (long) n - (long) n2) * this.healingUnitsPerSecond / 20L + n3)
                            * 20L
                        + this.healingUnitsPerSecond
                        - 1L)
                    / this.healingUnitsPerSecond
                - (long) n);
  }

  public static MedicalItemType forIdentifier(final String anObject) {
    for (final MedicalItemType medicalItemType : values()) {
      if (((medicalItemType).identifier()).equals(anObject)) {
        return medicalItemType;
      }
    }
    return null;
  }

  public float healingPerSecond() {
    return this.healingUnitsPerSecond / 5.0f;
  }

  private MedicalItemType(
      final String itemId,
      final int treatmentTicks,
      final int saturation,
      final int healAmount,
      final int preparationTicks) {
    this.itemId = itemId;
    this.capacityUnits = treatmentTicks;
    this.healingUnitsPerSecond = saturation;
    this.preparationTicks = healAmount;
    this.rarity = preparationTicks;
  }
}

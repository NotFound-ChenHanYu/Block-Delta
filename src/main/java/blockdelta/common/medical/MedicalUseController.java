//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

public final class MedicalUseController {
  private double totalTreatmentSeconds;
  private double remainingTreatmentSeconds;
  private Object activeItem;
  private MedicalItemType medicalItem;
  private int lastUseTicks;
  private int preparationTicks;
  private Object activeLevel;
  private long treatmentEndTick;
  private double treatmentProgress;
  private int selectedSlot;
  private Object activePlayer;

  public MedicalUseController() {
    this.selectedSlot = -1;
    this.lastUseTicks = -1;
    this.preparationTicks = -1;
  }

  public HealingProgress updateHealing(
      final Object o,
      final Object o2,
      final int n,
      final Object o3,
      final MedicalItemType medicalItemType,
      final int n2,
      final float n3,
      final int n4,
      final double n5) {
    return this.updateHealingWithPreparationTicks(
        o,
        o2,
        n,
        o3,
        medicalItemType,
        n2,
        n3,
        n4,
        n5,
        medicalItemType == null ? 0 : medicalItemType.preparationTicks());
  }

  public HealingProgress updateHealingWithPreparationTicks(
      final Object activePlayer,
      final Object activeLevel,
      final int selectedSlot,
      final Object activeItem,
      final MedicalItemType medicalItemType,
      final int lastUseTicks,
      final float n,
      final int b,
      final double d,
      final int preparationTicks) {
    if (activePlayer == null
        || activeLevel == null
        || activeItem == null
        || medicalItemType == null
        || lastUseTicks < 0
        || !Double.isFinite(d)
        || d <= 0.0) {
      this.reset();
      return null;
    }
    final int n2 =
        (int)
            Math.min(
                Math.max(0, (medicalItemType).capacityUnits() - Math.max(0, b)),
                Math.max(1.0, Math.ceil(d * 5.0 - 1.0E-4)));
    if (n2 <= 0) {
      this.reset();
      return null;
    }
    final double n3 = Float.isFinite(n) ? ((double) Math.max(0.0f, Math.min(1.0f, n))) : 0.0;
    final int treatmentDuration =
        (medicalItemType).remainingTreatmentTicks(lastUseTicks, preparationTicks, n2);
    final long n4 = lastUseTicks + (long) treatmentDuration;
    if (this.activePlayer != activePlayer
        || this.activeLevel != activeLevel
        || this.selectedSlot != selectedSlot
        || this.activeItem != activeItem
        || this.medicalItem != medicalItemType
        || lastUseTicks < this.lastUseTicks
        || this.preparationTicks != preparationTicks) {
      this.activePlayer = activePlayer;
      this.activeLevel = activeLevel;
      this.selectedSlot = selectedSlot;
      this.activeItem = activeItem;
      this.medicalItem = medicalItemType;
      this.preparationTicks = preparationTicks;
      this.treatmentEndTick = n4;
      this.totalTreatmentSeconds = Math.max(0.05, (double) n4 / 20.0);
      this.treatmentProgress = 0.0;
      this.remainingTreatmentSeconds = treatmentDuration / 20.0;
    }
    this.lastUseTicks = lastUseTicks;
    this.treatmentEndTick = Math.min(this.treatmentEndTick, n4);
    this.remainingTreatmentSeconds =
        Math.min(
            this.remainingTreatmentSeconds,
            Math.max(0.05, (this.treatmentEndTick - lastUseTicks - n3) / 20.0));
    this.treatmentProgress =
        Math.max(
            this.treatmentProgress,
            Math.max(
                0.0,
                Math.min(1.0, 1.0 - this.remainingTreatmentSeconds / this.totalTreatmentSeconds)));
    return new HealingProgress(
        this.treatmentProgress, this.remainingTreatmentSeconds, this.totalTreatmentSeconds);
  }

  public void reset() {
    this.activePlayer = null;
    this.activeLevel = null;
    this.activeItem = null;
    this.medicalItem = null;
    this.selectedSlot = -1;
    this.lastUseTicks = -1;
    this.preparationTicks = -1;
    this.treatmentEndTick = 0L;
    this.totalTreatmentSeconds = 0.0;
    this.treatmentProgress = 0.0;
    this.remainingTreatmentSeconds = 0.0;
  }
}

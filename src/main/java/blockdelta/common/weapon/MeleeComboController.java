//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Comparator;
import java.util.Iterator;
import java.util.PriorityQueue;

public final class MeleeComboController {
  private int attackStage;
  private double nextAttackTime;
  private WeaponAnimationSettings animationSettings;
  private WeaponGameplayDefinition gameplay;
  private final PriorityQueue<PendingMeleeAttack> priorityQueue;
  private long lastRequestSequence;
  private final double equipReadyTime;
  private double attackStartTime;
  private static final long NO_REQUEST_SEQUENCE = -1L;

  public MeleeComboController(
      final WeaponGameplayDefinition gameplay,
      final WeaponAnimationSettings animationSettings,
      final double n,
      final boolean b) {
    this.priorityQueue =
        new PriorityQueue<PendingMeleeAttack>(
            Comparator.comparingDouble(PendingMeleeAttack::hitAt)
                .thenComparingLong(PendingMeleeAttack::request));
    this.lastRequestSequence = NO_REQUEST_SEQUENCE;
    this.nextAttackTime = Double.NEGATIVE_INFINITY;
    requireFiniteTime(n);
    this.gameplay = gameplay;
    this.animationSettings = animationSettings;
    this.equipReadyTime = n + (b ? (animationSettings).equipTime() : 0.0);
  }

  public double retryAfter(final double n) {
    return Math.max(0.0, Math.max(this.equipReadyTime, this.nextAttackTime) - n);
  }

  private static void requireFiniteTime(final double d) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效攻击时钟");
    }
  }

  public MeleeAttackDefinition attackAt(final double n) {
    requireFiniteTime(n);
    while (!(this.priorityQueue).isEmpty() && ((this.priorityQueue).peek()).hitAt() <= n + 1.0E-9) {
      final PendingMeleeAttack pendingMeleeAttack = (this.priorityQueue).remove();
      if (n <= (pendingMeleeAttack).expiresAt()) {
        return (pendingMeleeAttack).attack();
      }
    }
    return null;
  }

  public MeleeComboController(
      final WeaponGameplayDefinition weaponGameplayDefinition,
      final WeaponAnimationSettings weaponAnimationSettings,
      final double n) {
    this(weaponGameplayDefinition, weaponAnimationSettings, n, true);
  }

  public ActionAcceptance requestAttack(final int attackStage, final long n, final double a) {
    requireFiniteTime(a);
    if (n < 0L
        || n <= this.lastRequestSequence
        || attackStage < 1
        || attackStage > ((this.gameplay).attacks()).size()) {
      return new ActionAcceptance(false, this.retryAfter(a));
    }
    this.lastRequestSequence = n;
    if (a + 0.050001 < Math.max(this.equipReadyTime, this.nextAttackTime)) {
      return new ActionAcceptance(false, this.retryAfter(a));
    }
    double attackStartTime = this.attackStartTime;
    boolean b = attackStage == 1;
    if (this.attackStage != 0) {
      attackStartTime =
          this.attackStartTime
              + (((this.animationSettings).clips()).get("attack" + this.attackStage))
                  .restartStart();
      b =
          ((attackStage == 1 && a + 0.050001 >= attackStartTime)
              || (attackStage == this.attackStage % ((this.gameplay).attacks()).size() + 1
                  && a
                      < Math.max(
                              attackStartTime + (this.animationSettings).inputBufferLifetime(),
                              this.nextAttackTime + 0.1)
                          + 0.050001));
    }
    if (!b) {
      return new ActionAcceptance(false, Math.max(this.retryAfter(a), attackStartTime - a));
    }
    if ((this.priorityQueue).size() >= 64) {
      return new ActionAcceptance(false, 0.0);
    }
    this.attackStage = attackStage;
    this.attackStartTime = Math.max(a, Math.max(this.equipReadyTime, this.nextAttackTime));
    final MeleeAttackDefinition attack = (this.gameplay).attack(this.attackStage);
    this.nextAttackTime =
        this.attackStartTime
            + Math.max((this.animationSettings).fireInterval(), (attack).totalTime());
    (this.priorityQueue)
        .add(
            new PendingMeleeAttack(
                attack,
                n,
                this.attackStartTime + (attack).castTime(),
                this.attackStartTime
                    + Math.max(
                        (attack).castTime(),
                        (((this.animationSettings).clips()).get("attack" + this.attackStage))
                            .duration())
                    + 0.1));
    return new ActionAcceptance(true, 0.0);
  }

  public void updateDefinitions(
      final WeaponGameplayDefinition weaponGameplayDefinition,
      final WeaponAnimationSettings weaponAnimationSettings) {
    final Iterator<MeleeAttackDefinition> iterator =
        ((weaponGameplayDefinition).attacks()).iterator();
    while ((iterator).hasNext()) {
      if (!((weaponAnimationSettings).clips())
          .containsKey("attack" + ((iterator).next()).stage())) {
        throw new IllegalArgumentException("缺少状态对应的攻击动作");
      }
    }
    this.gameplay = weaponGameplayDefinition;
    this.animationSettings = weaponAnimationSettings;
    if (this.attackStage > ((weaponGameplayDefinition).attacks()).size()) {
      this.attackStage = 0;
    }
  }
}

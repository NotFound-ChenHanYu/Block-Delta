package blockdelta.common.weapon;

import blockdelta.client.animation.ClipTiming;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record WeaponGameplayDefinition(
    String name,
    String lore,
    double fireInterval,
    double equipTime,
    List<MeleeAttackDefinition> attacks,
    boolean stageIntervalsOnly) {
  public WeaponGameplayDefinition {
    attacks = List.copyOf(attacks);
    if (attacks.isEmpty()
        || !Double.isFinite(fireInterval)
        || fireInterval <= 0.0
        || !Double.isFinite(equipTime)
        || equipTime < 0.0) {
      throw new IllegalArgumentException("无效武器数值");
    }
    for (int index = 0; index < attacks.size(); index++) {
      if (attacks.get(index).stage() != index + 1) {
        throw new IllegalArgumentException("攻击段必须连续");
      }
    }
  }

  public WeaponGameplayDefinition(
      String name,
      String lore,
      double fireInterval,
      double equipTime,
      List<MeleeAttackDefinition> attacks) {
    this(name, lore, fireInterval, equipTime, attacks, false);
  }

  public MeleeAttackDefinition attack(int stage) {
    return attacks.get(stage - 1);
  }

  public List<String> attackRangeLabels() {
    return attacks.stream()
        .map(attack -> {
          double reach = attack.reach();
          if (reach <= 3.1) return "blockdelta.range.shortest";
          if (reach <= 3.3) return "blockdelta.range.short";
          if (reach <= 3.5) return "blockdelta.range.medium";
          if (reach <= 3.7) return "blockdelta.range.long";
          return "blockdelta.range.longest";
        })
        .toList();
  }

  public List<String> attackSpeedLabels() {
    return attacks.stream()
        .map(attack ->
            attack.castTime() <= 0.22
                ? "blockdelta.speed.fast"
                : attack.castTime() <= 0.3 ? "blockdelta.speed.medium" : "blockdelta.speed.slow")
        .toList();
  }

  public String attackSummary() {
    return attacks.stream()
        .map(attack ->
            BigDecimal.valueOf(attack.damage())
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString())
        .collect(Collectors.joining("，"));
  }

  public WeaponAnimationSettings applyAttackTimings(WeaponAnimationSettings settings) {
    Map<String, ClipTiming> clips = new HashMap<>(settings.clips());
    for (MeleeAttackDefinition attack : attacks) {
      String clipName = "attack" + attack.stage();
      ClipTiming clip = clips.get(clipName);
      if (clip == null) throw new IllegalArgumentException("缺少对应攻击动作：" + clipName);
      clips.put(
          clipName,
          new ClipTiming(
              clip.duration(),
              clip.blendIn(),
              clip.blendOut(),
              Math.min(attack.castTime(), clip.restartStart()),
              clip.restartStart(),
              attack.castTime(),
              attack.totalTime(),
              clip.sounds()));
    }
    return new WeaponAnimationSettings(
        settings.weaponFov(),
        stageIntervalsOnly ? 0.0 : fireInterval,
        equipTime,
        settings.inputBufferLifetime(),
        settings.specialEquipProbability(),
        settings.finishBlendDuration(),
        clips,
        settings.specialInspectProbability());
  }
}

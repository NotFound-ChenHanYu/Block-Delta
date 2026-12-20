//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.common.config.ServerConfigurationAccess;
import blockdelta.common.world.BoundingBox;
import blockdelta.common.world.GlassBreaking;
import blockdelta.common.world.MeleeAttackVolume;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

public final class ServerMeleeCombat {
  private static final TagKey<Block> tagKey;
  private static final Map<ServerPlayer, EquippedWeaponCombat> equippedWeaponCombatByServerPlayer;
  private static final ResourceKey<DamageType> resourceKey;

  private static void performMeleeAttack(
      final ServerPlayer serverPlayer,
      final MeleeAttackDefinition meleeAttackDefinition,
      final BooleanSupplier booleanSupplier) {
    final Vec3 eyePosition = (serverPlayer).getEyePosition();
    final Vec3 lookAngle = (serverPlayer).getLookAngle();
    final MeleeAttackVolume meleeAttackVolume =
        new MeleeAttackVolume(
            new Vector3d((eyePosition).x, (eyePosition).y, (eyePosition).z),
            new Vector3d((lookAngle).x, (lookAngle).y, (lookAngle).z),
            meleeAttackDefinition);
    final BoundingBox bounds = (meleeAttackVolume).bounds();
    final AABB aabb =
        new AABB(
            (bounds).minX(),
            (bounds).minY(),
            (bounds).minZ(),
            (bounds).maxX(),
            (bounds).maxY(),
            (bounds).maxZ());
    final ServerLevel level = (serverPlayer).level();
    final DamageSource damageSource =
        new DamageSource(
            (Holder)
                (((level).registryAccess()).lookupOrThrow((ResourceKey) Registries.DAMAGE_TYPE))
                    .getOrThrow((ResourceKey) ServerMeleeCombat.resourceKey),
            (Entity) serverPlayer);
    final Iterator iterator =
        ((level).getEntitiesOfClass((Class) LivingEntity.class, aabb)).iterator();
    while ((iterator).hasNext()) {
      final LivingEntity livingEntity = (LivingEntity) (iterator).next();
      if (livingEntity != serverPlayer
          && (livingEntity).isAlive()
          && !(livingEntity).isSpectator()
          && (livingEntity).isAttackable()) {
        if (livingEntity instanceof Player
            && !(serverPlayer).canHarmPlayer((Player) livingEntity)) {
          continue;
        }
        final AABB boundingBox = (livingEntity).getBoundingBox();
        if (!(meleeAttackVolume)
                .intersects(
                    new BoundingBox(
                        (boundingBox).minX,
                        (boundingBox).minY,
                        (boundingBox).minZ,
                        (boundingBox).maxX,
                        (boundingBox).maxY,
                        (boundingBox).maxZ))
            || !(serverPlayer).hasLineOfSight((Entity) livingEntity)) {
          continue;
        }
        if ((livingEntity).skipAttackInteraction((Entity) serverPlayer)) {
          continue;
        }
        (livingEntity).hurtServer(level, damageSource, (float) (meleeAttackDefinition).damage());
      }
    }
    GlassBreaking.breakGlassInVolume(
        serverPlayer,
        level,
        eyePosition,
        meleeAttackVolume,
        ServerMeleeCombat.tagKey,
        booleanSupplier);
  }

  /** Drain every due melee attack while retaining the original held-item guard. */
  private static void updateCombat(
      final ServerPlayer player, final EquippedWeaponCombat combat, final double time) {
    MeleeAttackDefinition attack = combat.attackAt(time);
    if (attack == null) {
      return;
    }
    final ItemStack heldItem = player.getMainHandItem();
    final int selectedSlot = player.getInventory().getSelectedSlot();
    final ServerLevel level = player.level();
    final BooleanSupplier mayBreakGlass =
        () ->
            ServerConfigurationAccess.glassBreakingEnabled(level.getServer())
                && player.level() == level
                && player.getInventory().getSelectedSlot() == selectedSlot
                && player.getMainHandItem() == heldItem
                && !heldItem.isEmpty();
    do {
      performMeleeAttack(player, attack, mayBreakGlass);
      attack = combat.attackAt(time);
    } while (attack != null);
  }

  private static EquippedWeaponCombat playerCombat(final ServerPlayer key, final double n) {
    ServerAttackRequests.updatePlayerState(key, n);
    final EquippedWeaponCombat equippedWeaponCombat =
        (ServerMeleeCombat.equippedWeaponCombatByServerPlayer)
            .computeIfAbsent(key, p0 -> new EquippedWeaponCombat());
    (equippedWeaponCombat)
        .update(
            WeaponRegistry.findWeapon(
                (((DefaultedRegistry) BuiltInRegistries.ITEM)
                        .getKey((Object) ((key).getMainHandItem()).getItem()))
                    .toString()),
            WeaponItemIdentity.form((key).getMainHandItem()),
            ServerAttackRequests.itemIdentity((key).getMainHandItem()),
            ((key).getInventory()).getSelectedSlot(),
            ((key).level()).dimension(),
            (key).isAlive() && !(key).isRemoved() && !(key).isSpectator() && !(key).isUsingItem(),
            n);
    return equippedWeaponCombat;
  }

  public static void tickPlayer(final ServerPlayer serverPlayer) {
    final double n = Util.getMillis() / 1000.0;
    updateCombat(serverPlayer, playerCombat(serverPlayer, n), n);
  }

  private ServerMeleeCombat() {}

  static {
    resourceKey =
        ResourceKey.create(
            (ResourceKey) Registries.DAMAGE_TYPE, Identifier.parse("blockdelta:knife"));
    tagKey =
        TagKey.create(
            (ResourceKey) Registries.BLOCK, Identifier.parse("blockdelta:knife_breakable_glass"));
    equippedWeaponCombatByServerPlayer = new WeakHashMap<ServerPlayer, EquippedWeaponCombat>();
  }

  public static ActionAcceptance requestAttack(
      final ServerPlayer serverPlayer, final String s, final int n, final int n2, final long n3) {
    final double n4 = Util.getMillis() / 1000.0;
    final EquippedWeaponCombat playerCombat = playerCombat(serverPlayer, n4);
    updateCombat(serverPlayer, playerCombat, n4);
    final ActionAcceptance requestAttack = (playerCombat).requestAttack(s, n, n2, n3, n4);
    if ((requestAttack).accepted() && (s).equals((WeaponRegistry.W06).identifier())) {
      ServerAttackRequests.handleAttackRequest(serverPlayer, n2, n3, n4);
    }
    if ((requestAttack).accepted()) {
      ServerWeaponHooks.handleSlotChange(serverPlayer, n2, n4);
    }
    return requestAttack;
  }
}

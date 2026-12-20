//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.common.network.AnimationRequestPayload;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.network.RevisionTimestamp;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class ServerWeaponHooks {
  private static final Map<ServerPlayer, ServerPlayerWeaponState>
      serverPlayerWeaponStateByServerPlayer;
  public static final AtomicLong atomicLong;

  private static WeaponDefinition weaponForStack(final ItemStack itemStack) {
    return (itemStack).isEmpty()
        ? null
        : WeaponRegistry.findWeapon(
            (((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
                .toString());
  }

  private static ServerPlayerWeaponState playerState(final ServerPlayer key, final double n) {
    final ServerPlayerWeaponState serverPlayerWeaponState =
        (ServerWeaponHooks.serverPlayerWeaponStateByServerPlayer)
            .computeIfAbsent(key, p0 -> new ServerPlayerWeaponState());
    final ServerLevel level = (key).level();
    if ((serverPlayerWeaponState).lastLevel != level) {
      (serverPlayerWeaponState).lastLevel = level;
      ((serverPlayerWeaponState).revisionTimestampByUUID).clear();
    }
    final ItemStack mainHandItem = (key).getMainHandItem();
    final WeaponDefinition weaponForStack = weaponForStack(mainHandItem);
    final boolean offhand = false;
    ((serverPlayerWeaponState).serverAnimationController)
        .updateEquippedWeapon(
            weaponForStack,
            WeaponItemIdentity.form(mainHandItem),
            (weaponForStack == null)
                ? null
                : new blockdelta.common.weapon.HeldItemIdentity(
                    ServerAttackRequests.itemIdentity(mainHandItem),
                    ((key).getInventory()).getSelectedSlot(),
                    offhand),
            offhand,
            level,
            (key).isAlive() && !(key).isRemoved() && !(key).isSpectator(),
            n);
    return serverPlayerWeaponState;
  }

  public static void handleSlotChange(
      final ServerPlayer serverPlayer, final int n, final double n2) {
    final ServerPlayerWeaponState playerState = playerState(serverPlayer, n2);
    ((playerState).serverAnimationController).beginAttackStage(n, n2);
    synchronizeTrackedPlayers(serverPlayer, playerState, n2);
  }

  public static void handleAnimationRequest(
      final ServerPlayer serverPlayer, final AnimationRequestPayload animationRequestPayload) {
    if ((animationRequestPayload).offhand()) {
      return;
    }
    if (((animationRequestPayload).clip()).equals("punch")
        && blockdelta.client.ExternalWeaponAnimationCompatibility.isExternalWeaponItem(
            ((serverPlayer).getMainHandItem()).getItem())) {
      return;
    }
    final double n = Util.getMillis() / 1000.0;
    final ServerPlayerWeaponState playerState = playerState(serverPlayer, n);
    if ((((animationRequestPayload).clip()).startsWith("inspect")
            || ((animationRequestPayload).clip()).equals("punch"))
        && (serverPlayer).isUsingItem()) {
      return;
    }
    if (((playerState).serverAnimationController)
        .requestAnimation(
            (animationRequestPayload).enabled(),
            (animationRequestPayload).weapon(),
            (animationRequestPayload).offhand(),
            (animationRequestPayload).clip(),
            (animationRequestPayload).request(),
            n)) {
      synchronizeTrackedPlayers(serverPlayer, playerState, n);
    }
  }

  private ServerWeaponHooks() {}

  static {
    serverPlayerWeaponStateByServerPlayer =
        new WeakHashMap<ServerPlayer, ServerPlayerWeaponState>();
    atomicLong = new AtomicLong();
  }

  public static void tickPlayer(final ServerPlayer serverPlayer) {
    final double n = Util.getMillis() / 1000.0;
    synchronizeTrackedPlayers(serverPlayer, playerState(serverPlayer, n), n);
  }

  private static void synchronizeTrackedPlayers(
      final ServerPlayer serverPlayer,
      final ServerPlayerWeaponState serverPlayerWeaponState,
      final double time) {
    final PlayerAnimationState synchronizedState =
        ((serverPlayerWeaponState).serverAnimationController)
            .synchronizedState(
                (serverPlayer).getUUID(),
                ((ResourceKey) ((serverPlayer).level()).dimension()).toString(),
                time);
    final HashSet set = new HashSet();
    final Iterator iterator = ((List) ((serverPlayer).level()).players()).iterator();
    while ((iterator).hasNext()) {
      final ServerPlayer serverPlayer2 = (ServerPlayer) (iterator).next();
      if (!(serverPlayer2).isRemoved()
          && (serverPlayer).distanceToSqr((Entity) serverPlayer2) <= 16384.0) {
        if (!ServerAnimationRequests.supportsAnimationProtocol(serverPlayer2)) {
          continue;
        }
        final UUID uuid = (serverPlayer2).getUUID();
        (set).add(uuid);
        final RevisionTimestamp revisionTimestamp =
            ((serverPlayerWeaponState).revisionTimestampByUUID).get(uuid);
        if ((revisionTimestamp != null
                && (revisionTimestamp).revision() == (synchronizedState).revision()
                && time - (revisionTimestamp).time() < 1.0)
            || !ServerAnimationRequests.sendAnimationState(serverPlayer2, synchronizedState)) {
          continue;
        }
        ((serverPlayerWeaponState).revisionTimestampByUUID)
            .put(uuid, new RevisionTimestamp((synchronizedState).revision(), time));
      }
    }
    (((serverPlayerWeaponState).revisionTimestampByUUID).keySet()).retainAll(set);
  }
}

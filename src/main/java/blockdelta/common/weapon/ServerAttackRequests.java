//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.common.config.ServerConfigurationAccess;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ServerAttackRequests {
  private static final Map<ServerPlayer, EquippedItemController<ItemStack>> itemStackByServerPlayer;
  private static final ItemIdentityAdapter<ItemStack> identityAdapter;

  public static Object itemIdentity(final ItemStack itemStack) {
    final String s = isWeaponStack(itemStack) ? WeaponItemIdentity.instanceId(itemStack) : "";
    return (s).isEmpty() ? itemStack : s;
  }

  public static boolean isWeaponStack(final ItemStack itemStack) {
    return !(itemStack).isEmpty()
        && ((((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
                .toString())
            .equals((WeaponRegistry.W06).identifier());
  }

  public static void tickPlayer(final ServerPlayer serverPlayer) {
    updatePlayerState(serverPlayer, (double) Util.getMillis() / 1000.0);
  }

  public static void handleAttackRequest(
      final ServerPlayer serverPlayer, final int n, final long n2, final double n3) {
    updatePlayerState(serverPlayer, n3);
    final EquippedItemController<ItemStack> equippedItemController =
        itemStackByServerPlayer.get(serverPlayer);
    final blockdelta.common.weapon.DrawnWeaponState itemInstanceState =
        (equippedItemController == null)
            ? null
            : ((EquippedItemController) equippedItemController).activeItemState();
    if (itemInstanceState == null) {
      return;
    }
    (itemInstanceState)
        .scheduleDrawFromAttack(
            n,
            n2,
            n3,
            (((WeaponRegistry.W06).gameplayForForm((itemInstanceState).form())).attack(n))
                .castTime());
  }

  public static void updatePlayerState(final ServerPlayer key, final double n) {
    final EquippedItemController<ItemStack> equippedItemController =
        itemStackByServerPlayer.computeIfAbsent(
            key,
            player -> {
              WeakReference<ServerPlayer> playerReference = new WeakReference<>(player);
              return new EquippedItemController<>(
                  identityAdapter,
                  () -> UUID.randomUUID().toString(),
                  () -> {
                    ServerPlayer trackedPlayer = playerReference.get();
                    MinecraftServer server =
                        trackedPlayer == null ? null : trackedPlayer.level().getServer();
                    return ServerConfigurationAccess.configuration(server)
                        .equipSelection(WeaponRegistry.W06)
                        .chooseSpecial(ThreadLocalRandom.current().nextDouble());
                  });
            });
    ((EquippedItemController) equippedItemController)
        .updateEquippedItems(
            (key).level(),
            (key).getMainHandItem(),
            (key).getOffhandItem(),
            ((key).getInventory()).getSelectedSlot(),
            (key).isAlive() && !(key).isRemoved() && !(key).isSpectator() && !(key).isUsingItem(),
            n);
    final Inventory inventory = (key).getInventory();
    for (int i = 0; i < (inventory).getContainerSize(); ++i) {
      final ItemStack item = (inventory).getItem(i);
      if (isWeaponStack(item)
          && !((EquippedItemController) equippedItemController).isEquipped(item)) {
        WeaponItemIdentity.clearIdentity(item);
      }
    }
    final ItemStack carried = ((key).containerMenu).getCarried();
    if (isWeaponStack(carried)
        && !((EquippedItemController) equippedItemController).isEquipped(carried)) {
      WeaponItemIdentity.clearIdentity(carried);
    }
  }

  static {
    itemStackByServerPlayer = new WeakHashMap<ServerPlayer, EquippedItemController<ItemStack>>();
    identityAdapter = new MinecraftItemIdentityAdapter();
  }

  private ServerAttackRequests() {}
}

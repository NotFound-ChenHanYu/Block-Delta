//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class WeaponInventoryGuard {
  public static boolean shouldBlockInventoryClick(
      final AbstractContainerMenu abstractContainerMenu,
      final int n,
      final int n2,
      final ContainerInput containerInput,
      final Player player) {
    if (n >= 0 && n < ((NonNullList) (abstractContainerMenu).slots).size()) {
      final Slot slot = (abstractContainerMenu).getSlot(n);
      return (containerInput == ContainerInput.SWAP
              && n2 == 40
              && isProtectedWeapon((slot).getItem()))
          || (shouldBlockSlotChange(abstractContainerMenu, n, player)
              && (isProtectedWeapon((abstractContainerMenu).getCarried())
                  || (containerInput == ContainerInput.SWAP
                      && n2 >= 0
                      && n2 < 9
                      && isProtectedWeapon(((player).getInventory()).getItem(n2)))));
    }
    return false;
  }

  public static boolean shouldBlockSlotChange(
      final AbstractContainerMenu abstractContainerMenu, final int n, final Player player) {
    if (n >= 0 && n < ((NonNullList) (abstractContainerMenu).slots).size()) {
      final Slot slot = (abstractContainerMenu).getSlot(n);
      return (slot).container == (player).getInventory() && (slot).getContainerSlot() == 40;
    }
    return false;
  }

  public static boolean isProtectedWeapon(final ItemStack itemStack) {
    return !(itemStack).isEmpty()
        && WeaponRegistry.findWeapon(
                (((DefaultedRegistry) BuiltInRegistries.ITEM)
                        .getKey((Object) (itemStack).getItem()))
                    .toString())
            != null;
  }

  public static void synchronizeInventory(final ServerPlayer serverPlayer) {
    final ItemStack offhandItem = (serverPlayer).getOffhandItem();
    if (!isProtectedWeapon(offhandItem)) {
      return;
    }
    (serverPlayer).setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
    final Inventory inventory = (serverPlayer).getInventory();
    while (!(offhandItem).isEmpty() && (inventory).getFreeSlot() >= 0) {
      final ItemStack split =
          (offhandItem).split(Math.min((offhandItem).getCount(), (offhandItem).getMaxStackSize()));
      (inventory).add(split);
      if (!(split).isEmpty()) {
        (offhandItem).grow((split).getCount());
        break;
      }
    }
    if (!(offhandItem).isEmpty()) {
      blockdelta.common.weapon.ServerItemDropper.dropItem(serverPlayer, offhandItem);
    }
    ((serverPlayer).containerMenu).broadcastFullState();
    if ((serverPlayer).containerMenu != (serverPlayer).inventoryMenu) {
      ((serverPlayer).inventoryMenu).broadcastFullState();
    }
  }

  private WeaponInventoryGuard() {}
}

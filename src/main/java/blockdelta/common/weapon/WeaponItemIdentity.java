//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class WeaponItemIdentity {
  private static final Map<ServerPlayer, WeaponFormState> weaponFormStateByServerPlayer;

  private WeaponItemIdentity() {}

  private static void synchronizeForm(
      final ServerPlayer serverPlayer, final WeaponFormState weaponFormState) {
    if ((weaponFormState).lastFormRevision == ((weaponFormState).formCycleState).revision()) {
      return;
    }
    if (ServerAnimationRequests.sendForm(
        serverPlayer,
        ((weaponFormState).formCycleState).form(),
        ((weaponFormState).formCycleState).pendingIndex(),
        ((weaponFormState).formCycleState).revision())) {
      (weaponFormState).lastFormRevision = ((weaponFormState).formCycleState).revision();
    }
  }

  static {
    weaponFormStateByServerPlayer = new WeakHashMap<ServerPlayer, WeaponFormState>();
  }

  public static void updatePlayer(final ServerPlayer serverPlayer) {
    ServerAttackRequests.tickPlayer(serverPlayer);
    final WeaponFormState playerFormState = playerFormState(serverPlayer);
    final boolean weaponStack = isWeaponStack((serverPlayer).getMainHandItem());
    final int selectedSlot = ((serverPlayer).getInventory()).getSelectedSlot();
    if (weaponStack
        && (!(playerFormState).wasEquipped || (playerFormState).lastSelectedSlot != selectedSlot)) {
      ((playerFormState).formCycleState).applyPendingForm();
    }
    (playerFormState).wasEquipped = weaponStack;
    (playerFormState).lastSelectedSlot = selectedSlot;
    if (weaponStack) {
      setForm((serverPlayer).getMainHandItem(), ((playerFormState).formCycleState).form());
    }
    if (isWeaponStack((serverPlayer).getOffhandItem())) {
      setForm((serverPlayer).getOffhandItem(), ((playerFormState).formCycleState).form());
    }
    synchronizeForm(serverPlayer, playerFormState);
  }

  public static String instanceId(final ItemStack itemStack) {
    return (((CustomData)
                (itemStack)
                    .getOrDefault(
                        (DataComponentType) DataComponents.CUSTOM_DATA, (Object) CustomData.EMPTY))
            .copyTag())
        .getStringOr("blockdelta_instance", "");
  }

  public static void clearIdentity(final ItemStack itemStack) {
    final CompoundTag copyTag;
    final CompoundTag compoundTag =
        copyTag =
            ((CustomData)
                    (itemStack)
                        .getOrDefault(
                            (DataComponentType) DataComponents.CUSTOM_DATA,
                            (Object) CustomData.EMPTY))
                .copyTag();
    if (!(compoundTag).contains("blockdelta_form")
        && !(compoundTag).contains("blockdelta_instance")) {
      return;
    }
    CustomData.update(
        (DataComponentType) DataComponents.CUSTOM_DATA,
        itemStack,
        (Consumer)
            (compoundTag2 -> {
              ((CompoundTag) compoundTag2).remove("blockdelta_form");
              ((CompoundTag) compoundTag2).remove("blockdelta_instance");
            }));
  }

  public static void setForm(final ItemStack itemStack, final String s) {
    if ((s).equals(form(itemStack))) {
      return;
    }
    CustomData.update(
        (DataComponentType) DataComponents.CUSTOM_DATA,
        itemStack,
        (compoundTag -> ((CompoundTag) compoundTag).putString("blockdelta_form", s)));
  }

  private static WeaponFormState playerFormState(final ServerPlayer key) {
    return (WeaponItemIdentity.weaponFormStateByServerPlayer)
        .computeIfAbsent(
            key,
            p1 -> {
              String s;
              if (isWeaponStack((p1).getMainHandItem())) {
                s = form((p1).getMainHandItem());
              } else if (isWeaponStack((p1).getOffhandItem())) {
                s = form((p1).getOffhandItem());
              } else {
                s = (WeaponRegistry.W05).defaultForm();
              }
              return new WeaponFormState(s);
            });
  }

  public static String form(final ItemStack itemStack) {
    final WeaponDefinition weapon =
        WeaponRegistry.findWeapon(
            (((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
                .toString());
    if (weapon == null) {
      return "default";
    }
    return (weapon)
        .displayForm(
            (((CustomData)
                        (itemStack)
                            .getOrDefault(
                                (DataComponentType) DataComponents.CUSTOM_DATA,
                                (Object) CustomData.EMPTY))
                    .copyTag())
                .getStringOr("blockdelta_form", (weapon).defaultForm()));
  }

  public static void setInstanceId(final ItemStack itemStack, final String s) {
    if ((s).equals(instanceId(itemStack))) {
      return;
    }
    CustomData.update(
        (DataComponentType) DataComponents.CUSTOM_DATA,
        itemStack,
        (compoundTag -> ((CompoundTag) compoundTag).putString("blockdelta_instance", s)));
  }

  private static boolean isWeaponStack(final ItemStack itemStack) {
    return !(itemStack).isEmpty()
        && ((((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
                .toString())
            .equals((WeaponRegistry.W05).identifier());
  }

  public static void removePlayer(final ServerPlayer serverPlayer) {
    final WeaponFormState playerFormState = playerFormState(serverPlayer);
    ((playerFormState).formCycleState).queueNextForm();
    synchronizeForm(serverPlayer, playerFormState);
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class WeaponFormSelection {
  private static long lastFormChangeRequestId;
  private static Object equippedItemIdentity;
  private static Object activeLevel;
  private static int formChangeStage;
  private static Object activePlayer;
  private static String selectedForm;
  private static long synchronizedRequestId;

  public static void applyDrawnFormAtDamageTime(
      final String anObject, final boolean b, final int n, final long n2) {
    reset();
    if (n != 3
        || n2 != WeaponFormSelection.synchronizedRequestId
        || !anObject.equals(WeaponRegistry.W06.identifier())) {
      return;
    }
    final Minecraft instance = Minecraft.getInstance();
    final LocalPlayer player = (instance).player;
    if (player != null && (instance).level == WeaponFormSelection.activeLevel) {
      final ItemStack itemStack = b ? (player).getOffhandItem() : (player).getMainHandItem();
      if (((((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (itemStack).getItem()))
                  .toString())
              .equals(anObject)
          && Objects.equals(
              WeaponFormSelection.equippedItemIdentity,
              ServerAttackRequests.itemIdentity(itemStack))) {
        WeaponItemIdentity.setForm(itemStack, "drawn");
      }
    }
  }

  static {
    WeaponFormSelection.lastFormChangeRequestId = -1L;
    WeaponFormSelection.selectedForm = (WeaponRegistry.W05).defaultForm();
    WeaponFormSelection.synchronizedRequestId = -1L;
  }

  public static void beginFormChange(
      final String s, final int formChangeStage, final long lastFormChangeRequestId) {
    reset();
    if (lastFormChangeRequestId >= WeaponFormSelection.lastFormChangeRequestId
        && (((s).equals("normal") || (s).equals("angel")) && formChangeStage >= 0)
        && formChangeStage <= 1) {
      WeaponFormSelection.lastFormChangeRequestId = lastFormChangeRequestId;
      WeaponFormSelection.selectedForm = s;
      WeaponFormSelection.formChangeStage = formChangeStage;
    }
  }

  private WeaponFormSelection() {}

  public static String selectedForm(final String s, final boolean b) {
    reset();
    final LocalPlayer player = (Minecraft.getInstance()).player;
    if (player == null) {
      return "default";
    }
    if ((s).equals((WeaponRegistry.W05).identifier())
        && WeaponFormSelection.lastFormChangeRequestId >= 0L) {
      return WeaponFormSelection.selectedForm;
    }
    return WeaponItemIdentity.form(b ? (player).getOffhandItem() : (player).getMainHandItem());
  }

  public static void synchronizeForm(final String s, final long synchronizedRequestId) {
    final Minecraft instance = Minecraft.getInstance();
    final LocalPlayer player = (instance).player;
    if (player != null && (s).equals((WeaponRegistry.W06).identifier())) {
      WeaponFormSelection.synchronizedRequestId = synchronizedRequestId;
      WeaponFormSelection.activeLevel = (instance).level;
      WeaponFormSelection.equippedItemIdentity =
          ServerAttackRequests.itemIdentity((player).getMainHandItem());
    }
  }

  public static void selectForm(final String s) {
    reset();
    if ((s).equals((WeaponRegistry.W05).identifier()) && WeaponFormSelection.formChangeStage != 0) {
      WeaponFormSelection.selectedForm =
          ((WeaponFormSelection.selectedForm).equals("normal") ? "angel" : "normal");
      WeaponFormSelection.formChangeStage = 0;
    }
  }

  private static void reset() {
    final LocalPlayer player = (Minecraft.getInstance()).player;
    if (player == WeaponFormSelection.activePlayer) {
      return;
    }
    WeaponFormSelection.activePlayer = player;
    WeaponFormSelection.lastFormChangeRequestId = -1L;
    WeaponFormSelection.selectedForm = (WeaponRegistry.W05).defaultForm();
    WeaponFormSelection.formChangeStage = 0;
  }
}

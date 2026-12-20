//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.common.config.EffectiveConfiguration;
import blockdelta.common.medical.HealingProgress;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.medical.MedicalUseController;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class WeaponHudRenderer {
  private static final MedicalUseController medicalUseController;

  private WeaponHudRenderer() {}

  public static void renderHud(final GuiGraphicsExtractor guiGraphicsExtractor) {
    final Minecraft instance = Minecraft.getInstance();
    if (!(BlockDeltaClient.animationController).suppressVanillaAttack()
        || (instance).player == null
        || !(((instance).options).getCameraType()).isFirstPerson()
        || ((instance).player).isSpectator()
        || ((instance).debugEntries)
            .isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) {
      return;
    }
    final double n = (double) (BlockDeltaClient.animationController).equipProgress();
    if (Double.isFinite(n) && n < 1.0) {
      final int n2 = (guiGraphicsExtractor).guiWidth() / 2 - 10;
      final int n3 = (guiGraphicsExtractor).guiHeight() / 2 + 11;
      final int n4 = (int) (Math.max(0.0, n) * 20.0);
      (guiGraphicsExtractor).nextStratum();
      (guiGraphicsExtractor).fill(n2, n3, n2 + 20, n3 + 3, -14145496);
      if (n4 > 0) {
        (guiGraphicsExtractor).fill(n2, n3, n2 + n4, n3 + 3, -15279);
      }
    }
  }

  public static void renderCrosshair(
      final GuiGraphicsExtractor guiGraphicsExtractor, final float n, final boolean b) {
    final Minecraft instance = Minecraft.getInstance();
    final LocalPlayer player = (instance).player;
    if (b
        || player == null
        || (instance).level == null
        || !(player).isAlive()
        || (player).isSpectator()
        || !(((instance).options).keyUse).isDown()
        || !(player).isUsingItem()
        || (player).getUsedItemHand() != InteractionHand.MAIN_HAND
        || (player).hurtTime > 0) {
      (WeaponHudRenderer.medicalUseController).reset();
      return;
    }
    final ItemStack useItem = (player).getUseItem();
    final MedicalItemType forIdentifier =
        MedicalItemType.forIdentifier(
            (((DefaultedRegistry) BuiltInRegistries.ITEM).getKey((Object) (useItem).getItem()))
                .toString());
    if (forIdentifier == null || ((player).getMainHandItem()).getItem() != (useItem).getItem()) {
      (WeaponHudRenderer.medicalUseController).reset();
      return;
    }
    final HealingProgress updateHealingWithForm =
        (WeaponHudRenderer.medicalUseController)
            .updateHealingWithPreparationTicks(
                player,
                (instance).level,
                ((player).getInventory()).getSelectedSlot(),
                (useItem).getItem(),
                forIdentifier,
                (player).getTicksUsingItem(),
                n,
                (useItem).getDamageValue(),
                (player).getMaxHealth() - (player).getHealth(),
                (EffectiveConfiguration.configuration()).medicalPreparationTicks(forIdentifier));
    if (updateHealingWithForm == null) {
      return;
    }
    final int min = Math.min(160, (guiGraphicsExtractor).guiWidth() - 24);
    if (min < 80) {
      return;
    }
    final int n2 = ((guiGraphicsExtractor).guiWidth() - min) / 2;
    final int max =
        Math.max(
            12,
            Math.min(
                ((guiGraphicsExtractor).guiHeight() / 2 + (guiGraphicsExtractor).guiHeight() - 22)
                        / 2
                    - 19,
                (guiGraphicsExtractor).guiHeight() - 65));
    final MutableComponent translatable =
        Component.translatable(
            "blockdelta.medical.seconds",
            new Object[] {
              String.format(
                  Locale.ROOT,
                  "%.1f",
                  Double.valueOf(
                      Math.ceil((updateHealingWithForm).remainingSeconds() * 10.0) / 10.0))
            });
    final int width = ((instance).font).width((FormattedText) translatable);
    (guiGraphicsExtractor).nextStratum();
    (guiGraphicsExtractor).fill(n2, max, n2 + min, max + 25, -1071635418);
    (guiGraphicsExtractor).enableScissor(n2 + 6, max + 3, n2 + min - width - 12, max + 14);
    try {
      (guiGraphicsExtractor)
          .text(
              (instance).font, ((useItem).getHoverName()).getString(), n2 + 6, max + 4, -1, false);
    } finally {
      (guiGraphicsExtractor).disableScissor();
    }
    (guiGraphicsExtractor)
        .text((instance).font, (Component) translatable, n2 + min - width - 6, max + 4, -1, false);
    (guiGraphicsExtractor).fill(n2 + 6, max + 18, n2 + min - 6, max + 21, -9209734);
    final int n3 = (int) Math.round((double) (min - 12) * (updateHealingWithForm).progress());
    if (n3 > 0) {
      (guiGraphicsExtractor).fill(n2 + 6, max + 18, n2 + 6 + n3, max + 21, -723467);
    }
    final MutableComponent translatable2 =
        Component.translatable("blockdelta.medical.release_to_cancel");
    (guiGraphicsExtractor)
        .text(
            (instance).font,
            (Component) translatable2,
            ((guiGraphicsExtractor).guiWidth()
                    - ((instance).font).width((FormattedText) translatable2))
                / 2,
            max + 29,
            -1841433,
            true);
  }

  static {
    medicalUseController = new MedicalUseController();
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.medical;

import blockdelta.common.config.ServerConfigurationAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class MedicalItem extends Item {
  private final MedicalItemType medicalItem;

  public MedicalItemType definition() {
    return this.medicalItem;
  }

  public InteractionResult use(
      final Level level, final Player player, final InteractionHand interactionHand) {
    final ItemStack itemInHand = (player).getItemInHand(interactionHand);
    if (interactionHand != InteractionHand.MAIN_HAND
        || !(player).isAlive()
        || (player).isSpectator()
        || ((player).getHealth() >= (player).getMaxHealth() || (player).hurtTime > 0)
        || (itemInHand).getDamageValue() >= (this.medicalItem).capacityUnits()) {
      return (InteractionResult) InteractionResult.FAIL;
    }
    (player).startUsingItem(interactionHand);
    return (InteractionResult) InteractionResult.CONSUME;
  }

  private static void synchronizeHealth(final LivingEntity livingEntity) {
    if (livingEntity instanceof final ServerPlayer serverPlayer) {
      final FoodData foodData = (serverPlayer).getFoodData();
      ((serverPlayer).connection)
          .send(
              (Packet)
                  new ClientboundSetHealthPacket(
                      (serverPlayer).getHealth(),
                      (foodData).getFoodLevel(),
                      (foodData).getSaturationLevel()));
    }
    (livingEntity).stopUsingItem();
  }

  public int getUseDuration(final ItemStack itemStack, final LivingEntity livingEntity) {
    return 72000;
  }

  public void onUseTick(
      final Level level, final LivingEntity livingEntity, final ItemStack itemStack, final int n) {
    if ((level).isClientSide()) {
      return;
    }
    if (!(livingEntity).isAlive()
        || (livingEntity).hurtTime > 0
        || ((livingEntity instanceof Player && ((Player) livingEntity).isSpectator())
            || ((livingEntity).getUseItem() != itemStack
                || (livingEntity).getMainHandItem() != itemStack))
        || (livingEntity).getUsedItemHand() != InteractionHand.MAIN_HAND) {
      (livingEntity).stopUsingItem();
      return;
    }
    if ((livingEntity).getHealth() >= (livingEntity).getMaxHealth()) {
      synchronizeHealth(livingEntity);
      return;
    }
    final int damageValue = (itemStack).getDamageValue();
    final int n2 = (this.medicalItem).capacityUnits() - damageValue;
    if (n2 <= 0) {
      synchronizeHealth(livingEntity);
      return;
    }
    final int min =
        Math.min(
            n2,
            (this.medicalItem)
                .healingUnitsAtTick(
                    72000 - n + 1,
                    (ServerConfigurationAccess.configuration((level).getServer()))
                        .medicalPreparationTicks(this.medicalItem)));
    if (min <= 0) {
      return;
    }
    final float health = (livingEntity).getHealth();
    (livingEntity).heal(Math.min((float) min / 5.0f, (livingEntity).getMaxHealth() - health));
    final int min2 =
        Math.min(
            n2,
            (int) Math.ceil(Math.max(0.0f, (livingEntity).getHealth() - health) * 5.0f - 1.0E-4f));
    if (!(livingEntity instanceof Player) || !(((Player) livingEntity).getAbilities()).instabuild) {
      if (min2 >= n2) {
        synchronizeHealth(livingEntity);
        (itemStack).shrink(1);
        return;
      }
      if (min2 > 0) {
        (itemStack).setDamageValue(damageValue + min2);
      }
    }
    if ((livingEntity).getHealth() >= (livingEntity).getMaxHealth()) {
      synchronizeHealth(livingEntity);
    }
  }

  public MedicalItem(final MedicalItemType medicalItem, final Item.Properties properties) {
    super(properties.durability(medicalItem.capacityUnits()));
    this.medicalItem = medicalItem;
  }
}

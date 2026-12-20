//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

public final class ServerItemDropper {
  private ServerItemDropper() {}

  public static void dropItem(final ServerPlayer serverPlayer, final ItemStack itemStack) {
    (serverPlayer).drop(itemStack, false, Prediction.SERVER_ONLY);
  }
}

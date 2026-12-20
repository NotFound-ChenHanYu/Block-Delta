//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import net.minecraft.world.item.ItemStack;

public class MinecraftItemIdentityAdapter implements ItemIdentityAdapter<ItemStack> {
  @Override
  public void clearIdentity(final ItemStack itemStack) {
    WeaponItemIdentity.clearIdentity(itemStack);
  }

  @Override
  public void setIdentity(final ItemStack itemStack, final String s, final String s2) {
    WeaponItemIdentity.setInstanceId(itemStack, s);
    WeaponItemIdentity.setForm(itemStack, s2);
  }

  @Override
  public String instanceId(final ItemStack itemStack) {
    return WeaponItemIdentity.instanceId(itemStack);
  }

  @Override
  public boolean isWeaponStack(final ItemStack itemStack) {
    return ServerAttackRequests.isWeaponStack(itemStack);
  }
}

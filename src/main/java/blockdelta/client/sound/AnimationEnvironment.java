//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.common.weapon.PlayerInputState;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.Set;

public interface AnimationEnvironment {
  String DEFAULT_FORM = "default";

  PlayerInputState input();

  default boolean isPrivateSingleplayer() {
    return false;
  }

  default void onAttackDamageTime(final String s, final boolean b, final int n, final long n2) {}

  void stopSound(final Object p0);

  default boolean shadersDisabled() {
    return true;
  }

  void sendAttackRequest(final String p0, final int p1, final int p2, final long p3);

  default void selectForm(final String s) {}

  default Object heldItemIdentity(final String s, final boolean b) {
    return null;
  }

  default void synchronizeAnimation(
      final String s, final String s2, final boolean b, final String s3, final double n) {}

  default Object playNonSpatialSound(final String s, final boolean b) {
    return (this).playOneShotSound(s);
  }

  boolean canSendAttackRequests();

  default String selectedForm(final String s, final boolean b) {
    return DEFAULT_FORM;
  }

  default Object currentLevel() {
    return null;
  }

  default void preloadTextures(final WeaponDefinition weaponDefinition, final Set<String> set) {}

  default Object playSound(final String s, final boolean b, final boolean b2) {
    return (this).playNonSpatialSound(s, b);
  }

  Object playOneShotSound(final String p0);
}

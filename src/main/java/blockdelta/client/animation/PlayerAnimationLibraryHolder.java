//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import java.io.IOException;

public final class PlayerAnimationLibraryHolder {
  public static final PlayerAnimationLibrary animationLibrary;

  private static PlayerAnimationLibrary instance() {
    try {
      return new PlayerAnimationLibrary();
    } catch (final IOException cause) {
      throw new IllegalStateException("无法读取真人动作资源", cause);
    }
  }

  static {
    animationLibrary = instance();
  }

  private PlayerAnimationLibraryHolder() {}
}

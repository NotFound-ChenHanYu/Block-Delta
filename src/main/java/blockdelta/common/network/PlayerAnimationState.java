//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import java.util.Objects;
import java.util.UUID;

public record PlayerAnimationState(
    UUID player,
    String dimension,
    boolean enabled,
    String weapon,
    String form,
    String clip,
    boolean offhand,
    long revision,
    double elapsed) {
  public String weapon() {
    return this.weapon;
  }

  public long revision() {
    return this.revision;
  }

  public PlayerAnimationState {
    Objects.requireNonNull(player);
    Objects.requireNonNull(dimension);
    Objects.requireNonNull(weapon);
    Objects.requireNonNull(form);
    Objects.requireNonNull(clip);
    if ((dimension).isEmpty()
        || (dimension).length() > 256
        || (weapon).length() > 80
        || !(form).matches("[a-z0-9_]{1,32}")
        || !(clip).matches("[a-z0-9_]{1,32}")
        || revision < 0L
        || !Double.isFinite(elapsed)
        || elapsed < 0.0
        || elapsed > 600.0) {
      throw new IllegalArgumentException("无效玩家动作同步状态");
    }
  }

  public boolean enabled() {
    return this.enabled;
  }

  public String dimension() {
    return this.dimension;
  }

  public UUID player() {
    return this.player;
  }

  public String clip() {
    return this.clip;
  }

  public boolean offhand() {
    return this.offhand;
  }

  public String form() {
    return this.form;
  }

  public double elapsed() {
    return this.elapsed;
  }
}

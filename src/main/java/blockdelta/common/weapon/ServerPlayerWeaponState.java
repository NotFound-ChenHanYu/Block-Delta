//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.client.animation.PlayerAnimationLibrary;
import blockdelta.client.animation.PlayerAnimationLibraryHolder;
import blockdelta.client.animation.ServerAnimationController;
import blockdelta.common.network.RevisionTimestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public final class ServerPlayerWeaponState {
  public final Map<UUID, RevisionTimestamp> revisionTimestampByUUID;
  public Object lastLevel;
  public final ServerAnimationController serverAnimationController;

  public ServerPlayerWeaponState() {
    final AtomicLong atomicLong = ServerWeaponHooks.atomicLong;
    Objects.requireNonNull(atomicLong);
    this.serverAnimationController =
        new ServerAnimationController(
            atomicLong::incrementAndGet,
            (weaponDefinition, s, s3) -> {
              final PlayerAnimationLibrary animationLibrary =
                  PlayerAnimationLibraryHolder.animationLibrary;
              String weaponId;
              if (weaponDefinition == null) {
                weaponId = "";
              } else {
                weaponId = (weaponDefinition).weaponId();
              }
              String s5 = null;
              if (weaponDefinition == null) {
                if ((s3).equals("punch")) {
                  s5 = "attack1";
                  return (animationLibrary).clipDuration(weaponId, s, s5);
                }
              }
              return (animationLibrary).clipDuration(weaponId, s, s5);
            });
    this.revisionTimestampByUUID = new HashMap<UUID, RevisionTimestamp>();
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class ListenerPositionProvider {
  private static Supplier<Vec3> vec3Supplier;

  static {
    ListenerPositionProvider.vec3Supplier =
        (() -> {
          final Entity entity = Minecraft.getInstance().getCameraEntity();
          Vec3 vec3;
          if (entity == null) {
            vec3 = Vec3.ZERO;
          } else {
            vec3 = (entity).getEyePosition();
          }
          return vec3;
        });
  }

  public static void reset() {
    SpatialAudioRuntime.initialize(
        s -> SoundEvent.createVariableRangeEvent(Identifier.parse(s)),
        (() -> (FabricLoader.getInstance()).isModLoaded("sound_physics_remastered")),
        (() -> ListenerPositionProvider.vec3Supplier.get()));
  }

  private ListenerPositionProvider() {}

  public static void setListenerPosition(final Supplier<Vec3> obj) {
    ListenerPositionProvider.vec3Supplier = Objects.requireNonNull(obj);
    reset();
  }
}

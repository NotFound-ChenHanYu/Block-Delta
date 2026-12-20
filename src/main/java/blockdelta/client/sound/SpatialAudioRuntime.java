//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import blockdelta.common.world.Vector3dValue;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class SpatialAudioRuntime {
  private static Object currentLevel;
  private static ReverbParameters reverbParameters;
  public static final blockdelta.client.sound.AcousticRayBudget attackRequestGate;
  private static final LinkedHashSet<FollowingSoundInstance> linkedHashSet;
  public static BooleanSupplier disabledSupplier;
  private static Supplier<Vec3> vec3Supplier;
  private static Function<String, SoundEvent> soundEventSupplier;
  private static long lastReverbUpdateTick;

  public static SpatialAudioBackend backend() {
    return new MinecraftSpatialAudioBackend();
  }

  public static Object playFollowingSound(
      final UUID uuid, final String s, final boolean b, final float n) {
    final Minecraft instance = Minecraft.getInstance();
    if (SpatialAudioRuntime.soundEventSupplier == null
        || s == null
        || !(s).startsWith("blockdelta:")
        || (instance).level == null) {
      return null;
    }
    final Player playerByUUID = ((instance).level).getPlayerByUUID(uuid);
    if (playerByUUID == null
        || !(playerByUUID).isAlive()
        || (playerByUUID).isRemoved()
        || (playerByUUID).isSpectator()) {
      return null;
    }
    updateSoundEnvironment((instance).level);
    final double distanceTo =
        (SpatialAudioRuntime.vec3Supplier.get()).distanceTo((playerByUUID).getEyePosition());
    if (distanceTo > 24.0) {
      return null;
    }
    (SpatialAudioRuntime.linkedHashSet)
        .removeIf(followingSoundInstance -> {
          Label_0003_1:
          {
            if (!(followingSoundInstance).isStopped()) {
              if ((followingSoundInstance).ageTicks > 20) {
                if (!(instance.getSoundManager())
                    .isActive((SoundInstance) followingSoundInstance)) {
                  break Label_0003_1;
                }
              }
              return false;
            }
          }
          (SpatialAudioRuntime.attackRequestGate).forgetSource(followingSoundInstance);
          return true;
        });
    while ((SpatialAudioRuntime.linkedHashSet).size() >= 64) {
      final FollowingSoundInstance o = (SpatialAudioRuntime.linkedHashSet).iterator().next();
      stopSound(o);
      (SpatialAudioRuntime.linkedHashSet).remove(o);
    }
    final SoundEvent soundEvent = SpatialAudioRuntime.soundEventSupplier.apply(s);
    if (soundEvent == null) {
      return null;
    }
    final FollowingSoundInstance e =
        new FollowingSoundInstance(
            soundEvent,
            uuid,
            b,
            n,
            (instance).level,
            !(uuid).equals(((instance).player == null) ? null : ((instance).player).getUUID()));
    (SpatialAudioRuntime.linkedHashSet).add(e);
    final int n2 =
        (uuid).equals(((instance).player == null) ? null : ((instance).player).getUUID())
            ? 0
            : ((int) Math.round(distanceTo / 343.0 * 20.0));
    if (n2 > 0) {
      ((instance).getSoundManager()).playDelayed((SoundInstance) e, n2);
    } else {
      ((instance).getSoundManager()).play((SoundInstance) e);
    }
    return e;
  }

  private static Vector3dValue vector(final Vec3 vec3) {
    return new Vector3dValue((vec3).x, (vec3).y, (vec3).z);
  }

  private static AcousticRayResult traceAcoustics(
      final Vector3dValue vector3dValue, final Vector3dValue vector3dValue2) {
    final Minecraft instance = Minecraft.getInstance();
    if ((instance).level == null || (instance).player == null) {
      return null;
    }
    final Vec3 vec3 = new Vec3((vector3dValue).x(), (vector3dValue).y(), (vector3dValue).z());
    final BlockHitResult clip =
        ((instance).level)
            .clip(
                new ClipContext(
                    vec3,
                    new Vec3((vector3dValue2).x(), (vector3dValue2).y(), (vector3dValue2).z()),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    (Entity) (instance).player));
    if ((clip).getType() == HitResult.Type.MISS) {
      return null;
    }
    final SoundType soundType =
        (((instance).level).getBlockState((clip).getBlockPos())).getSoundType();
    return new AcousticRayResult(
        (vec3).distanceTo((clip).getLocation()),
        (soundType != SoundType.WOOL && soundType != SoundType.SNOW && soundType != SoundType.GRASS)
            ? ((soundType == SoundType.WOOD)
                ? 0.55f
                : ((soundType != SoundType.METAL && soundType != SoundType.GLASS) ? 0.75f : 0.9f))
            : 0.2f,
        (soundType == SoundType.GLASS)
            ? 0.5f
            : ((soundType == SoundType.WOOD)
                ? 0.35f
                : ((soundType != SoundType.WOOL && soundType != SoundType.SNOW) ? 0.12f : 0.18f)));
  }

  public static AcousticFilterParameters filterForSound(final Object o, final Vec3 vec3) {
    final Minecraft instance = Minecraft.getInstance();
    if ((instance).level == null
        || (instance).player == null
        || (SpatialAudioRuntime.disabledSupplier).getAsBoolean()) {
      return AcousticFilterParameters.acousticFilterParameters;
    }
    final long gameTime = ((instance).level).getGameTime();
    final Vec3 vec4 = SpatialAudioRuntime.vec3Supplier.get();
    if ((SpatialAudioRuntime.lastReverbUpdateTick == Long.MIN_VALUE
            || gameTime < SpatialAudioRuntime.lastReverbUpdateTick
            || gameTime - SpatialAudioRuntime.lastReverbUpdateTick >= 10L)
        && (SpatialAudioRuntime.attackRequestGate).tryConsume(gameTime, 6)) {
      SpatialAudioRuntime.reverbParameters =
          ReverbEstimator.estimateReverb(vector(vec4), SpatialAudioRuntime::traceAcoustics);
      SpatialAudioRuntime.lastReverbUpdateTick = gameTime;
    }
    if (!(SpatialAudioRuntime.attackRequestGate).tryConsumeForSource(o, gameTime, 3)) {
      return null;
    }
    return ReverbEstimator.estimateFilter(
        vector(vec4),
        vector(vec3),
        SpatialAudioRuntime.reverbParameters,
        SpatialAudioRuntime::traceAcoustics,
        ((instance).player).isUnderWater());
  }

  public static void stopSound(final Object o) {
    if (o instanceof final FollowingSoundInstance followingSoundInstance) {
      followingSoundInstance.updatePosition();
    }
    if (o instanceof final SoundInstance soundInstance) {
      ((Minecraft.getInstance()).getSoundManager()).stop(soundInstance);
    }
  }

  public static void initialize(
      final Function<String, SoundEvent> obj,
      final BooleanSupplier obj2,
      final Supplier<Vec3> obj3) {
    if (SpatialAudioRuntime.soundEventSupplier != null) {
      return;
    }
    SpatialAudioRuntime.soundEventSupplier = Objects.requireNonNull(obj);
    SpatialAudioRuntime.disabledSupplier = Objects.requireNonNull(obj2);
    SpatialAudioRuntime.vec3Supplier = Objects.requireNonNull(obj3);
  }

  public static void updateSoundEnvironment(final Object currentLevel) {
    if (SpatialAudioRuntime.currentLevel == currentLevel) {
      return;
    }
    (SpatialAudioRuntime.linkedHashSet).forEach(SpatialAudioRuntime::stopSound);
    (SpatialAudioRuntime.linkedHashSet).clear();
    (SpatialAudioRuntime.attackRequestGate).clear();
    SpatialAudioRuntime.currentLevel = currentLevel;
    SpatialAudioRuntime.reverbParameters = ReverbParameters.reverbParameters;
    SpatialAudioRuntime.lastReverbUpdateTick = Long.MIN_VALUE;
  }

  static {
    linkedHashSet = new LinkedHashSet<FollowingSoundInstance>();
    attackRequestGate = new blockdelta.client.sound.AcousticRayBudget();
    SpatialAudioRuntime.lastReverbUpdateTick = Long.MIN_VALUE;
    SpatialAudioRuntime.reverbParameters = ReverbParameters.reverbParameters;
  }

  public static Object playLocalSound(final String s, final boolean b) {
    final LocalPlayer player = (Minecraft.getInstance()).player;
    return (player == null) ? null : playFollowingSound((player).getUUID(), s, b, 1.0f);
  }

  private SpatialAudioRuntime() {}
}

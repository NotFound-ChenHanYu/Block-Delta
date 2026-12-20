//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.MinecraftClientAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.dimension.DimensionType;

public final class CelestialLightingSampler {
  private CelestialLightingSampler() {}

  public static CelestialLighting sample() {
    final Minecraft instance = Minecraft.getInstance();
    if (instance.level == null
        || instance.level.dimensionType().skybox() != DimensionType.Skybox.OVERWORLD) {
      return CelestialLighting.celestialLighting;
    }
    final float gameTimeDeltaPartialTick =
        instance.getDeltaTracker().getGameTimeDeltaPartialTick(false);
    final EnvironmentAttributeProbe attributeProbe =
        MinecraftClientAccess.camera().attributeProbe();
    return CelestialLighting.fromSkyAngles(
        (float) attributeProbe.getValue(EnvironmentAttributes.SUN_ANGLE, gameTimeDeltaPartialTick)
            * 0.017453292f,
        (float) attributeProbe.getValue(EnvironmentAttributes.MOON_ANGLE, gameTimeDeltaPartialTick)
            * 0.017453292f,
        instance.level.getRainLevel(gameTimeDeltaPartialTick));
  }
}

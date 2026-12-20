// 
// Decompiled by Procyon v0.6.0
// 

package blockdelta.client.render;

import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import blockdelta.client.MinecraftClientAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.client.Minecraft;

public final class CelestialLightingSampler
{
    private CelestialLightingSampler() {
    }
    
    public static CelestialLighting i1liiLLiIIlIIlLI1LLi() {
        final Minecraft instance = Minecraft.getInstance();
        if (instance.level == null || instance.level.dimensionType().skybox() != DimensionType.Skybox.OVERWORLD) {
            return CelestialLighting.celestialLighting;
        }
        final float gameTimeDeltaPartialTick = instance.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        final EnvironmentAttributeProbe attributeProbe = MinecraftClientAccess.camera().attributeProbe();
        final float n = 0.017453292f;
        return CelestialLighting.ILiLiI11LiL1lLL1llI1((float)attributeProbe.getValue(EnvironmentAttributes.SUN_ANGLE, gameTimeDeltaPartialTick) * n, (float)attributeProbe.getValue(EnvironmentAttributes.MOON_ANGLE, gameTimeDeltaPartialTick) * n, instance.level.getRainLevel(gameTimeDeltaPartialTick));
    }
}

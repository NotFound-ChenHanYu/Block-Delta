//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;

public final class EffectiveConfiguration {
  public static boolean canEditGlassBreaking() {
    final Minecraft instance = Minecraft.getInstance();
    return (instance).getSingleplayerServer() != null
        || ((instance).level == null && (instance).getConnection() == null);
  }

  public static boolean canEditGameplaySettings() {
    return (Minecraft.getInstance()).level == null || isPrivateSingleplayer();
  }

  public static boolean isPrivateSingleplayer() {
    final IntegratedServer singleplayerServer = (Minecraft.getInstance()).getSingleplayerServer();
    return singleplayerServer != null
        && !(singleplayerServer).isDedicatedServer()
        && !(singleplayerServer).isPublished();
  }

  public static ModConfiguration configuration() {
    return ConfigurationStore.effectiveConfiguration(isPrivateSingleplayer());
  }

  private EffectiveConfiguration() {}
}

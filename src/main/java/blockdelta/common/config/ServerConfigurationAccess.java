//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

import net.minecraft.server.MinecraftServer;

public final class ServerConfigurationAccess {
  public static ModConfiguration configuration(final MinecraftServer minecraftServer) {
    return ConfigurationStore.effectiveConfiguration(
        minecraftServer != null
            && !(minecraftServer).isDedicatedServer()
            && !(minecraftServer).isPublished());
  }

  public static boolean glassBreakingEnabled(final MinecraftServer minecraftServer) {
    return minecraftServer != null && (ConfigurationStore.currentConfiguration).glassBreaking();
  }

  private ServerConfigurationAccess() {}
}

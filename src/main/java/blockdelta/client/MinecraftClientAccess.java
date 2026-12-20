//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MinecraftClientAccess {
  public static boolean isInWorld() {
    return (ModKeyBindings.INSPECT).isDown();
  }

  public static Camera camera() {
    return ((Minecraft.getInstance()).gameRenderer).mainCamera();
  }

  public static void setScreen(final Screen screen) {
    ((Minecraft.getInstance()).gui).setScreen(screen);
  }

  public static boolean isScreenOpen() {
    return ((Minecraft.getInstance()).gui).screen() != null;
  }

  public static void showMessage(final Component component) {
    ((((Minecraft.getInstance()).gui).hud).getChat()).addClientSystemMessage(component);
  }

  private MinecraftClientAccess() {}
}

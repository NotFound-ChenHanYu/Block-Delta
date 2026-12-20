//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.screen;

import net.minecraft.network.chat.Component;

public record PositionedText(Component text, int x, int y, int width) {
  public int x() {
    return this.x;
  }

  public int width() {
    return this.width;
  }

  public Component text() {
    return this.text;
  }

  public int y() {
    return this.y;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

public record ItemRenderContext(WeaponDisplayState display, boolean gui, boolean held) {
  public ItemRenderContext(final WeaponDisplayState display, final boolean gui) {
    this(display, gui, false);
  }
}

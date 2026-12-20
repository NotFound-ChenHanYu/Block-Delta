//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class ModKeyBindings {
  private static final KeyMapping.Category keyMappingCategory;
  public static final KeyMapping FINE_ANIMATIONS;
  public static final KeyMapping CRAWL;
  public static final KeyMapping INSPECT;

  public static void register() {
    KeyMappingHelper.registerKeyMapping(ModKeyBindings.CRAWL);
    KeyMappingHelper.registerKeyMapping(ModKeyBindings.INSPECT);
    KeyMappingHelper.registerKeyMapping(ModKeyBindings.FINE_ANIMATIONS);
  }

  static {
    keyMappingCategory =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("blockdelta", "controls"));
    FINE_ANIMATIONS =
        new KeyMapping("key.blockdelta.fine_animations", 65, ModKeyBindings.keyMappingCategory);
    CRAWL = new KeyMapping("key.blockdelta.crawl", 29, ModKeyBindings.keyMappingCategory);
    INSPECT = new KeyMapping("key.blockdelta.inspect", 28, ModKeyBindings.keyMappingCategory);
  }

  private ModKeyBindings() {}
}

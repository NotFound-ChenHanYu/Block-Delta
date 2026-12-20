//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.screen.ConfigurationScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class BlockDeltaModMenu implements ModMenuApi {
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    return (ConfigScreenFactory<?>) ConfigurationScreen::new;
  }
}

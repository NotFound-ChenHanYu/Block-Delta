//
// Decompiled by Procyon v0.6.0
//

package blockdelta.resources;

import blockdelta.client.render.ShaderPackTextureGenerator;
import java.util.List;

public final class ShaderPackTexturePaths {
  public static final List<String> GENERATED_TEXTURE_PATHS;

  private ShaderPackTexturePaths() {}

  static {
    GENERATED_TEXTURE_PATHS = ShaderPackTextureGenerator.collectTexturePaths();
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.util.List;

public enum MaterialTextureKind {
  BASE(""),
  NORMAL("_n"),
  SPECULAR("_s"),
  EFFECT("_fx");

  public final String filenameSuffix;
  public static final List<MaterialTextureKind> textureKinds;

  private MaterialTextureKind(final String filenameSuffix) {
    this.filenameSuffix = filenameSuffix;
  }

  static {
    textureKinds =
        List.of(
            MaterialTextureKind.NORMAL, MaterialTextureKind.SPECULAR, MaterialTextureKind.EFFECT);
  }
}

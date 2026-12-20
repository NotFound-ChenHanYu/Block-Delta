package blockdelta.internal;

/** Compiler enum dispatch table recovered from bytecode. */
public final class MaterialKindSwitchTable {
  public static final int[] INDEX_BY_KIND =
      new int[blockdelta.client.render.MaterialTextureKind.values().length];

  static {
    INDEX_BY_KIND[blockdelta.client.render.MaterialTextureKind.BASE.ordinal()] = 1;
    INDEX_BY_KIND[blockdelta.client.render.MaterialTextureKind.NORMAL.ordinal()] = 2;
    INDEX_BY_KIND[blockdelta.client.render.MaterialTextureKind.SPECULAR.ordinal()] = 3;
    INDEX_BY_KIND[blockdelta.client.render.MaterialTextureKind.EFFECT.ordinal()] = 4;
  }

  private MaterialKindSwitchTable() {}
}

package blockdelta.internal;

/** Compiler enum dispatch table recovered from bytecode. */
public final class MaterialEffectSwitchTable {
  public static final int[] INDEX_BY_EFFECT =
      new int[blockdelta.client.render.MaterialEffect.values().length];

  static {
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.NONE.ordinal()] = 1;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.SCREEN.ordinal()] = 2;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.ENERGY.ordinal()] = 3;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.GEM.ordinal()] = 4;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.STARFIELD.ordinal()] = 5;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.IRIDESCENT.ordinal()] = 6;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.VOLUME.ordinal()] = 7;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.BLOOD.ordinal()] = 8;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.JADE.ordinal()] = 9;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.PEARL.ordinal()] = 10;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.OCEAN.ordinal()] = 11;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.HOLOGRAM.ordinal()] = 12;
    INDEX_BY_EFFECT[blockdelta.client.render.MaterialEffect.ELEGY.ordinal()] = 13;
  }

  private MaterialEffectSwitchTable() {}
}

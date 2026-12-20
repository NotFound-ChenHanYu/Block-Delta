package blockdelta.internal;

/** Compiler enum dispatch table recovered from bytecode. */
public final class LimbBoneSwitchTable {
  public static final int[] INDEX_BY_BONE =
      new int[blockdelta.client.animation.LimbBone.values().length];

  static {
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.RIGHT_UPPER_ARM.ordinal()] = 1;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.RIGHT_FOREARM.ordinal()] = 2;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.LEFT_UPPER_ARM.ordinal()] = 3;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.LEFT_FOREARM.ordinal()] = 4;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.RIGHT_THIGH.ordinal()] = 5;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.RIGHT_SHIN.ordinal()] = 6;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.LEFT_THIGH.ordinal()] = 7;
    INDEX_BY_BONE[blockdelta.client.animation.LimbBone.LEFT_SHIN.ordinal()] = 8;
  }

  private LimbBoneSwitchTable() {}
}

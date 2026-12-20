//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.config;

public enum EquipMode {
  RANDOM,
  NORMAL,
  SPECIAL;

  public blockdelta.common.config.EquipMode next() {
    return values()[(this.ordinal() + 1) % values().length];
  }
}

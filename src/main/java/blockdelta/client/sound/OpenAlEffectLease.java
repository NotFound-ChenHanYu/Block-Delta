//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record OpenAlEffectLease(long context, int slot, int effect, long until) {
  public int slot() {
    return this.slot;
  }

  public long until() {
    return this.until;
  }

  public long context() {
    return this.context;
  }

  public int effect() {
    return this.effect;
  }
}

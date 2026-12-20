//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public final class OpenAlEffectBudget {
  private long audioContext;
  private int allocatedEffects;
  public static final int MAX_EFFECTS_PER_CONTEXT = 8;

  public synchronized boolean reserve(final long currentRequestKey) {
    if (currentRequestKey == 0L) {
      return false;
    }
    if (this.audioContext != currentRequestKey) {
      this.audioContext = currentRequestKey;
      this.allocatedEffects = 0;
    }
    if (this.allocatedEffects >= 8) {
      return false;
    }
    ++this.allocatedEffects;
    return true;
  }

  public synchronized void release(final long n) {
    if (this.audioContext == n && this.allocatedEffects > 0) {
      --this.allocatedEffects;
    }
  }
}

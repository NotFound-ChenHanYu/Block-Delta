//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Objects;

public final class AcousticRayBudget {
  private long lastTick;
  private final IdentityHashMap<Object, blockdelta.client.sound.AcousticRayRequest>
      attackRequestEntryByName;
  private final ArrayDeque<blockdelta.client.sound.AcousticRayRequest> arrayDeque;
  private int remainingBudget;
  public static final int MAX_RAYS_PER_TICK = 24;

  public boolean tryConsume(final long n, final int n2) {
    if (n2 < 0 || n2 > 24) {
      throw new IllegalArgumentException("Invalid acoustic ray count");
    }
    this.beginTick(n);
    if (n2 > this.remainingBudget) {
      return false;
    }
    this.remainingBudget -= n2;
    return true;
  }

  private void beginTick(final long lastTick) {
    if (this.lastTick != lastTick) {
      if (lastTick < this.lastTick) {
        (this.arrayDeque).clear();
        (this.attackRequestEntryByName).clear();
      }
      this.lastTick = lastTick;
      this.remainingBudget = 24;
    }
  }

  public void forgetSource(final Object key) {
    final blockdelta.client.sound.AcousticRayRequest o =
        (this.attackRequestEntryByName).remove(key);
    if (o != null) {
      (this.arrayDeque).remove(o);
    }
  }

  public AcousticRayBudget() {
    this.arrayDeque = new ArrayDeque<blockdelta.client.sound.AcousticRayRequest>();
    this.attackRequestEntryByName =
        new IdentityHashMap<Object, blockdelta.client.sound.AcousticRayRequest>();
    this.lastTick = Long.MIN_VALUE;
    this.remainingBudget = 24;
  }

  public boolean tryConsumeForSource(final Object o, final long lastRequestTick, final int n) {
    Objects.requireNonNull(o);
    if (n < 0 || n > 24) {
      throw new IllegalArgumentException("Invalid acoustic ray count");
    }
    this.beginTick(lastRequestTick);
    while (!(this.arrayDeque).isEmpty()
        && lastRequestTick - ((this.arrayDeque).peekFirst()).lastRequestTick > 1L) {
      (this.attackRequestEntryByName).remove(((this.arrayDeque).removeFirst()).requestKey);
    }
    blockdelta.client.sound.AcousticRayRequest attackRequestEntry =
        (this.attackRequestEntryByName).get(o);
    if (attackRequestEntry == null) {
      attackRequestEntry = new blockdelta.client.sound.AcousticRayRequest(o, lastRequestTick);
      (this.attackRequestEntryByName).put(o, attackRequestEntry);
      (this.arrayDeque).addLast(attackRequestEntry);
    } else {
      (attackRequestEntry).lastRequestTick = lastRequestTick;
    }
    if ((this.arrayDeque).peekFirst() == attackRequestEntry && n <= this.remainingBudget) {
      (this.arrayDeque).removeFirst();
      (this.attackRequestEntryByName).remove(o);
      this.remainingBudget -= n;
      return true;
    }
    return false;
  }

  public void clear() {
    (this.arrayDeque).clear();
    (this.attackRequestEntryByName).clear();
    this.lastTick = Long.MIN_VALUE;
    this.remainingBudget = 24;
  }
}

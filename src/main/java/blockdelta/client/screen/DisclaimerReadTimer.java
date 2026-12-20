//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.screen;

public final class DisclaimerReadTimer {
  private long endReachedAtMillis;
  private long currentTimeMillis;
  public static final long ACCEPTANCE_DELAY_MILLIS = 30000L;
  private static final int INITIAL_COUNTDOWN_SECONDS = 30;

  public void update(final boolean b, final boolean b2, final long n) {
    this.currentTimeMillis = n;
    if (this.endReachedAtMillis < 0L && (b || b2)) {
      this.endReachedAtMillis = n;
    }
  }

  public boolean hasReachedEnd() {
    return this.endReachedAtMillis >= 0L;
  }

  public boolean mayAccept() {
    return this.endReachedAtMillis >= 0L
        && this.currentTimeMillis - this.endReachedAtMillis >= 30000L;
  }

  public int remainingSeconds() {
    if (this.endReachedAtMillis < 0L) {
      return blockdelta.client.screen.DisclaimerReadTimer.INITIAL_COUNTDOWN_SECONDS;
    }
    final long n = 30000L - (this.currentTimeMillis - this.endReachedAtMillis);
    if (n <= 0L) {
      return 0;
    }
    return (int) ((n + 999L) / 1000L);
  }

  public DisclaimerReadTimer() {
    this.endReachedAtMillis = -1L;
  }
}

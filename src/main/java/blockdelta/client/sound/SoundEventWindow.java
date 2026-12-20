//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

import java.util.Objects;

public record SoundEventWindow(
    String event, double start, double end, boolean stopOnSequenceExit, double duration) {
  public double end() {
    return this.end;
  }

  public SoundEventWindow {
    Objects.requireNonNull(event, "event");
    if (!Double.isFinite(start)
        || !Double.isFinite(end)
        || start < 0.0
        || end < start
        || !Double.isFinite(duration)
        || duration < 0.0
        || duration > 120.0) {
      throw new IllegalArgumentException("Invalid sound marker timing");
    }
  }

  public String event() {
    return this.event;
  }

  public double duration() {
    return this.duration;
  }

  public double start() {
    return this.start;
  }

  public boolean stopOnSequenceExit() {
    return this.stopOnSequenceExit;
  }

  public SoundEventWindow(
      final String event, final double start, final double end, final boolean stopOnSequenceExit) {
    this(event, start, end, stopOnSequenceExit, 0.0);
  }
}

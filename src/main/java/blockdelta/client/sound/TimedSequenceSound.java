//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record TimedSequenceSound(Object instance, double until, boolean stopOnSequenceExit) {
  public double until() {
    return this.until;
  }

  public boolean stopOnSequenceExit() {
    return this.stopOnSequenceExit;
  }

  public Object instance() {
    return this.instance;
  }
}

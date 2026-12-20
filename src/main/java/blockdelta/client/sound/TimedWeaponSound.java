//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record TimedWeaponSound(Object instance, double until, boolean stopOnExit, boolean weapon) {
  public double until() {
    return this.until;
  }

  public boolean weapon() {
    return this.weapon;
  }

  public Object instance() {
    return this.instance;
  }

  public boolean stopOnExit() {
    return this.stopOnExit;
  }
}

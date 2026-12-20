//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record ScalarKeyframe(
    double time, float value, String interpolation, float arrive, float leave) {
  public float value() {
    return this.value;
  }

  public double time() {
    return this.time;
  }

  public float arrive() {
    return this.arrive;
  }

  public float leave() {
    return this.leave;
  }

  public String interpolation() {
    return this.interpolation;
  }
}

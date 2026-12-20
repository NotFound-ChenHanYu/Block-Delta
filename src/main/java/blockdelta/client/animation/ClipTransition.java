//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record ClipTransition(String clip, double time, AnimationSnapshot sourceSnapshot) {
  public String clip() {
    return this.clip;
  }

  public AnimationSnapshot sourceSnapshot() {
    return this.sourceSnapshot;
  }

  public ClipTransition(final String clip, final double time) {
    this(clip, time, null);
  }

  public double time() {
    return this.time;
  }
}

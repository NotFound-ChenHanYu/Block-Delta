//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record ReverbParameters(float wetGain, float decaySeconds) {
  public static final ReverbParameters reverbParameters;

  public float decaySeconds() {
    return this.decaySeconds;
  }

  static {
    reverbParameters = new ReverbParameters(0.0f, 0.2f);
  }

  public ReverbParameters {
    if (!ReverbEstimator.isFinite(wetGain)
        || !Float.isFinite(decaySeconds)
        || decaySeconds < 0.1f
        || decaySeconds > 20.0f) {
      throw new IllegalArgumentException("Invalid acoustic room");
    }
  }

  public float wetGain() {
    return this.wetGain;
  }
}

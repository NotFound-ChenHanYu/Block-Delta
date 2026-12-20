//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record AcousticFilterParameters(
    float gain, float highFrequency, float wetGain, float decaySeconds) {
  public static final AcousticFilterParameters acousticFilterParameters;

  public float wetGain() {
    return this.wetGain;
  }

  public AcousticFilterParameters interpolate(
      final AcousticFilterParameters acousticFilterParameters, final float n) {
    if (!ReverbEstimator.isFinite(n)) {
      throw new IllegalArgumentException("Invalid acoustic blend");
    }
    return new AcousticFilterParameters(
        this.gain + ((acousticFilterParameters).gain() - this.gain) * n,
        this.highFrequency + ((acousticFilterParameters).highFrequency() - this.highFrequency) * n,
        this.wetGain + ((acousticFilterParameters).wetGain() - this.wetGain) * n,
        this.decaySeconds + ((acousticFilterParameters).decaySeconds() - this.decaySeconds) * n);
  }

  public float gain() {
    return this.gain;
  }

  static {
    acousticFilterParameters = new AcousticFilterParameters(1.0f, 1.0f, 0.0f, 0.2f);
  }

  public float highFrequency() {
    return this.highFrequency;
  }

  public float decaySeconds() {
    return this.decaySeconds;
  }

  public AcousticFilterParameters {
    if (!ReverbEstimator.isFinite(gain)
        || !ReverbEstimator.isFinite(highFrequency)
        || !ReverbEstimator.isFinite(wetGain)
        || !Float.isFinite(decaySeconds)
        || decaySeconds < 0.1f
        || decaySeconds > 20.0f) {
      throw new IllegalArgumentException("Invalid acoustic profile");
    }
  }
}

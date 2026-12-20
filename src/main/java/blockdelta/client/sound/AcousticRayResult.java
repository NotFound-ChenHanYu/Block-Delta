//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public record AcousticRayResult(double distance, float reflectivity, float transmission) {
  public float reflectivity() {
    return this.reflectivity;
  }

  public float transmission() {
    return this.transmission;
  }

  public AcousticRayResult {
    if (!Double.isFinite(distance)
        || distance < 0.0
        || !ReverbEstimator.isFinite(reflectivity)
        || !ReverbEstimator.isFinite(transmission)) {
      throw new IllegalArgumentException("Invalid acoustic surface");
    }
  }

  public double distance() {
    return this.distance;
  }
}

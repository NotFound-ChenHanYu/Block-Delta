//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.sound;

public final class AcousticRayRequest {
  public final Object requestKey;
  public long lastRequestTick;

  public AcousticRayRequest(final Object requestKey, final long lastRequestTick) {
    this.requestKey = requestKey;
    this.lastRequestTick = lastRequestTick;
  }
}

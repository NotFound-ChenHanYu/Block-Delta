//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.RenderMesh;

public record LimbTrackPair(RenderMesh upper, RenderMesh lower) {
  public RenderMesh lower() {
    return this.lower;
  }

  public RenderMesh upper() {
    return this.upper;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

public record RevisionTimestamp(long revision, double time) {
  public double time() {
    return this.time;
  }

  public long revision() {
    return this.revision;
  }
}

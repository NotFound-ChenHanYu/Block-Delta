//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

public record ArmBindPair(InverseBoneBind right, InverseBoneBind left) {
  public InverseBoneBind left() {
    return this.left;
  }

  public InverseBoneBind right() {
    return this.right;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

public record ModelJsonKeys(
    String entity,
    String model,
    String poses,
    String bones,
    String name,
    String offset,
    String pivotX,
    String pivotY,
    String pivotZ,
    String rightHand,
    String leftHand,
    String bindRotation) {
  public String pivotY() {
    return this.pivotY;
  }

  public String bones() {
    return this.bones;
  }

  public String bindRotation() {
    return this.bindRotation;
  }

  public String model() {
    return this.model;
  }

  public String entity() {
    return this.entity;
  }

  public String offset() {
    return this.offset;
  }

  public String name() {
    return this.name;
  }

  public String rightHand() {
    return this.rightHand;
  }

  public String pivotX() {
    return this.pivotX;
  }

  public String poses() {
    return this.poses;
  }

  public String leftHand() {
    return this.leftHand;
  }

  public String pivotZ() {
    return this.pivotZ;
  }
}

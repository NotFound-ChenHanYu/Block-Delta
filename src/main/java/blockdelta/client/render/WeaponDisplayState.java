//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

public record WeaponDisplayState(String form, boolean presentation) {
  public boolean presentation() {
    return this.presentation;
  }

  public String form() {
    return this.form;
  }
}

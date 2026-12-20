//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.util.Map;

public record MaterialHistory(
    String material, String bladeMaterial, double history, Map<String, Double> starts) {
  public String bladeMaterial() {
    return this.bladeMaterial;
  }

  public Map<String, Double> starts() {
    return this.starts;
  }

  public String material() {
    return this.material;
  }

  public double history() {
    return this.history;
  }
}

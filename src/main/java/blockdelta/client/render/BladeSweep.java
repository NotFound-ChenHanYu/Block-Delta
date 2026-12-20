//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.util.Set;
import org.joml.Vector3f;

public record BladeSweep(String form, Vector3f direction, Vector3f front, Set<String> excluded) {
  public Vector3f direction() {
    return this.direction;
  }

  public Set<String> excluded() {
    return this.excluded;
  }

  public String form() {
    return this.form;
  }

  public Vector3f front() {
    return this.front;
  }
}

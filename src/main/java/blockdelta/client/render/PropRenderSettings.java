//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import java.util.List;
import java.util.Set;
import org.joml.Vector3f;

public record PropRenderSettings(
    int bone,
    Vector3f offset,
    Vector3f rotation,
    Vector3f origin,
    boolean preserveBoneScale,
    float scale,
    String storedForm,
    Set<String> storedMaterials,
    boolean mirrorWithHand,
    boolean upright,
    float groundClearance,
    String handForm,
    Set<String> handClips,
    List<Vector3f> bounds) {
  public Set<String> handClips() {
    return this.handClips;
  }

  public boolean preserveBoneScale() {
    return this.preserveBoneScale;
  }

  public String handForm() {
    return this.handForm;
  }

  public int bone() {
    return this.bone;
  }

  public boolean upright() {
    return this.upright;
  }

  public Set<String> storedMaterials() {
    return this.storedMaterials;
  }

  public float groundClearance() {
    return this.groundClearance;
  }

  public float scale() {
    return this.scale;
  }

  public List<Vector3f> bounds() {
    return this.bounds;
  }

  public String storedForm() {
    return this.storedForm;
  }

  public Vector3f offset() {
    return this.offset;
  }

  public boolean mirrorWithHand() {
    return this.mirrorWithHand;
  }

  public Vector3f origin() {
    return this.origin;
  }

  public Vector3f rotation() {
    return this.rotation;
  }
}

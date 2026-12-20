//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.FirstPersonHandPose;
import blockdelta.common.medical.MedicalItemType;
import java.util.List;

public record MedicalRenderData(
    MedicalItemType definition, FirstPersonHandPose hands, List<RenderMesh> meshes) {
  public FirstPersonHandPose hands() {
    return this.hands;
  }

  public List<RenderMesh> meshes() {
    return this.meshes;
  }

  public MedicalItemType definition() {
    return this.definition;
  }
}

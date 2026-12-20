//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

public record ModelPartSnapshot(ModelPart part, PartPose pose, boolean visible, boolean skipDraw) {
  public static ModelPartSnapshot capture(final ModelPart part) {
    return new ModelPartSnapshot(
        part,
        new PartPose(
            part.x,
            part.y,
            part.z,
            part.xRot,
            part.yRot,
            part.zRot,
            part.xScale,
            part.yScale,
            part.zScale),
        part.visible,
        part.skipDraw);
  }

  public void restore() {
    this.part.loadPose(this.pose);
    this.part.visible = this.visible;
    this.part.skipDraw = this.skipDraw;
  }
}

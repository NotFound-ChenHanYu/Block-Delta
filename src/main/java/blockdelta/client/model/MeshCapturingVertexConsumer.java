//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;

public final class MeshCapturingVertexConsumer implements VertexConsumer {
  private final List<TexturedVertex> texturedVertexs;
  private float textureU;
  private float textureV;
  private float positionY;
  public final List<MeshFace> meshFaces;
  private float positionX;
  private float positionZ;

  public VertexConsumer setUv3(final float n, final float n2) {
    return (VertexConsumer) this;
  }

  public VertexConsumer addVertex(
      final float positionX, final float positionY, final float positionZ) {
    this.positionX = positionX;
    this.positionY = positionY;
    this.positionZ = positionZ;
    return (VertexConsumer) this;
  }

  public VertexConsumer setUv1(final int n, final int n2) {
    return (VertexConsumer) this;
  }

  public VertexConsumer setColor(final int n, final int n2, final int n3, final int n4) {
    return (VertexConsumer) this;
  }

  public VertexConsumer setUv(final float textureU, final float textureV) {
    this.textureU = textureU;
    this.textureV = textureV;
    return (VertexConsumer) this;
  }

  public VertexConsumer setColor(final int n) {
    return (VertexConsumer) this;
  }

  public VertexConsumer setLineWidth(final float n) {
    return (VertexConsumer) this;
  }

  public VertexConsumer setUv2(final int n, final int n2) {
    return (VertexConsumer) this;
  }

  public VertexConsumer setNormal(final float nx, final float ny, final float nz) {
    this.texturedVertexs.add(
        new TexturedVertex(
            this.positionX, this.positionY, this.positionZ, this.textureU, this.textureV));
    if (this.texturedVertexs.size() == 4) {
      this.meshFaces.add(new MeshFace(this.texturedVertexs, nx, ny, nz));
      this.texturedVertexs.clear();
    }
    return (VertexConsumer) this;
  }

  public MeshCapturingVertexConsumer() {
    this.meshFaces = new ArrayList<MeshFace>();
    this.texturedVertexs = new ArrayList<TexturedVertex>(4);
  }
}

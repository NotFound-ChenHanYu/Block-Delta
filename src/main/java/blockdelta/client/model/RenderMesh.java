//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

public final class RenderMesh {
  private final float[] textureCoordinates;
  private final float[] normals;
  private final float[] positions;
  private final int[] triangleIndices;
  private final String material;

  public int[] indices() {
    return this.triangleIndices.clone();
  }

  private RenderMesh(
      final String material,
      final float[] positions,
      final float[] normals,
      final float[] textureCoordinates,
      final int[] triangleIndices,
      final boolean b) {
    this.material = material;
    this.positions = positions;
    this.normals = normals;
    this.textureCoordinates = textureCoordinates;
    this.triangleIndices = triangleIndices;
  }

  public float[] normals() {
    return this.normals.clone();
  }

  public static RenderMesh create(
      final String s,
      final float[] array,
      final float[] array2,
      final float[] array3,
      final int[] array4) {
    return new RenderMesh(s, array, array2, array3, array4, true);
  }

  public float[] positions() {
    return this.positions.clone();
  }

  public String material() {
    return this.material;
  }

  private void emitVertex(final int n, final MeshVertexConsumer meshVertexConsumer) {
    final int n2 = n * 3;
    final int n3 = n * 2;
    (meshVertexConsumer)
        .vertex(
            this.positions[n2],
            this.positions[n2 + 1],
            this.positions[n2 + 2],
            this.normals[n2],
            this.normals[n2 + 1],
            this.normals[n2 + 2],
            this.textureCoordinates[n3],
            this.textureCoordinates[n3 + 1]);
  }

  public float[] textureCoordinates() {
    return this.textureCoordinates.clone();
  }

  public void emitVertices(final MeshVertexConsumer meshVertexConsumer, final boolean b) {
    for (int i = 0; i < this.triangleIndices.length; i += 3) {
      this.emitVertex(this.triangleIndices[i], meshVertexConsumer);
      this.emitVertex(this.triangleIndices[i + 1], meshVertexConsumer);
      this.emitVertex(this.triangleIndices[i + 2], meshVertexConsumer);
      if (!b) {
        this.emitVertex(this.triangleIndices[i + 2], meshVertexConsumer);
      }
    }
  }

  public RenderMesh(
      final String s,
      final float[] array,
      final float[] array2,
      final float[] array3,
      final int[] array4) {
    this(s, array.clone(), array2.clone(), array3.clone(), array4.clone(), true);
  }
}

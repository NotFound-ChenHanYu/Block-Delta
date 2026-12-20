//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

public final class MeshVertexEmitter {
  private MeshVertexEmitter() {}

  public static void emitQuads(
      final RenderMesh renderMesh, final MeshVertexConsumer meshVertexConsumer) {
    emit(renderMesh, false, meshVertexConsumer);
  }

  public static void emitTriangles(
      final RenderMesh renderMesh, final MeshVertexConsumer meshVertexConsumer) {
    emit(renderMesh, true, meshVertexConsumer);
  }

  public static void emit(
      final RenderMesh renderMesh, final boolean b, final MeshVertexConsumer meshVertexConsumer) {
    renderMesh.emitVertices(meshVertexConsumer, b);
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class MeshSkinningContext {
  private final Vector3f sourceNormal;
  private final Vector3f sourcePosition;
  private final Matrix3f[] matrix3fs;
  private final Vector3f transformedVector;
  private final Matrix4f[] matrixs;

  public MeshSkinningContext(final Matrix4f[] matrixs) {
    this.sourcePosition = new Vector3f();
    this.sourceNormal = new Vector3f();
    this.transformedVector = new Vector3f();
    this.matrixs = matrixs;
    this.matrix3fs = new Matrix3f[matrixs.length];
  }

  public RenderMesh skin(final SkinnedMesh skinnedMesh) {
    final int vertexCount = skinnedMesh.vertexCount();
    final float[] array = new float[vertexCount * 3];
    final float[] array2 = new float[array.length];
    for (int i = 0; i < vertexCount; ++i) {
      final int n = i * 3;
      skinnedMesh.positionAt(i, this.sourcePosition);
      skinnedMesh.normalAt(i, this.sourceNormal);
      for (int j = 0; j < 4; ++j) {
        final int n2 = i * 4 + j;
        final float weight = skinnedMesh.weightAt(n2);
        if (weight != 0.0f) {
          final int joint = skinnedMesh.jointAt(n2);
          if (this.matrix3fs[joint] == null) {
            this.matrix3fs[joint] = this.matrixs[joint].normal(new Matrix3f());
          }
          this.matrixs[joint].transformPosition(
              (Vector3fc) this.sourcePosition, this.transformedVector);
          final float[] array3 = array;
          final int n3 = n;
          array3[n3] += this.transformedVector.x * weight;
          final float[] array4 = array;
          final int n4 = n + 1;
          array4[n4] += this.transformedVector.y * weight;
          final float[] array5 = array;
          final int n5 = n + 2;
          array5[n5] += this.transformedVector.z * weight;
          this.matrix3fs[joint].transform((Vector3fc) this.sourceNormal, this.transformedVector);
          final float[] array6 = array2;
          final int n6 = n;
          array6[n6] += this.transformedVector.x * weight;
          final float[] array7 = array2;
          final int n7 = n + 1;
          array7[n7] += this.transformedVector.y * weight;
          final float[] array8 = array2;
          final int n8 = n + 2;
          array8[n8] += this.transformedVector.z * weight;
        }
      }
      this.transformedVector.set(array2[n], array2[n + 1], array2[n + 2]).normalize();
      array2[n] = this.transformedVector.x;
      array2[n + 1] = this.transformedVector.y;
      array2[n + 2] = this.transformedVector.z;
    }
    return skinnedMesh.toRenderMesh(array, array2);
  }
}

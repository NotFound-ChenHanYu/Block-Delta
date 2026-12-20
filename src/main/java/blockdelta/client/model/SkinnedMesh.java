//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import java.util.Arrays;
import org.joml.Vector3f;

public record SkinnedMesh(
    String material,
    float[] positions,
    float[] normals,
    float[] uvs,
    int[] joints,
    float[] weights,
    int[] indices) {
  public int jointAt(final int n) {
    return this.joints[n];
  }

  public int vertexCount() {
    return this.positions.length / 3;
  }

  public SkinnedMesh withIndices(final int[] array) {
    final int[] array2 = new int[this.vertexCount()];
    Arrays.fill(array2, -1);
    int n = 0;
    for (final int n2 : array) {
      if (array2[n2] < 0) {
        array2[n2] = n++;
      }
    }
    final float[] positions = new float[n * 3];
    final float[] normals = new float[n * 3];
    final float[] uvs = new float[n * 2];
    final int[] joints = new int[n * 4];
    final float[] weights = new float[n * 4];
    for (int j = 0; j < array2.length; ++j) {
      final int n3 = array2[j];
      if (n3 >= 0) {
        System.arraycopy(this.positions, j * 3, positions, n3 * 3, 3);
        System.arraycopy(this.normals, j * 3, normals, n3 * 3, 3);
        System.arraycopy(this.uvs, j * 2, uvs, n3 * 2, 2);
        System.arraycopy(this.joints, j * 4, joints, n3 * 4, 4);
        System.arraycopy(this.weights, j * 4, weights, n3 * 4, 4);
      }
    }
    final int[] indices = new int[array.length];
    for (int k = 0; k < array.length; ++k) {
      indices[k] = array2[array[k]];
    }
    return new SkinnedMesh(this.material, positions, normals, uvs, joints, weights, indices);
  }

  public float weightAt(final int n) {
    return this.weights[n];
  }

  public float[] weights() {
    return this.weights.clone();
  }

  public float[] positions() {
    return this.positions.clone();
  }

  public float[] normals() {
    return this.normals.clone();
  }

  public String material() {
    return this.material;
  }

  public int[] indices() {
    return this.indices.clone();
  }

  public void positionAt(final int n, final Vector3f vector3f) {
    final int n2 = n * 3;
    (vector3f).set(this.positions[n2], this.positions[n2 + 1], this.positions[n2 + 2]);
  }

  public float[] uvs() {
    return this.uvs.clone();
  }

  public RenderMesh toRenderMesh(final float[] array, final float[] array2) {
    return RenderMesh.create(this.material, array, array2, this.uvs, this.indices);
  }

  public void normalAt(final int n, final Vector3f vector3f) {
    final int n2 = n * 3;
    (vector3f).set(this.normals[n2], this.normals[n2 + 1], this.normals[n2 + 2]);
  }

  public int[] joints() {
    return this.joints.clone();
  }

  public int indexCount() {
    return this.indices.length;
  }

  public SkinnedMesh {
    positions = positions.clone();
    normals = normals.clone();
    uvs = uvs.clone();
    joints = joints.clone();
    weights = weights.clone();
    indices = indices.clone();
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.common.config.RenderQuality;
import blockdelta.resources.ProtectedResources;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public final class MeshLevelOfDetail {
  private final int[][][] indicesByQualityAndMesh;
  private final List<List<SkinnedMesh>> meshesByQuality;
  private final List<SkinnedMesh> originalMeshes;

  public static MeshLevelOfDetail read(
      final String s, final byte[] input, final List<SkinnedMesh> list) throws IOException {
    final InputStream open = ProtectedResources.open((Class) MeshLevelOfDetail.class, s + ".lod");
    try {
      if (open == null) {
        final MeshLevelOfDetail meshLevelOfDetail = null;
        if (open != null) {
          open.close();
        }
        return meshLevelOfDetail;
      }
      final byte[] nBytes = open.readNBytes(33554433);
      if (nBytes.length > 33554432) {
        throw new IOException("Model LOD exceeds size limit");
      }
      try {
        final DataInputStream dataInputStream =
            new DataInputStream(new ByteArrayInputStream(nBytes));
        try {
          if (dataInputStream.readInt() != 1380076593) {
            throw new IOException("Invalid model LOD format");
          }
          if (!MessageDigest.isEqual(
              dataInputStream.readNBytes(32), MessageDigest.getInstance("SHA-256").digest(input))) {
            System.getLogger("Block Delta")
                .log(System.Logger.Level.WARNING, "Ignoring stale model LOD: " + s);
            final MeshLevelOfDetail meshLevelOfDetail2 = null;
            dataInputStream.close();
            if (open != null) {
              open.close();
            }
            return meshLevelOfDetail2;
          }
          if (dataInputStream.readInt() != 4 || dataInputStream.readInt() != list.size()) {
            throw new IOException("Invalid model LOD dimensions");
          }
          final int[][][] array = new int[4][list.size()][];
          for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < list.size(); ++j) {
              final SkinnedMesh skinnedMesh = list.get(j);
              final int int1 = dataInputStream.readInt();
              if (int1 < 3
                  || int1 % 3 != 0
                  || int1 > skinnedMesh.indexCount()
                  || int1 > dataInputStream.available() / 4) {
                throw new IOException("Invalid model LOD index count");
              }
              final int[] array2 = new int[int1];
              for (int k = 0; k < int1; ++k) {
                array2[k] = dataInputStream.readInt();
                if (array2[k] < 0 || array2[k] >= skinnedMesh.vertexCount()) {
                  throw new IOException("Invalid model LOD vertex");
                }
              }
              array[i][j] = array2;
            }
          }
          if (dataInputStream.read() != -1) {
            throw new IOException("Trailing model LOD data");
          }
          final MeshLevelOfDetail meshLevelOfDetail3 = new MeshLevelOfDetail(list, array);
          dataInputStream.close();
          if (open != null) {
            open.close();
          }
          return meshLevelOfDetail3;
        } catch (final Throwable t) {
          try {
            dataInputStream.close();
          } catch (final Throwable exception) {
            t.addSuppressed(exception);
          }
          throw t;
        }
      } catch (final NoSuchAlgorithmException cause) {
        throw new IllegalStateException(cause);
      }
    } catch (final Throwable t2) {
      if (open != null) {
        try {
          open.close();
        } catch (final Throwable exception2) {
          t2.addSuppressed(exception2);
        }
      }
      throw t2;
    }
  }

  public synchronized List<SkinnedMesh> meshesForQuality(final RenderQuality renderQuality) {
    final int ordinal = (renderQuality).ordinal();
    if (ordinal == 4) {
      return this.originalMeshes;
    }
    List<SkinnedMesh> copy = (List) this.meshesByQuality.get(ordinal);
    if (copy == null) {
      final ArrayList list = new ArrayList(this.originalMeshes.size());
      for (int i = 0; i < this.originalMeshes.size(); ++i) {
        (list)
            .add(
                (this.originalMeshes.get(i)).withIndices(this.indicesByQualityAndMesh[ordinal][i]));
      }
      copy = List.copyOf((Collection) list);
      this.meshesByQuality.set(ordinal, copy);
    }
    return copy;
  }

  private MeshLevelOfDetail(final List<SkinnedMesh> list, final int[][][] indicesByQualityAndMesh) {
    this.meshesByQuality = new ArrayList<List<SkinnedMesh>>(Arrays.asList(null, null, null, null));
    this.originalMeshes = List.copyOf(list);
    this.indicesByQualityAndMesh = indicesByQualityAndMesh;
  }
}

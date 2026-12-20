//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CameraAnimationLibrary {
  private final Map<String, CameraPoseTrack> cameraPoseTrackByName;
  private static final long BYTES_PER_CAMERA_POSE = 28L;

  public CameraAnimationLibrary(final InputStream inputStream) throws IOException {
    if (inputStream == null) {
      this.cameraPoseTrackByName = Map.of();
      return;
    }
    try {
      final byte[] nBytes = (inputStream).readNBytes(16777217);
      if (nBytes.length > 16777216) {
        throw new IOException("相机资源过大");
      }
      final DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(nBytes));
      try {
        if ((dataInputStream).readInt() != 1380074289) {
          throw new IOException("相机资源格式错误");
        }
        final int int1 = (dataInputStream).readInt();
        if (int1 < 0 || int1 > 64) {
          throw new IOException("相机动作数量越界");
        }
        final HashMap hashMap = new HashMap();
        for (int i = 0; i < int1; ++i) {
          final String utf = (dataInputStream).readUTF();
          final float float1 = (dataInputStream).readFloat();
          final int int2 = (dataInputStream).readInt();
          if (!(utf).matches("[a-z0-9_]+")
              || (!Float.isFinite(float1)
                  || float1 <= 0.0f
                  || float1 > 2000.0f
                  || int2 < 1
                  || int2 > 36000)
              || int2 * CameraAnimationLibrary.BYTES_PER_CAMERA_POSE
                  > (dataInputStream).available()) {
            throw new IOException("相机轨道无效");
          }
          final CameraPose[] poses = new CameraPose[int2];
          for (int j = 0; j < int2; ++j) {
            final Vector3f position =
                new Vector3f(
                    (dataInputStream).readFloat(),
                    (dataInputStream).readFloat(),
                    (dataInputStream).readFloat());
            final Quaternionf quaternionf =
                new Quaternionf(
                    (dataInputStream).readFloat(),
                    (dataInputStream).readFloat(),
                    (dataInputStream).readFloat(),
                    (dataInputStream).readFloat());
            if (!(position).isFinite()
                || !(quaternionf).isFinite()
                || !Float.isFinite((quaternionf).lengthSquared())
                || (quaternionf).lengthSquared() < 1.0E-6f) {
              throw new IOException("相机姿态无效");
            }
            poses[j] = new CameraPose(position, (quaternionf).normalize());
          }
          if (((Map) hashMap).put(utf, new CameraPoseTrack(float1, poses)) != null) {
            throw new IOException("相机动作名重复");
          }
        }
        if ((dataInputStream).available() != 0) {
          throw new IOException("相机资源含多余字节");
        }
        this.cameraPoseTrackByName =
            (Map<String, CameraPoseTrack>) Map.copyOf((Map<?, ?>) (Map) hashMap);
        (dataInputStream).close();
      } catch (final Throwable t) {
        try {
          (dataInputStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
      if (inputStream != null) {
        (inputStream).close();
      }
    } catch (final Throwable t3) {
      if (inputStream != null) {
        try {
          (inputStream).close();
        } catch (final Throwable t4) {
          (t3).addSuppressed(t4);
        }
      }
      throw t3;
    }
  }

  public CameraPose sample(final String s, final double d, final boolean b) {
    if (!Double.isFinite(d) || d < 0.0) {
      throw new IllegalArgumentException("相机时间无效");
    }
    final CameraPoseTrack cameraPoseTrack = (this.cameraPoseTrackByName).get(s);
    if (cameraPoseTrack == null) {
      return CameraPose.copy();
    }
    final double b2 = (double) ((cameraPoseTrack).poses().length - 1);
    final double a = d * (cameraPoseTrack).rate();
    final double a2 = (b && b2 > 0.0) ? (a % b2) : Math.min(a, b2);
    final int n = (int) Math.floor(a2);
    return ((cameraPoseTrack).poses()[n])
        .interpolate(
            (cameraPoseTrack).poses()[Math.min(n + 1, (cameraPoseTrack).poses().length - 1)],
            (float) (a2 - n));
  }
}

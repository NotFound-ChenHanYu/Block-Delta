//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class PlayerAnimationLibrary {
  private final int[] parentIndices;
  private final Map<String, Integer> boneIndices;
  private final boolean[] upperBodyMask;
  private final Map<String, ScalarSampleTrack> scalarSampleTrackByName;
  private final JsonObject json;
  private final String[] boneNames;

  private Quaternionf jointRotation(final SkeletonPoseArrays skeletonPoseArrays, final int n) {
    final Quaternionf quaternionf =
        new Quaternionf((Quaternionfc) (skeletonPoseArrays).rotations[n]);
    for (int i = this.parentIndices[n]; i >= 0; i = this.parentIndices[i]) {
      (quaternionf).premul((Quaternionfc) (skeletonPoseArrays).rotations[i]);
    }
    return (quaternionf).normalize();
  }

  public PlayerAnimationLibrary() throws IOException {
    this(
        ProtectedResources.open(
            (Class) PlayerAnimationLibrary.class, "/assets/blockdelta/player/motion.bin"),
        ProtectedResources.open(
            (Class) PlayerAnimationLibrary.class, "/assets/blockdelta/player/motion.json"));
  }

  public SkeletonPoseArrays copyBoneChannels(
      final SkeletonPoseArrays skeletonPoseArrays,
      final SkeletonPoseArrays skeletonPoseArrays2,
      final int... array) {
    final SkeletonPoseArrays skeletonPoseArrays3 = new SkeletonPoseArrays(this.boneNames.length);
    System.arraycopy(
        (skeletonPoseArrays).translations,
        0,
        (skeletonPoseArrays3).translations,
        0,
        this.boneNames.length);
    System.arraycopy(
        (skeletonPoseArrays).rotations,
        0,
        (skeletonPoseArrays3).rotations,
        0,
        this.boneNames.length);
    System.arraycopy(
        (skeletonPoseArrays).scales, 0, (skeletonPoseArrays3).scales, 0, this.boneNames.length);
    for (final int n : array) {
      (skeletonPoseArrays3).translations[n] = (skeletonPoseArrays2).translations[n];
      (skeletonPoseArrays3).rotations[n] = (skeletonPoseArrays2).rotations[n];
      (skeletonPoseArrays3).scales[n] = (skeletonPoseArrays2).scales[n];
    }
    return skeletonPoseArrays3;
  }

  public String resolveClip(final String s, final String s2, final String s3) {
    final JsonObject clipSettings =
        this.clipSettings((s != null && !(s).isEmpty()) ? s : "unarmed", s2);
    return (clipSettings != null && (clipSettings).has(s3))
        ? ((clipSettings).get(s3)).getAsString()
        : null;
  }

  public SkeletonPoseArrays composePoses(
      final SkeletonPoseArrays skeletonPoseArrays, final SkeletonPoseArrays skeletonPoseArrays2) {
    final SkeletonPoseArrays skeletonPoseArrays3 = new SkeletonPoseArrays(this.boneNames.length);
    for (int i = 0; i < this.boneNames.length; ++i) {
      final SkeletonPoseArrays skeletonPoseArrays4 =
          this.upperBodyMask[i] ? skeletonPoseArrays2 : skeletonPoseArrays;
      (skeletonPoseArrays3).translations[i] =
          new Vector3f((Vector3fc) (skeletonPoseArrays4).translations[i]);
      (skeletonPoseArrays3).rotations[i] =
          new Quaternionf((Quaternionfc) (skeletonPoseArrays4).rotations[i]);
      (skeletonPoseArrays3).scales[i] = new Vector3f((Vector3fc) (skeletonPoseArrays4).scales[i]);
    }
    return skeletonPoseArrays3;
  }

  public Matrix4f[] boneMatrices(final SkeletonPoseArrays skeletonPoseArrays) {
    final Matrix4f[] array = new Matrix4f[this.boneNames.length];
    for (int i = 0; i < this.boneNames.length; ++i) {
      final Matrix4f translationRotateScale =
          (new Matrix4f())
              .translationRotateScale(
                  (Vector3fc) (skeletonPoseArrays).translations[i],
                  (Quaternionfc) (skeletonPoseArrays).rotations[i],
                  (Vector3fc) (skeletonPoseArrays).scales[i]);
      array[i] =
          ((this.parentIndices[i] < 0)
              ? translationRotateScale
              : (new Matrix4f((Matrix4fc) array[this.parentIndices[i]]))
                  .mul((Matrix4fc) translationRotateScale));
    }
    return array;
  }

  public SkeletonPoseArrays applyShoulderOffsets(
      final SkeletonPoseArrays skeletonPoseArrays, final SkeletonPoseArrays skeletonPoseArrays2) {
    final SkeletonPoseArrays skeletonPoseArrays3 = new SkeletonPoseArrays(this.boneNames.length);
    for (int i = 0; i < this.boneNames.length; ++i) {
      int n;
      for (n = i;
          n >= 0
              && !(this.boneNames[n]).equals("RightShoulder")
              && !(this.boneNames[n]).equals("LeftShoulder");
          n = this.parentIndices[n]) {}
      final SkeletonPoseArrays skeletonPoseArrays4 =
          (n < 0) ? skeletonPoseArrays : skeletonPoseArrays2;
      (skeletonPoseArrays3).translations[i] =
          new Vector3f((Vector3fc) (skeletonPoseArrays4).translations[i]);
      (skeletonPoseArrays3).rotations[i] =
          new Quaternionf((Quaternionfc) (skeletonPoseArrays4).rotations[i]);
      (skeletonPoseArrays3).scales[i] = new Vector3f((Vector3fc) (skeletonPoseArrays4).scales[i]);
    }
    return skeletonPoseArrays3;
  }

  private static String readClipName(final DataInputStream dataInputStream) throws IOException {
    final int checkedCount = checkedCount((dataInputStream).readUnsignedShort(), 1, 256);
    final byte[] nBytes = (dataInputStream).readNBytes(checkedCount);
    if (nBytes.length != checkedCount) {
      throw new IOException("真人动作名称截断");
    }
    final String s2;
    final String s = s2 = new String(nBytes, StandardCharsets.UTF_8);
    if (!(s).matches("[A-Za-z0-9_/]+")) {
      throw new IOException("真人动作名称无效");
    }
    return s;
  }

  private static Vector3f packedVector(final float[] array, final int n) {
    return new Vector3f(array[n], array[n + 1], array[n + 2]);
  }

  public Matrix4f handMountTransform(final String s, final String s2) {
    final String resolveClip = this.resolveClip(s, s2, "idlePose");
    Matrix4f[] boneMatrices =
        this.boneMatrices(
            this.sample((resolveClip == null) ? "common/idle" : resolveClip, 0.0, false));
    final int boneIndex = this.boneIndex("RightHandMiddle1");
    final int boneIndex2 = this.boneIndex("Weapon_RightHand_Joint");
    float distanceSquared =
        ((boneMatrices[boneIndex]).getTranslation(new Vector3f()))
            .distanceSquared((Vector3fc) (boneMatrices[boneIndex2]).getTranslation(new Vector3f()));
    final String resolveClip2 = this.resolveClip(s, s2, "equip");
    if (distanceSquared > 0.0144f && resolveClip2 != null) {
      final ScalarSampleTrack scalarSampleTrack = (this.scalarSampleTrackByName).get(resolveClip2);
      for (int i = 0; i < (scalarSampleTrack).frames(); ++i) {
        final Matrix4f[] boneMatrices2 =
            this.boneMatrices(
                this.sample(resolveClip2, (double) i / (double) (scalarSampleTrack).rate(), false));
        final float distanceSquared2 =
            ((boneMatrices2[boneIndex]).getTranslation(new Vector3f()))
                .distanceSquared(
                    (Vector3fc) (boneMatrices2[boneIndex2]).getTranslation(new Vector3f()));
        if (distanceSquared2 < distanceSquared) {
          distanceSquared = distanceSquared2;
          boneMatrices = boneMatrices2;
        }
      }
    }
    final Matrix4f[] boneMatrices3 =
        this.boneMatrices(this.sample("common/body_reference", 0.0, false));
    final Vector3f translation = (boneMatrices[boneIndex]).getTranslation(new Vector3f());
    final Vector3f normalize =
        ((new Vector3f((Vector3fc) translation))
                .sub(
                    (Vector3fc)
                        (boneMatrices[this.boneIndex("RightForeArm")])
                            .getTranslation(new Vector3f())))
            .normalize();
    final Vector3f transformDirection;
    final Vector3f vector3f =
        transformDirection =
            (boneMatrices[this.boneIndex("RightHand")])
                .transformDirection(0.0f, 0.0f, 1.0f, new Vector3f());
    (vector3f)
        .sub(
            (Vector3fc)
                (new Vector3f((Vector3fc) normalize)).mul((vector3f).dot((Vector3fc) normalize)));
    if ((vector3f).lengthSquared() < 1.0E-10f) {
      ((vector3f)
              .set(
                  (Vector3fc)
                      (boneMatrices[this.boneIndex("RightHand")])
                          .transformDirection(1.0f, 0.0f, 0.0f, new Vector3f())))
          .cross((Vector3fc) normalize);
    }
    (vector3f).normalize();
    final Vector3f normalize2 =
        ((new Vector3f((Vector3fc) normalize)).cross((Vector3fc) vector3f)).normalize();
    (((vector3f).set((Vector3fc) normalize2)).cross((Vector3fc) normalize)).normalize();
    final Matrix4f setTranslation =
        ((((((((((new Matrix4f()).m00((normalize2).x)).m01((normalize2).y)).m02((normalize2).z))
                                    .m10((normalize).x))
                                .m11((normalize).y))
                            .m12((normalize).z))
                        .m20((vector3f).x))
                    .m21((vector3f).y))
                .m22((vector3f).z))
            .setTranslation((Vector3fc) translation);
    final float distance =
        ((boneMatrices3[this.boneIndex("RightForeArm")]).getTranslation(new Vector3f()))
            .distance(
                (Vector3fc)
                    (boneMatrices3[this.boneIndex("RightHandMiddle1")])
                        .getTranslation(new Vector3f()));
    final Matrix4f matrix4f = boneMatrices[boneIndex2];
    return (((new Matrix4f()).scaling(0.45000002f / Math.max(0.05f, distance)))
            .mul((Matrix4fc) (setTranslation).invert()))
        .mul(
            (Matrix4fc)
                (new Matrix4f())
                    .translationRotateScale(
                        (Vector3fc) (matrix4f).getTranslation(new Vector3f()),
                        (Quaternionfc)
                            ((matrix4f).getUnnormalizedRotation(new Quaternionf())).normalize(),
                        (Vector3fc) new Vector3f(1.0f)));
  }

  public int boneIndex(final String s) {
    return Integer.valueOf(Integer.valueOf((this.boneIndices).get((Object) s)));
  }

  public SkeletonPoseArrays composeUpperBodyPose(
      final SkeletonPoseArrays skeletonPoseArrays,
      final SkeletonPoseArrays skeletonPoseArrays2,
      final SkeletonPoseArrays skeletonPoseArrays3) {
    final SkeletonPoseArrays composePoses =
        this.composePoses(skeletonPoseArrays, skeletonPoseArrays2);
    final int boneIndex = this.boneIndex("Spine");
    (composePoses).rotations[boneIndex] =
        ((((this.jointRotation(skeletonPoseArrays3, this.boneIndex("Hips"))).invert())
                    .mul(
                        (Quaternionfc)
                            this.jointRotation(skeletonPoseArrays2, this.boneIndex("Hips"))))
                .mul((Quaternionfc) (skeletonPoseArrays2).rotations[boneIndex]))
            .normalize();
    return composePoses;
  }

  public static PlayerAnimationLibrary instance() {
    return PlayerAnimationLibraryHolder.animationLibrary;
  }

  public SkeletonPoseArrays interpolatePose(
      final SkeletonPoseArrays skeletonPoseArrays,
      final SkeletonPoseArrays skeletonPoseArrays2,
      final float n) {
    final SkeletonPoseArrays skeletonPoseArrays3 = new SkeletonPoseArrays(this.boneNames.length);
    for (int i = 0; i < this.boneNames.length; ++i) {
      (skeletonPoseArrays3).translations[i] =
          (new Vector3f((Vector3fc) (skeletonPoseArrays).translations[i]))
              .lerp((Vector3fc) (skeletonPoseArrays2).translations[i], n);
      (skeletonPoseArrays3).rotations[i] =
          ((new Quaternionf((Quaternionfc) (skeletonPoseArrays).rotations[i]))
                  .slerp((Quaternionfc) (skeletonPoseArrays2).rotations[i], n))
              .normalize();
      (skeletonPoseArrays3).scales[i] =
          (new Vector3f((Vector3fc) (skeletonPoseArrays).scales[i]))
              .lerp((Vector3fc) (skeletonPoseArrays2).scales[i], n);
    }
    return skeletonPoseArrays3;
  }

  public int boneCount() {
    return this.boneNames.length;
  }

  public JsonObject clipSettings(final String s, final String s2) {
    if (s == null || (this.json).has(s)) {
      return null;
    }
    final JsonObject asJsonObject = (this.json).getAsJsonObject(s);
    if (s2 != null && (asJsonObject).has(s2)) {
      return (asJsonObject).getAsJsonObject(s2);
    }
    return (asJsonObject).has("normal")
        ? (asJsonObject).getAsJsonObject("normal")
        : ((asJsonObject).has("sheathed") ? (asJsonObject).getAsJsonObject("sheathed") : null);
  }

  public SkeletonPoseArrays composeJointPose(
      final SkeletonPoseArrays skeletonPoseArrays,
      final SkeletonPoseArrays skeletonPoseArrays2,
      final SkeletonPoseArrays skeletonPoseArrays3,
      final int n) {
    final SkeletonPoseArrays skeletonPoseArrays4 = new SkeletonPoseArrays(this.boneNames.length);
    for (int i = 0; i < this.boneNames.length; ++i) {
      if (i == n) {
        (skeletonPoseArrays4).translations[i] =
            new Vector3f((Vector3fc) (skeletonPoseArrays2).translations[i]);
        (skeletonPoseArrays4).rotations[i] =
            new Quaternionf((Quaternionfc) (skeletonPoseArrays2).rotations[i]);
        (skeletonPoseArrays4).scales[i] = new Vector3f((Vector3fc) (skeletonPoseArrays2).scales[i]);
      } else {
        (skeletonPoseArrays4).translations[i] =
            ((new Vector3f((Vector3fc) (skeletonPoseArrays).translations[i]))
                    .add((Vector3fc) (skeletonPoseArrays2).translations[i]))
                .sub((Vector3fc) (skeletonPoseArrays3).translations[i]);
        (skeletonPoseArrays4).rotations[i] =
            (((new Quaternionf((Quaternionfc) (skeletonPoseArrays2).rotations[i]))
                        .mul(
                            (Quaternionfc)
                                (new Quaternionf((Quaternionfc) (skeletonPoseArrays3).rotations[i]))
                                    .invert()))
                    .mul((Quaternionfc) (skeletonPoseArrays).rotations[i]))
                .normalize();
        (skeletonPoseArrays4).scales[i] =
            ((new Vector3f((Vector3fc) (skeletonPoseArrays2).scales[i]))
                    .div((Vector3fc) (skeletonPoseArrays3).scales[i]))
                .mul((Vector3fc) (skeletonPoseArrays).scales[i]);
      }
    }
    return skeletonPoseArrays4;
  }

  private static int checkedCount(final int n, final int n2, final int n3) throws IOException {
    if (n >= n2 && n <= n3) {
      return n;
    }
    throw new IOException("真人动作计数越界");
  }

  public boolean hasClip(final String s, final String s2, final String s3) {
    final String resolveClip = this.resolveClip(s, s2, s3);
    return resolveClip != null && (this.scalarSampleTrackByName).containsKey(resolveClip);
  }

  public double duration(final String s) {
    final ScalarSampleTrack scalarSampleTrack = (this.scalarSampleTrackByName).get(s);
    return (scalarSampleTrack == null)
        ? 0.0
        : (((scalarSampleTrack).frames() - 1) / (double) (scalarSampleTrack).rate());
  }

  public double clipDuration(final String s, final String s2, final String s3) {
    final String resolveClip = this.resolveClip(s, s2, s3);
    return (resolveClip == null) ? 0.0 : this.duration(resolveClip);
  }

  public PlayerAnimationLibrary(final InputStream inputStream, final InputStream in)
      throws IOException {
    if (inputStream == null || in == null) {
      throw new IOException("缺少真人动作资源");
    }
    byte[] nBytes;
    try {
      nBytes = (inputStream).readNBytes(50331649);
      if (inputStream != null) {
        (inputStream).close();
      }
    } catch (final Throwable t) {
      if (inputStream != null) {
        try {
          (inputStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
      }
      throw t;
    }
    if (nBytes.length > 50331648) {
      throw new IOException("真人动作资源过大");
    }
    final HashMap<String, ScalarSampleTrack> hashMap = new HashMap<String, ScalarSampleTrack>();
    final HashMap<String, Integer> hashMap2 = new HashMap<String, Integer>();
    final DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(nBytes));
    try {
      if ((dataInputStream).readInt() != 1111773233) {
        throw new IOException("真人动作格式无效");
      }
      final int checkedCount = checkedCount((dataInputStream).readInt(), 1, 128);
      this.boneNames = new String[checkedCount];
      this.parentIndices = new int[checkedCount];
      for (int i = 0; i < checkedCount; ++i) {
        this.boneNames[i] = readClipName(dataInputStream);
        if (((Map<String, Integer>) hashMap2).put(this.boneNames[i], Integer.valueOf(i)) != null) {
          throw new IOException("真人骨骼名重复");
        }
        this.parentIndices[i] = (dataInputStream).readInt();
        if (this.parentIndices[i] < -1
            || this.parentIndices[i] >= i
            || (i > 0 && this.parentIndices[i] < 0)) {
          throw new IOException("真人骨骼层级无效");
        }
      }
      if (this.parentIndices[0] != -1 || !(this.boneNames[0]).equals("Root")) {
        throw new IOException("真人骨架根无效");
      }
      for (int checkedCount2 = checkedCount((dataInputStream).readInt(), 1, 512), j = 0;
          j < checkedCount2;
          ++j) {
        final String clipName = readClipName(dataInputStream);
        final float float1 = (dataInputStream).readFloat();
        if (!Float.isFinite(float1) || float1 < 1.0f || float1 > 240.0f) {
          throw new IOException("真人动作帧率无效");
        }
        final int checkedCount3 = checkedCount((dataInputStream).readInt(), 1, 36000);
        final long n = checkedCount3 * (long) checkedCount * 10L;
        if (n * 4L > (dataInputStream).available()) {
          throw new IOException("真人动作轨道截断");
        }
        final float[] values = new float[(int) n];
        for (int k = 0; k < values.length; ++k) {
          values[k] = (dataInputStream).readFloat();
          if (!Float.isFinite(values[k])) {
            throw new IOException("真人动作数值无效");
          }
        }
        for (int l = 0; l < values.length; l += 10) {
          final float n2 =
              values[l + 3] * values[l + 3]
                  + values[l + 4] * values[l + 4]
                  + values[l + 5] * values[l + 5]
                  + values[l + 6] * values[l + 6];
          if (n2 < 0.5f
              || n2 > 1.5f
              || Math.abs(values[l]) > 20.0f
              || Math.abs(values[l + 1]) > 20.0f
              || Math.abs(values[l + 2]) > 20.0f
              || values[l + 7] <= 0.0f
              || values[l + 8] <= 0.0f
              || values[l + 9] <= 0.0f
              || values[l + 7] > 100.0f
              || values[l + 8] > 100.0f
              || values[l + 9] > 100.0f) {
            throw new IOException("真人动作变换无效");
          }
        }
        if (((Map<String, ScalarSampleTrack>) hashMap)
                .put(clipName, new ScalarSampleTrack(float1, checkedCount3, values))
            != null) {
          throw new IOException("真人动作名重复");
        }
      }
      if ((dataInputStream).available() != 0) {
        throw new IOException("真人动作存在尾部数据");
      }
      (dataInputStream).close();
    } catch (final Throwable t3) {
      try {
        (dataInputStream).close();
      } catch (final Throwable t4) {
        (t3).addSuppressed(t4);
      }
      throw t3;
    }
    this.scalarSampleTrackByName =
        (Map<String, ScalarSampleTrack>) Map.copyOf((Map<?, ?>) (Map) hashMap);
    this.boneIndices = (Map<String, Integer>) Map.copyOf((Map<?, ?>) (Map) hashMap2);
    try {
      try {
        final InputStreamReader inputStreamReader =
            new InputStreamReader(in, StandardCharsets.UTF_8);
        try {
          final JsonObject asJsonObject;
          final JsonObject jsonObject =
              asJsonObject = (JsonParser.parseReader((Reader) inputStreamReader)).getAsJsonObject();
          if (((jsonObject).get("schemaVersion")).getAsInt() != 1) {
            throw new IOException("真人动作元数据版本无效");
          }
          this.json = (jsonObject).getAsJsonObject("weapons");
          final Iterator iterator = ((Set) (this.json).entrySet()).iterator();
          while ((iterator).hasNext()) {
            final Iterator iterator2 =
                ((Set)
                        ((((Map.Entry<String, JsonElement>) (iterator).next()).getValue())
                                .getAsJsonObject())
                            .entrySet())
                    .iterator();
            while ((iterator2).hasNext()) {
              final Iterator iterator3 =
                  ((Set)
                          ((((Map.Entry<String, JsonElement>) (iterator2).next()).getValue())
                                  .getAsJsonObject())
                              .entrySet())
                      .iterator();
              while ((iterator3).hasNext()) {
                if (!(this.scalarSampleTrackByName)
                    .containsKey(
                        (((Map.Entry<String, JsonElement>) (iterator3).next()).getValue())
                            .getAsString())) {
                  throw new IOException("真人动作绑定不存在");
                }
              }
            }
          }
          (inputStreamReader).close();
        } catch (final Throwable t5) {
          try {
            (inputStreamReader).close();
          } catch (final Throwable t6) {
            (t5).addSuppressed(t6);
          }
          throw t5;
        }
        if (in != null) {
          (in).close();
        }
      } catch (final Throwable t7) {
        if (in != null) {
          try {
            (in).close();
          } catch (final Throwable t8) {
            (t7).addSuppressed(t8);
          }
        }
        throw t7;
      }
    } catch (final RuntimeException cause) {
      throw new IOException("真人动作元数据无效", cause);
    }
    for (final String s :
        new String[] {
          "Hips",
          "Spine2",
          "Head",
          "RightArm",
          "RightForeArm",
          "RightHand",
          "RightHandMiddle1",
          "Weapon_RightHand_Joint",
          "Weapon_LeftHand_Joint",
          "LeftArm",
          "LeftForeArm",
          "LeftHand",
          "LeftHandMiddle1",
          "LeftUpLeg",
          "LeftLeg",
          "LeftFoot",
          "RightUpLeg",
          "RightLeg",
          "RightFoot"
        }) {
      if (!(this.boneIndices).containsKey(s)) {
        throw new IOException("真人动作缺少必要关节：" + s);
      }
    }
    if (!(this.boneIndices).containsKey("Spine")) {
      throw new IOException("真人动作缺少上身根关节");
    }
    this.upperBodyMask = new boolean[this.boneNames.length];
    final int intValue =
        (int) Integer.valueOf(Integer.valueOf((this.boneIndices).get((Object) "Spine")));
    for (int n4 = 0; n4 < this.boneNames.length; ++n4) {
      this.upperBodyMask[n4] =
          (n4 == intValue
              || (this.parentIndices[n4] >= 0 && this.upperBodyMask[this.parentIndices[n4]]));
    }
    for (final String s2 :
        new String[] {
          "common/idle",
          "common/reference",
          "common/body_reference",
          "common/walk_f",
          "common/run_f",
          "common/sprint_f",
          "common/jump_loop",
          "common/swim_idle"
        }) {
      if (!(this.scalarSampleTrackByName).containsKey(s2)) {
        throw new IOException("真人动作缺少必要动作：" + s2);
      }
    }
  }

  public SkeletonPoseArrays applyReferencePose(
      final SkeletonPoseArrays skeletonPoseArrays,
      final SkeletonPoseArrays skeletonPoseArrays2,
      final SkeletonPoseArrays skeletonPoseArrays3) {
    return this.composeJointPose(skeletonPoseArrays, skeletonPoseArrays2, skeletonPoseArrays3, -1);
  }

  public int clipCount() {
    return (this.scalarSampleTrackByName).size();
  }

  public boolean containsClip(final String s) {
    return (this.scalarSampleTrackByName).containsKey(s);
  }

  public SkeletonPoseArrays sample(final String s, final double b, final boolean b2) {
    if (!Double.isFinite(b)) {
      throw new IllegalArgumentException("真人动作时间无效");
    }
    final ScalarSampleTrack scalarSampleTrack = (this.scalarSampleTrackByName).get(s);
    if (scalarSampleTrack == null) {
      throw new IllegalArgumentException("真人动作不存在：" + s);
    }
    final double duration = this.duration(s);
    final double n =
        ((b2 && duration > 0.0)
                ? (Math.max(0.0, b) % duration)
                : Math.max(0.0, Math.min(duration, b)))
            * (scalarSampleTrack).rate();
    final int min = Math.min((scalarSampleTrack).frames() - 1, (int) n);
    final int min2 = Math.min((scalarSampleTrack).frames() - 1, min + 1);
    final float n2 = (float) (n - min);
    final SkeletonPoseArrays skeletonPoseArrays = new SkeletonPoseArrays(this.boneNames.length);
    for (int i = 0; i < this.boneNames.length; ++i) {
      final int n3 = (min * this.boneNames.length + i) * 10;
      final int n4 = (min2 * this.boneNames.length + i) * 10;
      (skeletonPoseArrays).translations[i] =
          (packedVector((scalarSampleTrack).values(), n3))
              .lerp((Vector3fc) packedVector((scalarSampleTrack).values(), n4), n2);
      (skeletonPoseArrays).rotations[i] =
          ((packedRotation((scalarSampleTrack).values(), n3 + 3))
                  .slerp((Quaternionfc) packedRotation((scalarSampleTrack).values(), n4 + 3), n2))
              .normalize();
      (skeletonPoseArrays).scales[i] =
          (packedVector((scalarSampleTrack).values(), n3 + 7))
              .lerp((Vector3fc) packedVector((scalarSampleTrack).values(), n4 + 7), n2);
    }
    return skeletonPoseArrays;
  }

  private static Quaternionf packedRotation(final float[] array, final int n) {
    return (new Quaternionf(array[n], array[n + 1], array[n + 2], array[n + 3])).normalize();
  }
}

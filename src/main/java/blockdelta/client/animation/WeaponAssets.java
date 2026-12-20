//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.CpuMeshSkinner;
import blockdelta.client.model.MeshLevelOfDetail;
import blockdelta.client.model.RenderMesh;
import blockdelta.client.model.SkinnedMesh;
import blockdelta.resources.ProtectedResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class WeaponAssets {
  private final SkeletonMeshData primaryMesh;
  private final SkeletonMeshData alternateMesh;
  private final Set<String> loopingClips;
  private final boolean hasAlternateMesh;
  private final SkeletonAnimationTiming skeletonAnimationTiming;
  private static final int MAX_VERTEX_VALUES = 3000000;
  private static final int MAX_MESHES = 64;
  private static final int MAX_VERTICES = 500000;
  private final Map<String, BonePoseTrack> bladeBoneTracks;
  private static final int MAX_ANIMATION_FRAMES = 36000;
  private final CameraAnimationLibrary cameraAnimationLibrary;
  private final String resourceRoot;
  private final Map<String, BonePoseTrack> handBoneTracks;
  private final Map<String, String> clipAliases;
  private static final int MAX_RESOURCE_BYTES = 33554432;
  private static final int MAX_JOINT_INFLUENCES = 64;
  private final HandCollisionTracks handCollisionTracks;
  private final Map<String, TransformSampleTrack> transformSampleTrackByName;
  private static final int MAX_BONES = 256;
  private final PalmRigSettings palmRigSettings;
  private final Map<String, String> cameraClipAliases;

  private void requireOwnedPose(final BonePose bonePose) {
    if (bonePose != null && (bonePose).assets == this) {
      return;
    }
    throw new IllegalArgumentException("骨骼姿态不属于武器资源");
  }

  private Map<String, TransformSampleTrack> loadHandTracks(final boolean b) throws IOException {
    final DataInputStream openDataStream = this.openDataStream("hands.bin");
    try {
      requireEndOfStream(openDataStream, 1380075570);
      final int checkedCount = checkedCount((openDataStream).readInt(), 1, 64, "动作数");
      final HashMap hashMap = new HashMap();
      final float[] array = new float[16];
      final float[] array2 = new float[16];
      final Matrix4f matrix4f = new Matrix4f();
      final Matrix4f matrix4f2 = new Matrix4f();
      for (int i = 0; i < checkedCount; ++i) {
        final String string = readString(openDataStream);
        final float finiteFloat = readFiniteFloat(openDataStream);
        final int checkedCount2 = checkedCount((openDataStream).readInt(), 1, 36000, "帧数");
        skipBytes(openDataStream, (long) checkedCount2 * 320L);
        final BoneTransform[] poses = new BoneTransform[checkedCount2 * 5];
        for (int j = 0; j < poses.length; ++j) {
          poses[j] =
              blendTransform(readMatrix(openDataStream, array, matrix4f), array, matrix4f2, array2);
        }
        if (((Map) hashMap).put(string, new TransformSampleTrack(finiteFloat, checkedCount2, poses))
            != null) {
          throw invalidResource("手部动作名重复");
        }
      }
      validateHeader(openDataStream);
      if (b) {
        if (!(((Map) hashMap).keySet())
            .containsAll(Set.of("idle", "equip", "attack1", "inspect"))) {
          throw invalidResource("手部动作不完整");
        }
        final HashSet<String> set = new HashSet<String>();
        for (int n = 1; ((Map) hashMap).containsKey("attack" + n); ++n) {
          ((Set<String>) set).add("attack" + n);
        }
        final Iterator iterator = (((Map) hashMap).keySet()).iterator();
        while ((iterator).hasNext()) {
          final String s2;
          final String s = s2 = (String) (iterator).next();
          if ((s).startsWith("attack") && !((Set<String>) set).contains(s)) {
            throw invalidResource("手部攻击动作必须连续编号");
          }
        }
      }
      final Map copy =
          (Map) Map.copyOf((Map<? extends String, ? extends TransformSampleTrack>) (Map) hashMap);
      if (openDataStream != null) {
        (openDataStream).close();
      }
      return (Map<String, TransformSampleTrack>) copy;
    } catch (final Throwable t) {
      if (openDataStream != null) {
        try {
          (openDataStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
      }
      throw t;
    }
  }

  public Matrix4f[] boneMatrices(final BonePose bonePose) {
    this.requireOwnedPose(bonePose);
    final Matrix4f[] array = new Matrix4f[(this.alternateMesh).bones.length];
    for (final int n : (this.alternateMesh).jointIndices) {
      final SkeletonBone skeletonBone = (this.alternateMesh).bones[n];
      final Matrix4f matrix = ((bonePose).boneCount[n]).toMatrix();
      array[n] =
          (((skeletonBone).parent() < 0)
              ? matrix
              : (new Matrix4f((Matrix4fc) array[(skeletonBone).parent()])).mul((Matrix4fc) matrix));
      requireFiniteMatrix(array[n]);
    }
    return array;
  }

  private static FrameInterpolation frameInterpolation(
      final float n, final int n2, final double n3, final boolean b) {
    if (!Double.isFinite(n3)) {
      throw new IllegalArgumentException("采样时间必须有限");
    }
    final double b2 = (n2 - 1) / (double) n;
    double max;
    if (b && b2 > 0.0) {
      max = n3 % b2;
      if (max < 0.0) {
        max += b2;
      }
    } else {
      max = Math.max(0.0, Math.min(n3, b2));
    }
    final double min = Math.min(n2 - 1, max * (double) n);
    final int from = (int) Math.floor(min);
    return new FrameInterpolation(from, Math.min(from + 1, n2 - 1), (float) (min - from));
  }

  public BonePose sampleHandBones(final String s, final double d, final boolean b) {
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("无效第三人称动作时间");
    }
    BonePoseTrack bonePoseTrack = (this.handBoneTracks).get(this.resolveClip(s));
    final String s2 = (this.clipAliases).get(s);
    if (bonePoseTrack == null && s2 != null) {
      bonePoseTrack = (this.handBoneTracks).get(s2);
    }
    if (bonePoseTrack == null) {
      bonePoseTrack = (this.handBoneTracks).get(this.resolveBoneFallback("idle"));
    }
    if (bonePoseTrack != null) {
      return this.samplePoseTrack(bonePoseTrack, d, b, s);
    }
    final BoneTransform[] array = new BoneTransform[(this.primaryMesh).bones.length];
    for (int i = 0; i < array.length; ++i) {
      array[i] = ((this.primaryMesh).bones[i]).bind();
    }
    this.validateTransforms(array, s, d);
    return new BonePose(this, array);
  }

  public PalmRigSettings palmRigSettings() {
    return this.palmRigSettings;
  }

  private TransformSampleTrack handTrack(final String s) {
    final TransformSampleTrack transformSampleTrack =
        (this.transformSampleTrackByName).get(this.resolveBoneFallback(s));
    if (transformSampleTrack == null) {
      throw new IllegalArgumentException("未知手部动作：" + s);
    }
    return transformSampleTrack;
  }

  public static WeaponAssets load(final String s) throws IOException {
    return new WeaponAssets(s, true);
  }

  private static BoneTransform blendTransform(
      final Matrix4f matrix4f, final float[] array, final Matrix4f matrix4f2, final float[] array2)
      throws IOException {
    final Vector3f translation = (matrix4f).getTranslation(new Vector3f());
    final Vector3f scale = (matrix4f).getScale(new Vector3f());
    if (Math.min((scale).x, Math.min((scale).y, (scale).z)) < 1.0E-7f) {
      throw invalidResource("手部矩阵不可分解");
    }
    if ((matrix4f).determinant3x3() < 0.0f) {
      (scale).x = -(scale).x;
    }
    final Quaternionf normalize =
        ((((matrix4f2).set((Matrix4fc) matrix4f))
                    .scale(1.0f / (scale).x, 1.0f / (scale).y, 1.0f / (scale).z))
                .getNormalizedRotation(new Quaternionf()))
            .normalize();
    ((matrix4f2)
            .translationRotateScale(
                (Vector3fc) translation, (Quaternionfc) normalize, (Vector3fc) scale))
        .get(array2);
    for (int i = 0; i < array.length; ++i) {
      if (!Float.isFinite(array2[i])
          || Math.abs(array[i] - array2[i]) > 0.001f * Math.max(1.0f, Math.abs(array[i]))) {
        throw invalidResource("手部矩阵包含剪切或无效旋转");
      }
    }
    return new BoneTransform(translation, normalize, scale);
  }

  public BonePose bindPose() {
    final BoneTransform[] array = new BoneTransform[(this.primaryMesh).bones.length];
    for (int i = 0; i < array.length; ++i) {
      array[i] = ((this.primaryMesh).bones[i]).bind();
    }
    return new BonePose(this, array);
  }

  private static BoneTransform readTransform(final DataInputStream dataInputStream)
      throws IOException {
    final Vector3f position =
        new Vector3f(
            readFloat(dataInputStream), readFloat(dataInputStream), readFloat(dataInputStream));
    final Quaternionf rotation =
        new Quaternionf(
            readFloat(dataInputStream),
            readFloat(dataInputStream),
            readFloat(dataInputStream),
            readFloat(dataInputStream));
    if ((rotation).x * (rotation).x
            + (rotation).y * (rotation).y
            + (rotation).z * (rotation).z
            + (rotation).w * (rotation).w
        < 1.0E-12f) {
      throw invalidResource("旋转四元数长度为零");
    }
    (rotation).normalize();
    return new BoneTransform(
        position,
        rotation,
        new Vector3f(
            readFloat(dataInputStream), readFloat(dataInputStream), readFloat(dataInputStream)));
  }

  private SkeletonMeshData loadMesh(final String s) throws IOException {
    return readSkeletonMesh(this.resourceRoot, s, true);
  }

  private static SkeletonMeshData readSkeletonMesh(final String s, final String s2, final boolean b)
      throws IOException {
    final byte[] requiredResource = readRequiredResource(s, s2, true);
    try {
      final DataInputStream dataInputStream =
          new DataInputStream(new ByteArrayInputStream(requiredResource));
      try {
        requireEndOfStream(dataInputStream, 1380076849);
        final int checkedCount = checkedCount((dataInputStream).readInt(), 1, 256, "骨骼数");
        final SkeletonBone[] array = new SkeletonBone[checkedCount];
        final HashSet set = new HashSet();
        final float[] array2 = new float[16];
        for (int i = 0; i < checkedCount; ++i) {
          final String string = readString(dataInputStream);
          if (!((Set) set).add(string)) {
            throw invalidResource(("骨骼名重复：" + string));
          }
          final int int1 = (dataInputStream).readInt();
          if (int1 < -1 || int1 >= checkedCount || int1 == i) {
            throw invalidResource("无效骨骼父索引");
          }
          final BoneTransform transform = readTransform(dataInputStream);
          final Matrix4f matrix = readMatrix(dataInputStream, array2, new Matrix4f());
          if (Math.abs((matrix).determinant3x3()) < 1.0E-12f) {
            throw invalidResource("逆绑定矩阵不可逆");
          }
          array[i] = new SkeletonBone(string, int1, transform, matrix);
        }
        final int[] skeletonParentIndices = skeletonParentIndices(array);
        final int checkedCount2 = checkedCount((dataInputStream).readInt(), 1, 64, "材质组数");
        final ArrayList list = new ArrayList<SkinnedMesh>(checkedCount2);
        final Vector3f vector3f = new Vector3f(Float.POSITIVE_INFINITY);
        final Vector3f vector3f2 = new Vector3f(Float.NEGATIVE_INFINITY);
        final Vector3f vector3f3 = new Vector3f();
        for (int j = 0; j < checkedCount2; ++j) {
          final String string2;
          final String material = string2 = readString(dataInputStream);
          if (!(material).matches("[a-z0-9_]+")) {
            throw invalidResource(("无效材质标识：" + material));
          }
          final int checkedCount3 = checkedCount((dataInputStream).readInt(), 1, 500000, "顶点数");
          final int checkedCount4 = checkedCount((dataInputStream).readInt(), 3, 3000000, "索引数");
          if (checkedCount4 % 3 != 0) {
            throw invalidResource("索引数不是三角形倍数");
          }
          skipBytes(dataInputStream, checkedCount3 * 56L + checkedCount4 * 4L);
          final float[] positions = new float[checkedCount3 * 3];
          final float[] normals = new float[checkedCount3 * 3];
          final float[] uvs = new float[checkedCount3 * 2];
          final int[] joints = new int[checkedCount3 * 4];
          final float[] weights = new float[checkedCount3 * 4];
          for (int k = 0; k < checkedCount3; ++k) {
            final int n = k * 3;
            for (int l = 0; l < 3; ++l) {
              positions[n + l] = readFloat(dataInputStream);
            }
            (vector3f3).set(positions[n], positions[n + 1], positions[n + 2]);
            (vector3f).min((Vector3fc) vector3f3);
            (vector3f2).max((Vector3fc) vector3f3);
            for (int n2 = 0; n2 < 3; ++n2) {
              normals[n + n2] = readFloat(dataInputStream);
            }
            (vector3f3).set(normals[n], normals[n + 1], normals[n + 2]);
            if ((vector3f3).lengthSquared() < 1.0E-12f) {
              throw invalidResource("法线长度为零");
            }
            (vector3f3).normalize();
            normals[n] = (vector3f3).x;
            normals[n + 1] = (vector3f3).y;
            normals[n + 2] = (vector3f3).z;
            uvs[k * 2] = readFloat(dataInputStream);
            uvs[k * 2 + 1] = readFloat(dataInputStream);
            final int n3 = k * 4;
            for (int n4 = 0; n4 < 4; ++n4) {
              final int unsignedShort = (dataInputStream).readUnsignedShort();
              if (unsignedShort >= checkedCount) {
                throw invalidResource("蒙皮骨索引越界");
              }
              joints[n3 + n4] = unsignedShort;
            }
            float n5 = 0.0f;
            for (int n6 = 0; n6 < 4; ++n6) {
              final float float1 = readFloat(dataInputStream);
              if (float1 < 0.0f || float1 > 1.0001f) {
                throw invalidResource("蒙皮权重越界");
              }
              weights[n3 + n6] = float1;
              n5 += float1;
            }
            if (Math.abs(n5 - 1.0f) > 0.01f) {
              throw invalidResource("蒙皮权重未归一化");
            }
            for (int n7 = 0; n7 < 4; ++n7) {
              final float[] array3 = weights;
              final int n8 = n3 + n7;
              array3[n8] /= n5;
            }
          }
          final int[] indices = new int[checkedCount4];
          for (int n9 = 0; n9 < checkedCount4; ++n9) {
            indices[n9] = (dataInputStream).readInt();
            if (indices[n9] < 0 || indices[n9] >= checkedCount3) {
              throw invalidResource("三角形顶点索引越界");
            }
          }
          ((List<SkinnedMesh>) list)
              .add(new SkinnedMesh(material, positions, normals, uvs, joints, weights, indices));
        }
        validateHeader(dataInputStream);
        final SkeletonMeshData skeletonMeshData =
            new SkeletonMeshData(
                (List<SkinnedMesh>) list,
                vector3f,
                vector3f2,
                array,
                skeletonParentIndices,
                b
                    ? MeshLevelOfDetail.read((s + s2), requiredResource, (List<SkinnedMesh>) list)
                    : null);
        (dataInputStream).close();
        return skeletonMeshData;
      } catch (final Throwable t) {
        try {
          (dataInputStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
        throw t;
      }
    } catch (final IOException cause) {
      throw new IOException("无效武器模型：" + s2, (Throwable) cause);
    }
  }

  public WeaponAssets(
      final String s,
      final String s2,
      final Map<String, String> map,
      final Map<String, String> map2)
      throws IOException {
    this(s, s2, map, map2, true);
  }

  public Matrix4f[] meshBoneMatrices(
      final SkeletonMeshData skeletonMeshData, final BonePose bonePose) {
    if (skeletonMeshData != this.alternateMesh && skeletonMeshData != this.primaryMesh) {
      throw new IllegalArgumentException("模型不属于武器资源");
    }
    this.requireOwnedPose(bonePose);
    return matricesFromTransforms(skeletonMeshData, (bonePose).boneCount);
  }

  public boolean hasHandClip(final String s) {
    return (this.transformSampleTrackByName).containsKey(this.resolveBoneFallback(s));
  }

  private static int checkedCount(final int n, final int n2, final int n3, final String s)
      throws IOException {
    if (n >= n2 && n <= n3) {
      return n;
    }
    throw invalidResource((s + "越界：" + n));
  }

  private String resolveBoneFallback(final String s) {
    if (((s).startsWith("prone_") || (s).startsWith("swim_"))
        && ("sheathed_idle".equals((this.cameraClipAliases).get("idle"))
            && this.transformSampleTrackByName != null
            && (this.transformSampleTrackByName).containsKey("sheathed_" + s))) {
      return "sheathed_" + s;
    }
    return this.cameraClipAliases.getOrDefault(s, s);
  }

  public SkeletonMeshData primaryMesh() {
    return this.primaryMesh;
  }

  private Map<String, BonePoseTrack> loadBoneTracks(final String s, final int n, final boolean b)
      throws IOException {
    final DataInputStream openDataStream = this.openDataStream(s);
    try {
      requireEndOfStream(openDataStream, 1380073777);
      if ((openDataStream).readInt() != n) {
        throw invalidResource("动作骨骼数与模型不同");
      }
      final int checkedCount = checkedCount((openDataStream).readInt(), 1, 64, "动作数");
      final HashMap hashMap = new HashMap();
      for (int i = 0; i < checkedCount; ++i) {
        final String string = readString(openDataStream);
        final float finiteFloat = readFiniteFloat(openDataStream);
        final int checkedCount2 = checkedCount((openDataStream).readInt(), 1, 36000, "帧数");
        skipBytes(openDataStream, checkedCount2 * (long) n * 40L);
        final BoneTransform[] poses = new BoneTransform[checkedCount2 * n];
        for (int j = 0; j < poses.length; ++j) {
          poses[j] = readTransform(openDataStream);
        }
        if (((Map) hashMap).put(string, new BonePoseTrack(finiteFloat, checkedCount2, poses))
            != null) {
          throw invalidResource("刀身动作名重复");
        }
      }
      validateHeader(openDataStream);
      if (b && !(((Map) hashMap).keySet()).containsAll(Set.of("idle", "equip", "inspect"))) {
        throw invalidResource("刀身动作不完整");
      }
      final Map copy = Map.copyOf((Map<?, ?>) (Map) hashMap);
      if (openDataStream != null) {
        (openDataStream).close();
      }
      return (Map<String, BonePoseTrack>) copy;
    } catch (final Throwable t) {
      if (openDataStream != null) {
        try {
          (openDataStream).close();
        } catch (final Throwable t2) {
          (t).addSuppressed(t2);
        }
      }
      throw t;
    }
  }

  public FirstPersonHandPose sampleHands(final String s, final double n, final boolean b) {
    final TransformSampleTrack handTrack = this.handTrack(s);
    final FrameInterpolation frameInterpolation =
        frameInterpolation((handTrack).rate(), (handTrack).frames(), n, b);
    final int n2 = (frameInterpolation).from() * 5;
    final int n3 = (frameInterpolation).to() * 5;
    final FirstPersonHandPose firstPersonHandPose =
        new FirstPersonHandPose(
            ((handTrack).poses()[n2]).toMatrix(),
            ((handTrack).poses()[n2 + 1]).toMatrix(),
            ((handTrack).poses()[n2 + 2]).toMatrix(),
            ((handTrack).poses()[n2 + 3]).toMatrix(),
            ((handTrack).poses()[n2 + 4]).toMatrix());
    if ((frameInterpolation).alpha() == 0.0f) {
      return firstPersonHandPose;
    }
    return FirstPersonPoseSampler.blendHandPoses(
        firstPersonHandPose,
        new FirstPersonHandPose(
            ((handTrack).poses()[n3]).toMatrix(),
            ((handTrack).poses()[n3 + 1]).toMatrix(),
            ((handTrack).poses()[n3 + 2]).toMatrix(),
            ((handTrack).poses()[n3 + 3]).toMatrix(),
            ((handTrack).poses()[n3 + 4]).toMatrix()),
        (frameInterpolation).alpha());
  }

  public WeaponAssets(final String s) throws IOException {
    this(s, "");
  }

  private void validateBoneFallbacks() throws IOException {
    final Iterator<Map.Entry<String, String>> iterator = ((this.clipAliases).entrySet()).iterator();
    while ((iterator).hasNext()) {
      final Map.Entry entry = (Map.Entry) ((Iterator) iterator).next();
      if (!((String) (entry).getKey()).matches("[a-z0-9_]+")
          || !((String) (entry).getValue()).matches("[a-z0-9_]+")
          || !(this.transformSampleTrackByName)
              .containsKey(this.resolveBoneFallback((String) (entry).getKey()))) {
        throw new IOException("无效第三人称骨回退动作：" + (String) (entry).getKey());
      }
      if (!(this.handBoneTracks).containsKey((entry).getValue())) {
        throw new IOException("缺少真实第三人称骨回退目标：" + (String) (entry).getValue());
      }
    }
  }

  public SkeletonMeshData alternateMesh() {
    return this.alternateMesh;
  }

  public WeaponAssets withAliases(final Map<String, String> map, final Map<String, String> map2)
      throws IOException {
    return new WeaponAssets(this, map, map2);
  }

  private static float readFiniteFloat(final DataInputStream dataInputStream) throws IOException {
    final float float1 = readFloat(dataInputStream);
    if (float1 > 0.0f && float1 <= 2000.0f) {
      return float1;
    }
    throw invalidResource("帧率越界");
  }

  public Matrix4f[] sampleMeshMatrices(
      final SkeletonMeshData skeletonMeshData, final String s, final double n, final boolean b) {
    return this.meshBoneMatrices(skeletonMeshData, this.sampleBladeBones(s, n, b));
  }

  private byte[] readResource(final String s) throws IOException {
    return readRequiredResource(this.resourceRoot, s, true);
  }

  public boolean hasBoneClip(final String s) {
    return (this.loopingClips).contains(s);
  }

  private static byte[] readRequiredResource(final String s, final String s2, final boolean b)
      throws IOException {
    final InputStream open = ProtectedResources.open((Class) WeaponAssets.class, s + s2);
    try {
      if (open == null) {
        if (b) {
          throw new IOException("缺少武器资源：" + s2);
        }
        final byte[] array = null;
        if (open != null) {
          open.close();
        }
        return array;
      } else {
        final byte[] nBytes = open.readNBytes(33554433);
        if (nBytes.length > 33554432) {
          throw invalidResource("资源超过大小上限");
        }
        final byte[] array2 = nBytes;
        if (open != null) {
          open.close();
        }
        return array2;
      }
    } catch (final Throwable t) {
      if (open != null) {
        try {
          open.close();
        } catch (final Throwable exception) {
          t.addSuppressed(exception);
        }
      }
      throw t;
    }
  }

  public BonePose sampleBladeBones(final String s, final double n, final boolean b) {
    BonePoseTrack bonePoseTrack = (this.bladeBoneTracks).get(this.resolveBoneFallback(s));
    if (bonePoseTrack == null && (Set.of("attack1", "attack2", "attack3")).contains(s)) {
      bonePoseTrack = (this.bladeBoneTracks).get(this.resolveBoneFallback("idle"));
    }
    if (bonePoseTrack == null) {
      throw new IllegalArgumentException("未知刀身动作：" + s);
    }
    return this.samplePoseTrack(bonePoseTrack, n, b, s);
  }

  private String resolveClip(final String s) {
    final String resolveBoneFallback = this.resolveBoneFallback(s);
    return ((s).equals("equip")
            && (resolveBoneFallback).equals("equip_special")
            && !(this.handBoneTracks).containsKey(resolveBoneFallback)
            && (this.handBoneTracks).containsKey(s))
        ? s
        : resolveBoneFallback;
  }

  private static void requireEndOfStream(final DataInputStream dataInputStream, final int n)
      throws IOException {
    if ((dataInputStream).readInt() != n) {
      throw invalidResource("资源格式标识错误");
    }
  }

  public boolean hasCameraClip(final String s) {
    return (this.bladeBoneTracks).containsKey(this.resolveBoneFallback(s));
  }

  private void validateTransforms(final BoneTransform[] array, final String s, final double n) {
    if (this.skeletonAnimationTiming == null) {
      return;
    }
    final BonePoseTrack bonePoseTrack =
        (this.bladeBoneTracks).get((this.skeletonAnimationTiming).resourcePath);
    final double a =
        (this.skeletonAnimationTiming).duration(this.resolveBoneFallback(s), n)
            * (bonePoseTrack).rate()
            % (bonePoseTrack).frames();
    final int n2 = (int) Math.floor(a);
    final int n3 = (n2 + 1) % (bonePoseTrack).frames();
    final float n4 = (float) (a - n2);
    for (final int n5 : (this.skeletonAnimationTiming).parentIndices) {
      array[n5] =
          ((bonePoseTrack).poses()[n2 * array.length + n5])
              .interpolate((bonePoseTrack).poses()[n3 * array.length + n5], n4);
    }
  }

  private DataInputStream openDataStream(final String s) throws IOException {
    return new DataInputStream(new ByteArrayInputStream(this.readResource(s)));
  }

  private static Matrix4f[] matricesFromTransforms(
      final SkeletonMeshData skeletonMeshData, final BoneTransform[] array) {
    final Matrix4f[] array2 = new Matrix4f[(skeletonMeshData).bones.length];
    final Matrix4f[] array3 = new Matrix4f[(skeletonMeshData).bones.length];
    for (final int n : (skeletonMeshData).jointIndices) {
      final SkeletonBone skeletonBone = (skeletonMeshData).bones[n];
      final Matrix4f matrix = (array[n]).toMatrix();
      array2[n] =
          (((skeletonBone).parent() < 0)
              ? matrix
              : (new Matrix4f((Matrix4fc) array2[(skeletonBone).parent()]))
                  .mul((Matrix4fc) matrix));
      array3[n] =
          (new Matrix4f((Matrix4fc) array2[n])).mul((Matrix4fc) (skeletonBone).inverseBind());
      requireFiniteMatrix(array3[n]);
    }
    return array3;
  }

  private static float readFloat(final DataInputStream dataInputStream) throws IOException {
    final float float1 = (dataInputStream).readFloat();
    if (!Float.isFinite(float1) || Math.abs(float1) > 1000000.0f) {
      throw invalidResource("非有限或过大数值");
    }
    return float1;
  }

  public BonePose withBoneRotations(final BonePose bonePose, final Quaternionf[] array) {
    this.requireOwnedPose(bonePose);
    if (array != null && array.length == (bonePose).boneCount.length) {
      final BoneTransform[] array2 = new BoneTransform[(bonePose).boneCount.length];
      for (int i = 0; i < array2.length; ++i) {
        final Quaternionf quaternionf = array[i];
        if (quaternionf == null
            || !Float.isFinite((quaternionf).x)
            || !Float.isFinite((quaternionf).y)
            || !Float.isFinite((quaternionf).z)
            || !Float.isFinite((quaternionf).w)
            || (quaternionf).lengthSquared() < 1.0E-12f) {
          throw new IllegalArgumentException("无效道具旋转");
        }
        if (((this.alternateMesh).bones[i]).parent() < 0
            && (quaternionf).x * (quaternionf).x
                    + (quaternionf).y * (quaternionf).y
                    + (quaternionf).z * (quaternionf).z
                > 1.0E-12f) {
          throw new IllegalArgumentException("不能改变道具Root旋转");
        }
        final BoneTransform boneTransform = (bonePose).boneCount[i];
        array2[i] =
            new BoneTransform(
                new Vector3f((Vector3fc) (boneTransform).position()),
                ((new Quaternionf((Quaternionfc) (boneTransform).rotation()))
                        .mul((Quaternionfc) quaternionf))
                    .normalize(),
                new Vector3f((Vector3fc) (boneTransform).scale()));
      }
      return new BonePose(this, array2);
    }
    throw new IllegalArgumentException("道具旋转数量不匹配");
  }

  public WeaponAssets(final String s, final String s2, final Map<String, String> map)
      throws IOException {
    this(s, s2, map, Map.of());
  }

  private static void validateHeader(final DataInputStream dataInputStream) throws IOException {
    if ((dataInputStream).available() != 0) {
      throw invalidResource("资源尾部存在未声明数据");
    }
  }

  public BonePose interpolatePose(
      final BonePose bonePose, final BonePose bonePose2, final float f) {
    this.requireOwnedPose(bonePose);
    this.requireOwnedPose(bonePose2);
    if (Float.isFinite(f) && f >= 0.0f && f <= 1.0f) {
      final BoneTransform[] array = new BoneTransform[(bonePose).boneCount.length];
      for (int i = 0; i < array.length; ++i) {
        array[i] = ((bonePose).boneCount[i]).interpolate((bonePose2).boneCount[i], f);
      }
      return new BonePose(this, array);
    }
    throw new IllegalArgumentException("骨骼混合权重越界");
  }

  public static WeaponAssets loadDefault(final String s) throws IOException {
    return new WeaponAssets(s, "", Map.of(), Map.of(), false);
  }

  private WeaponAssets(
      final String resourceRoot,
      final String s,
      final Map<String, String> map,
      final Map<String, String> map2,
      final boolean b)
      throws IOException {
    if (s == null || !s.matches("(_[a-z0-9_]+)?")) {
      throw new IllegalArgumentException("无效模型形态后缀");
    }
    if (resourceRoot == null
        || !resourceRoot.startsWith("/assets/")
        || !resourceRoot.endsWith("/")
        || resourceRoot.contains("..")) {
      throw new IllegalArgumentException("无效武器资源路径");
    }
    this.resourceRoot = resourceRoot;
    this.cameraClipAliases = Map.copyOf((Map<? extends String, ? extends String>) map);
    this.clipAliases = Map.copyOf((Map<? extends String, ? extends String>) map2);
    this.alternateMesh = this.loadMesh("first_person" + s + ".bin");
    this.primaryMesh = this.loadMesh("world" + s + ".bin");
    validateCompatibleSkeletons(this.alternateMesh, this.primaryMesh);
    this.bladeBoneTracks =
        this.loadBoneTracks("animations.bin", this.alternateMesh.bones.length, b);
    try (final InputStream open =
        ProtectedResources.open(
            (Class) WeaponAssets.class, resourceRoot + "third_person_animations.bin")) {
      this.handBoneTracks =
          ((open == null)
              ? Map.of()
              : this.loadBoneTracks(
                  "third_person_animations.bin", this.primaryMesh.bones.length, false));
    }
    this.transformSampleTrackByName = this.loadHandTracks(b);
    this.skeletonAnimationTiming =
        SkeletonAnimationTiming.read(
            ProtectedResources.open((Class) WeaponAssets.class, resourceRoot + "mechanism.json"),
            this.alternateMesh);
    if (this.skeletonAnimationTiming != null
        && !this.bladeBoneTracks.containsKey(this.skeletonAnimationTiming.resourcePath)) {
      throw new IOException("Missing mechanical loop");
    }
    this.validateBoneFallbacks();
    this.cameraAnimationLibrary =
        new CameraAnimationLibrary(
            ProtectedResources.open((Class) WeaponAssets.class, resourceRoot + "camera.bin"));
    this.palmRigSettings =
        PalmRigSettings.read(
            ProtectedResources.open((Class) WeaponAssets.class, resourceRoot + "grip.json"));
    try (final InputStream open2 =
        ProtectedResources.open(
            (Class) WeaponAssets.class, resourceRoot + "first_person_grip.json")) {
      if (open2 == null) {
        this.handCollisionTracks = HandCollisionTracks.handCollisionTracks;
      } else {
        final HashMap hashMap = new HashMap();
        this.transformSampleTrackByName.forEach((s2, transformSampleTrack) ->
            hashMap.put(
                s2,
                Double.valueOf(
                    (double) ((transformSampleTrack).frames() - 1)
                        / (double) (transformSampleTrack).rate())));
        this.handCollisionTracks =
            HandCollisionTracks.read(open2, hashMap).withAliases(this.cameraClipAliases);
      }
    }
    try (final InputStream open3 =
        ProtectedResources.open((Class) WeaponAssets.class, resourceRoot + "locomotion.json")) {
      if (open3 == null) {
        this.hasAlternateMesh = false;
        this.loopingClips = Set.of();
      } else {
        final JsonObject asJsonObject =
            JsonParser.parseReader((Reader) new InputStreamReader(open3, StandardCharsets.UTF_8))
                .getAsJsonObject();
        this.hasAlternateMesh =
            (asJsonObject.has("idleBreathing") && asJsonObject.get("idleBreathing").getAsBoolean());
        if (asJsonObject.has("retargetTracks")) {
          final HashSet coll = new HashSet();
          final Iterator iterator = asJsonObject.getAsJsonArray("retargetTracks").iterator();
          while (iterator.hasNext()) {
            final String asString = ((JsonElement) iterator.next()).getAsString();
            if (!asString.matches("[a-z0-9_]+")
                || !this.transformSampleTrackByName.containsKey(asString)) {
              throw new IOException("无效移动重定向动作：" + asString);
            }
            coll.add(asString);
          }
          if (!coll.isEmpty()
              && !this.transformSampleTrackByName.containsKey("movement_reference")) {
            throw new IOException("移动重定向动作缺少参考姿态");
          }
          this.loopingClips = (Set<String>) Set.copyOf((Collection<?>) coll);
        } else {
          this.loopingClips = Set.of();
        }
      }
    }
  }

  private static void validateCompatibleSkeletons(
      final SkeletonMeshData skeletonMeshData, final SkeletonMeshData skeletonMeshData2)
      throws IOException {
    if ((skeletonMeshData).bones.length != (skeletonMeshData2).bones.length) {
      throw invalidResource("两个模型骨骼数不同");
    }
    for (int i = 0; i < (skeletonMeshData).bones.length; ++i) {
      final SkeletonBone skeletonBone = (skeletonMeshData).bones[i];
      final SkeletonBone skeletonBone2 = (skeletonMeshData2).bones[i];
      if (!((skeletonBone).name()).equals((skeletonBone2).name())
          || (skeletonBone).parent() != (skeletonBone2).parent()) {
        throw invalidResource("两个模型骨序不同");
      }
    }
  }

  private WeaponAssets(
      final WeaponAssets weaponAssets,
      final Map<String, String> map,
      final Map<String, String> map2)
      throws IOException {
    this.resourceRoot = (weaponAssets).resourceRoot;
    this.alternateMesh = (weaponAssets).alternateMesh;
    this.primaryMesh = (weaponAssets).primaryMesh;
    this.bladeBoneTracks = (weaponAssets).bladeBoneTracks;
    this.handBoneTracks = (weaponAssets).handBoneTracks;
    this.transformSampleTrackByName = (weaponAssets).transformSampleTrackByName;
    this.cameraAnimationLibrary = (weaponAssets).cameraAnimationLibrary;
    this.palmRigSettings = (weaponAssets).palmRigSettings;
    this.handCollisionTracks = ((weaponAssets).handCollisionTracks).withAliases(map);
    this.hasAlternateMesh = (weaponAssets).hasAlternateMesh;
    this.loopingClips = (weaponAssets).loopingClips;
    this.cameraClipAliases = Map.copyOf((Map<? extends String, ? extends String>) (Map) map);
    this.clipAliases = Map.copyOf((Map<? extends String, ? extends String>) (Map) map2);
    this.skeletonAnimationTiming = (weaponAssets).skeletonAnimationTiming;
    this.validateBoneFallbacks();
  }

  private static void requireFiniteMatrix(final Matrix4f matrix4f) {
    final float[] value = (matrix4f).get(new float[16]);
    for (int length = value.length, i = 0; i < length; ++i) {
      if (!Float.isFinite(value[i])) {
        throw new IllegalStateException("刀身蒙皮矩阵溢出");
      }
    }
  }

  public boolean hasAlternateMesh() {
    return this.hasAlternateMesh;
  }

  public HandCollisionTracks handCollisionTracks() {
    return this.handCollisionTracks;
  }

  private static void skipBytes(final DataInputStream dataInputStream, final long n)
      throws IOException {
    if (n >= 0L && n <= (dataInputStream).available()) {
      return;
    }
    throw new EOFException("资源数据长度不足");
  }

  public WeaponAssets(final String s, final String s2) throws IOException {
    this(s, s2, Map.of());
  }

  public BonePose sampleClipIntoPose(final BonePose bonePose, final String s, final double d) {
    this.requireOwnedPose(bonePose);
    if (!Double.isFinite(d)) {
      throw new IllegalArgumentException("Invalid mechanical animation time");
    }
    if (this.skeletonAnimationTiming == null) {
      return bonePose;
    }
    final BoneTransform[] array = (bonePose).boneCount.clone();
    this.validateTransforms(array, s, d);
    return new BonePose(this, array);
  }

  private WeaponAssets(final String resourceRoot, final boolean b) throws IOException {
    if (resourceRoot == null
        || !(resourceRoot).startsWith("/assets/")
        || !(resourceRoot).endsWith("/")
        || (resourceRoot).contains("..")) {
      throw new IllegalArgumentException("无效模型资源路径");
    }
    this.resourceRoot = resourceRoot;
    this.cameraClipAliases = Map.of();
    this.clipAliases = Map.of();
    this.alternateMesh = this.loadMesh("model.bin");
    this.primaryMesh = this.alternateMesh;
    this.bladeBoneTracks =
        this.loadBoneTracks("animations.bin", (this.alternateMesh).bones.length, false);
    this.handBoneTracks = Map.of();
    this.transformSampleTrackByName = Map.of();
    this.cameraAnimationLibrary = new CameraAnimationLibrary(null);
    this.palmRigSettings = PalmRigSettings.read(null);
    this.handCollisionTracks = HandCollisionTracks.handCollisionTracks;
    this.hasAlternateMesh = false;
    this.loopingClips = Set.of();
    this.skeletonAnimationTiming = null;
  }

  public double clipDuration(final String s) {
    final TransformSampleTrack handTrack = this.handTrack(s);
    return ((handTrack).frames() - 1) / (double) (handTrack).rate();
  }

  private static IOException invalidResource(final String message) {
    return new IOException(message);
  }

  public float palmLength(final boolean b) {
    return (this.handCollisionTracks).handScale(b);
  }

  private BonePose samplePoseTrack(
      final BonePoseTrack bonePoseTrack, final double n, final boolean b, final String s) {
    final FrameInterpolation frameInterpolation =
        frameInterpolation((bonePoseTrack).rate(), (bonePoseTrack).frames(), n, b);
    final int length = (this.alternateMesh).bones.length;
    final BoneTransform[] array = new BoneTransform[length];
    for (int i = 0; i < length; ++i) {
      array[i] =
          ((bonePoseTrack).poses()[(frameInterpolation).from() * length + i])
              .interpolate(
                  (bonePoseTrack).poses()[(frameInterpolation).to() * length + i],
                  (frameInterpolation).alpha());
    }
    this.validateTransforms(array, s, n);
    return new BonePose(this, array);
  }

  public BonePose blendPose(final BonePose bonePose, final BonePose bonePose2, final float n) {
    this.requireOwnedPose(bonePose2);
    if (bonePose != null && (bonePose).boneCount.length == (this.primaryMesh).bones.length) {
      for (int i = 0; i < (this.primaryMesh).bones.length; ++i) {
        final SkeletonBone skeletonBone = (((bonePose).assets).primaryMesh).bones[i];
        final SkeletonBone skeletonBone2 = (this.primaryMesh).bones[i];
        if (!((skeletonBone).name()).equals((skeletonBone2).name())
            || (skeletonBone).parent() != (skeletonBone2).parent()) {
          throw new IllegalArgumentException("世界骨骼快照层级不匹配");
        }
      }
      return this.interpolatePose(new BonePose(this, (bonePose).boneCount), bonePose2, n);
    }
    throw new IllegalArgumentException("世界骨骼快照不匹配");
  }

  private static int[] skeletonParentIndices(final SkeletonBone[] array) throws IOException {
    final int[] array2 = new int[array.length];
    final boolean[] array3 = new boolean[array.length];
    int i = 0;
    while (i < array.length) {
      final int n = i;
      for (int j = 0; j < array.length; ++j) {
        if (!array3[j] && ((array[j]).parent() < 0 || array3[(array[j]).parent()])) {
          array3[j] = true;
          array2[i++] = j;
        }
      }
      if (i == n) {
        throw invalidResource("骨骼层级包含循环");
      }
    }
    return array2;
  }

  private static BoneTransform[] readPackedTransforms(
      final byte[] buf, final int n, final int n2, final int n3) throws IOException {
    final DataInputStream dataInputStream =
        new DataInputStream(
            new ByteArrayInputStream(
                buf, Math.toIntExact((long) n + n2 * (long) n3 * 40L), n3 * 40));
    try {
      final BoneTransform[] array = new BoneTransform[n3];
      for (int i = 0; i < n3; ++i) {
        array[i] = readTransform(dataInputStream);
      }
      final BoneTransform[] array2 = array;
      (dataInputStream).close();
      return array2;
    } catch (final Throwable t) {
      try {
        (dataInputStream).close();
      } catch (final Throwable t2) {
        (t).addSuppressed(t2);
      }
      throw t;
    }
  }

  public boolean isThirdPersonClip(final String s) {
    return (this.handBoneTracks).containsKey(this.resolveClip(s));
  }

  public static List<RenderMesh> loadMeshParts(final String s, final String s2, final String k1)
      throws IOException {
    if (s == null || !s.startsWith("/assets/") || !s.endsWith("/") || s.contains("..")) {
      throw new IllegalArgumentException("无效武器资源路径");
    }
    if (s2 != null && s2.matches("(_[a-z0-9_]+)?") && k1 != null && k1.matches("[a-z0-9_]+")) {
      final SkeletonMeshData skeletonMesh = readSkeletonMesh(s, ("world" + s2 + ".bin"), false);
      BoneTransform[] array =
          readTrackMap(
                  s,
                  "third_person_animations.bin",
                  skeletonMesh.bones.length,
                  Map.of(k1, Double.valueOf(0.0)),
                  false,
                  false)
              .get(k1);
      if (array == null) {
        array = new BoneTransform[skeletonMesh.bones.length];
        for (int i = 0; i < array.length; ++i) {
          array[i] = skeletonMesh.bones[i].bind();
        }
      }
      final SkeletonAnimationTiming read =
          SkeletonAnimationTiming.read(
              ProtectedResources.open((Class) WeaponAssets.class, s + "mechanism.json"),
              skeletonMesh);
      if (read != null) {
        final BoneTransform[] array2 =
            readTrackMap(
                    s,
                    "animations.bin",
                    skeletonMesh.bones.length,
                    Map.of(read.resourcePath, Double.valueOf(read.duration(k1, 0.0))),
                    true,
                    true)
                .get(read.resourcePath);
        if (array2 == null) {
          throw new IOException("Missing mechanical loop");
        }
        for (final int n : read.parentIndices) {
          array[n] = array2[n];
        }
      }
      return CpuMeshSkinner.skinPrimaryMeshes(
          skeletonMesh, matricesFromTransforms(skeletonMesh, array));
    }
    throw new IllegalArgumentException("无效武器展示形态");
  }

  private static Map<String, BoneTransform[]> readTrackMap(
      final String s,
      final String s2,
      final int n,
      final Map<String, Double> map,
      final boolean b,
      final boolean b2)
      throws IOException {
    final byte[] requiredResource = readRequiredResource(s, s2, b2);
    if (requiredResource == null) {
      return Map.of();
    }
    final DataInputStream dataInputStream =
        new DataInputStream(new ByteArrayInputStream(requiredResource));
    try {
      requireEndOfStream(dataInputStream, 1380073777);
      if ((dataInputStream).readInt() != n) {
        throw invalidResource("动作骨骼数与模型不同");
      }
      final int checkedCount = checkedCount((dataInputStream).readInt(), 1, 64, "动作数");
      final HashSet set = new HashSet();
      final HashMap hashMap = new HashMap();
      for (int i = 0; i < checkedCount; ++i) {
        final String string = readString(dataInputStream);
        if (!(set).add(string)) {
          throw invalidResource("刀身动作名重复");
        }
        final float finiteFloat = readFiniteFloat(dataInputStream);
        final int checkedCount2 = checkedCount((dataInputStream).readInt(), 1, 36000, "帧数");
        final long n2 = checkedCount2 * (long) n * 40L;
        skipBytes(dataInputStream, n2);
        final Double n3 = map.get(string);
        if (n3 != null) {
          final double a =
              b
                  ? (Double.valueOf(n3) * finiteFloat % checkedCount2)
                  : Math.min(checkedCount2 - 1, (double) Double.valueOf(n3) * (double) finiteFloat);
          final int n4 = (int) Math.floor(a);
          final int n5 = b ? ((n4 + 1) % checkedCount2) : Math.min(n4 + 1, checkedCount2 - 1);
          final float n6 = (float) (a - n4);
          final int n7 = requiredResource.length - (dataInputStream).available();
          final BoneTransform[] packedTransforms =
              readPackedTransforms(requiredResource, n7, n4, n);
          final BoneTransform[] packedTransforms2 =
              readPackedTransforms(requiredResource, n7, n5, n);
          for (int j = 0; j < packedTransforms.length; ++j) {
            packedTransforms[j] = (packedTransforms[j]).interpolate(packedTransforms2[j], n6);
          }
          (hashMap).put(string, packedTransforms);
        }
        (dataInputStream).skipNBytes(n2);
      }
      validateHeader(dataInputStream);
      final HashMap hashMap2 = hashMap;
      (dataInputStream).close();
      return hashMap2;
    } catch (final Throwable t) {
      try {
        (dataInputStream).close();
      } catch (final Throwable t2) {
        (t).addSuppressed(t2);
      }
      throw t;
    }
  }

  public CameraPose sampleCamera(final String s, final double n, final boolean b) {
    return (this.cameraAnimationLibrary).sample(this.resolveBoneFallback(s), n, b);
  }

  private static Matrix4f readMatrix(
      final DataInputStream dataInputStream, final float[] array, final Matrix4f matrix4f)
      throws IOException {
    for (int i = 0; i < array.length; ++i) {
      array[i] = readFloat(dataInputStream);
    }
    if (Math.abs(array[3]) <= 1.0E-4f
        && Math.abs(array[7]) <= 1.0E-4f
        && Math.abs(array[11]) <= 1.0E-4f
        && Math.abs(array[15] - 1.0f) <= 1.0E-4f) {
      return (matrix4f).set(array);
    }
    throw invalidResource("矩阵不是仿射变换");
  }

  private static String readString(final DataInputStream dataInputStream) throws IOException {
    final int checkedCount = checkedCount((dataInputStream).readUnsignedShort(), 1, 128, "字符串长度");
    final byte[] nBytes = (dataInputStream).readNBytes(checkedCount);
    if (nBytes.length != checkedCount) {
      throw new EOFException("字符串被截断");
    }
    final byte[] array = nBytes;
    for (int length = nBytes.length, i = 0; i < length; ++i) {
      final byte b = array[i];
      if (b < 32 || b > 126) {
        throw invalidResource("字符串不是可见ASCII");
      }
    }
    return new String(nBytes, StandardCharsets.US_ASCII);
  }
}

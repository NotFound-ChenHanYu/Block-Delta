//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import blockdelta.client.model.CpuMeshSkinner;
import blockdelta.client.model.RenderMesh;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.medical.MedicalItemType;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class MedicalAnimationAssets {
  private final MedicalItemType medicalItem;
  private final Map<RenderQuality, List<RenderMesh>> meshByRenderQuality;
  private final Matrix4f matrix;
  private final WeaponAssets thirdPersonAssets;
  private static final Map<MedicalItemType, MedicalAnimationAssets>
      medicalAnimationAssetsByMedicalItemType;
  private final WeaponAssets firstPersonAssets;
  private final WeaponAssets displayAssets;

  public String texturePath(final String s) {
    return textureForClip(this.medicalItem, s);
  }

  public BonePose sampleBonePose(final String s, final double n, final boolean b) {
    return (this.firstPersonAssets).sampleBladeBones(s, n, b);
  }

  public synchronized List<RenderMesh> staticMeshes() {
    return (this.meshByRenderQuality)
        .computeIfAbsent(
            RenderQuality.current(),
            p0 ->
                CpuMeshSkinner.skinAlternateMeshes(
                    (this.displayAssets).primaryMesh(),
                    (this.displayAssets)
                        .sampleMeshMatrices(
                            (this.displayAssets).primaryMesh(), "idle", 0.0, false)));
  }

  public Matrix4f displayTransform() {
    return new Matrix4f((Matrix4fc) this.matrix);
  }

  public BonePose blendPoses(final BonePose bonePose, final BonePose bonePose2, final float n) {
    return (this.firstPersonAssets).interpolatePose(bonePose, bonePose2, n);
  }

  public static synchronized MedicalAnimationAssets forMedicalItem(final MedicalItemType obj) {
    return (MedicalAnimationAssets.medicalAnimationAssetsByMedicalItemType)
        .computeIfAbsent(Objects.requireNonNull(obj), MedicalAnimationAssets::new);
  }

  public static String textureForClip(final MedicalItemType medicalItemType, final String s) {
    return "blockdelta:textures/consumable/" + (medicalItemType).itemId() + "/" + s + ".png";
  }

  public List<RenderMesh> meshesAt(final String s, double n) {
    final boolean b = (s).equals("prone_medical_equip") || (s).equals("prone_medical_idle");
    final String s2 =
        b ? "prone_medical_start" : ((this.thirdPersonAssets).hasCameraClip(s) ? s : "idle");
    if (b) {
      n = 0.0;
    }
    return CpuMeshSkinner.skinAlternateMeshes(
        (this.thirdPersonAssets).primaryMesh(),
        (this.thirdPersonAssets)
            .sampleMeshMatrices(
                (this.thirdPersonAssets).primaryMesh(), s2, n, (s2).endsWith("_loop")));
  }

  public List<RenderMesh> sampleMeshes(final String s, final double n, final boolean b) {
    return this.meshesForPose(this.sampleBonePose(s, n, b));
  }

  public static String normalizePath(final String s) {
    return textureForClip(MedicalItemType.OUTDOOR_MEDICAL_BOX, s);
  }

  static {
    medicalAnimationAssetsByMedicalItemType =
        new EnumMap<MedicalItemType, MedicalAnimationAssets>(MedicalItemType.class);
  }

  public FirstPersonHandPose sampleHands(final String s, final double n, final boolean b) {
    return (this.firstPersonAssets).sampleHands(s, n, b);
  }

  private MedicalAnimationAssets(final MedicalItemType medicalItem) {
    this.meshByRenderQuality = new EnumMap<RenderQuality, List<RenderMesh>>(RenderQuality.class);
    this.medicalItem = medicalItem;
    try {
      final String s = "/assets/blockdelta/consumable/" + (medicalItem).itemId() + "/";
      this.firstPersonAssets = WeaponAssets.loadDefault(s);
      this.thirdPersonAssets = WeaponAssets.load((s + "third_person/"));
      this.displayAssets = WeaponAssets.load((s + "display/"));
    } catch (final IOException cause) {
      throw new IllegalStateException("Medical box assets could not be loaded", cause);
    }
    final Vector3f vector3f = new Vector3f(Float.POSITIVE_INFINITY);
    final Vector3f vector3f2 = new Vector3f(Float.NEGATIVE_INFINITY);
    final List<RenderMesh> skinPrimaryMeshes =
        CpuMeshSkinner.skinPrimaryMeshes(
            (this.displayAssets).primaryMesh(),
            (this.displayAssets)
                .sampleMeshMatrices((this.displayAssets).primaryMesh(), "idle", 0.0, false));
    (this.meshByRenderQuality).put(RenderQuality.VERY_HIGH, skinPrimaryMeshes);
    final Iterator<RenderMesh> iterator = (skinPrimaryMeshes).iterator();
    while ((iterator).hasNext()) {
      final float[] normals = ((iterator).next()).positions();
      for (int i = 0; i < normals.length; i += 3) {
        final Vector3f vector3f3 = new Vector3f(normals[i], normals[i + 1], normals[i + 2]);
        (vector3f).min((Vector3fc) vector3f3);
        (vector3f2).max((Vector3fc) vector3f3);
      }
    }
    final Vector3f sub = (new Vector3f((Vector3fc) vector3f2)).sub((Vector3fc) vector3f);
    this.matrix =
        (((new Matrix4f()).translation(0.5f, 0.5f, 0.5f))
                .scale(0.7f / Math.max((sub).x, Math.max((sub).y, (sub).z))))
            .translate(
                (Vector3fc)
                    ((new Vector3f((Vector3fc) vector3f)).add((Vector3fc) vector3f2)).mul(-0.5f));
  }

  public List<RenderMesh> meshesForPose(final BonePose bonePose) {
    return CpuMeshSkinner.skinAlternateMeshes(
        (this.firstPersonAssets).alternateMesh(),
        (this.firstPersonAssets)
            .meshBoneMatrices((this.firstPersonAssets).alternateMesh(), bonePose));
  }

  public float animationDuration(final boolean b) {
    return ((this.firstPersonAssets).palmRigSettings()).palmLength(b);
  }

  public static MedicalAnimationAssets defaultAssets() {
    return forMedicalItem(MedicalItemType.OUTDOOR_MEDICAL_BOX);
  }
}

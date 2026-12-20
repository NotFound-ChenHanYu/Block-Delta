//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.animation;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class BonePose {
  public final WeaponAssets assets;
  public final BoneTransform[] boneCount;

  public BonePose(final WeaponAssets assets, final BoneTransform[] boneCount) {
    this.assets = assets;
    this.boneCount = boneCount;
  }

  public int boneCount() {
    return this.boneCount.length;
  }

  public Matrix4f boneMatrix(final int n) {
    return this.boneCount[n].toMatrix();
  }

  public void setBoneTransform(
      final WeaponAssets weaponAssets,
      final int n,
      final Vector3f vector3f,
      final Quaternionf quaternionf,
      final Vector3f vector3f2) {
    if (this.assets != weaponAssets) {
      throw new IllegalArgumentException("骨骼姿态不属于武器资源");
    }
    final BoneTransform boneTransform = this.boneCount[n];
    vector3f.set((Vector3fc) boneTransform.position());
    quaternionf.set((Quaternionfc) boneTransform.rotation());
    vector3f2.set((Vector3fc) boneTransform.scale());
  }
}

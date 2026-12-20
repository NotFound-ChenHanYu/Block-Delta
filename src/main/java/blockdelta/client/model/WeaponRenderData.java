//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.model;

import blockdelta.client.animation.FirstPersonHandPose;
import blockdelta.client.render.MaterialAnimationState;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.List;

public record WeaponRenderData(
    WeaponDefinition weapon,
    FirstPersonHandPose hands,
    List<RenderMesh> meshes,
    MaterialAnimationState material,
    List<RenderMesh> props) {
  public WeaponRenderData(
      final WeaponDefinition weapon,
      final FirstPersonHandPose hands,
      final List<RenderMesh> meshes,
      final MaterialAnimationState material) {
    this(weapon, hands, meshes, material, List.of());
  }

  public WeaponRenderData(
      final WeaponDefinition weapon,
      final FirstPersonHandPose hands,
      final List<RenderMesh> meshes,
      final MaterialAnimationState material,
      final List<RenderMesh> props) {
    final List<RenderMesh> copy = List.copyOf(meshes);
    final List<RenderMesh> copy2 = List.copyOf(props);
    this.weapon = weapon;
    this.hands = hands;
    this.meshes = copy;
    this.material = material;
    this.props = copy2;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.render;

import blockdelta.client.animation.PlayerPose;
import blockdelta.client.model.RenderMesh;
import blockdelta.common.weapon.WeaponDefinition;
import java.util.List;
import java.util.Objects;

public record PlayerWeaponRenderState(
    PlayerPose pose,
    WeaponDefinition weapon,
    String form,
    String clip,
    double time,
    List<RenderMesh> meshes,
    MaterialAnimationState material,
    boolean overrideArms,
    boolean offhand) {
  public String clip() {
    return this.clip;
  }

  public boolean overrideArms() {
    return this.overrideArms;
  }

  public PlayerWeaponRenderState(
      final PlayerPose pose,
      final WeaponDefinition weapon,
      final String form,
      final String clip,
      final double time,
      final List<RenderMesh> meshes,
      final MaterialAnimationState material,
      final boolean overrideArms,
      final boolean offhand) {
    Objects.requireNonNull(pose);
    Objects.requireNonNull(form);
    Objects.requireNonNull(clip);
    final List<RenderMesh> copy = List.copyOf(meshes);
    Objects.requireNonNull(material);
    this.pose = pose;
    this.weapon = weapon;
    this.form = form;
    this.clip = clip;
    this.time = time;
    this.meshes = copy;
    this.material = material;
    this.overrideArms = overrideArms;
    this.offhand = offhand;
  }

  public String form() {
    return this.form;
  }

  public WeaponDefinition weapon() {
    return this.weapon;
  }

  public PlayerPose pose() {
    return this.pose;
  }

  public List<RenderMesh> meshes() {
    return this.meshes;
  }

  public MaterialAnimationState material() {
    return this.material;
  }

  public double time() {
    return this.time;
  }

  public boolean offhand() {
    return this.offhand;
  }
}

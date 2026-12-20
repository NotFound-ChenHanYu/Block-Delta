//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.ClientPlayerHooks;
import blockdelta.client.animation.PoseOverrideAccess;
import blockdelta.client.animation.WeaponRenderStateAccess;
import blockdelta.client.render.PlayerWeaponLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AvatarRenderer.class})
public abstract class AvatarRendererMixin {
  @Inject(
      method = {"renderHand"},
      at = {@At("HEAD")})
  private void hideFirstPersonArms(
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n,
      final Identifier identifier,
      final ModelPart modelPart,
      final boolean b,
      final CallbackInfo callbackInfo) {
    final PlayerModel playerModel = (PlayerModel) ((AvatarRenderer) (Object) this).getModel();
    playerModel.rightArm.skipDraw = false;
    playerModel.leftArm.skipDraw = false;
    playerModel.rightSleeve.skipDraw = false;
    playerModel.leftSleeve.skipDraw = false;
  }

  @Inject(
      method = {
        "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"
      },
      at = {@At("TAIL")})
  private void updateWeaponRenderState(
      final Avatar avatar,
      final AvatarRenderState avatarRenderState,
      final float n,
      final CallbackInfo callbackInfo) {
    ((WeaponRenderStateAccess) avatarRenderState)
        .setBlockdeltaWeaponRenderState(
            (avatar instanceof AbstractClientPlayer)
                ? ClientPlayerHooks.weaponRenderState(
                    (AbstractClientPlayer) avatar, (double) Util.getMillis() / 1000.0)
                : null);
  }

  @Inject(
      method = {"<init>"},
      at = {@At("TAIL")})
  private void addWeaponRenderLayer(
      final EntityRendererProvider.Context context,
      final boolean b,
      final CallbackInfo callbackInfo) {
    final AvatarRenderer avatarRenderer = (AvatarRenderer) (Object) this;
    ((PoseOverrideAccess) avatarRenderer.getModel()).restorePoseOverride();
    ((LivingEntityRendererInvoker) (Object) this)
        .blockdelta$addLayer(
            new PlayerWeaponLayer(
                (RenderLayerParent<AvatarRenderState, PlayerModel>) avatarRenderer));
  }

  @Redirect(
      method = {
        "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V"
      },
      at = {
        @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;swimAmount:F")
      })
  private float adjustSwimAmount(final AvatarRenderState avatarRenderState) {
    return (((WeaponRenderStateAccess) avatarRenderState).blockdeltaWeaponRenderState() == null)
        ? avatarRenderState.swimAmount
        : 0.0f;
  }
}

//
// Decompiled by Procyon v0.6.0
//

package blockdelta.mixin;

import blockdelta.client.BlockDeltaClient;
import blockdelta.client.ClientPlayerHooks;
import blockdelta.client.FirstPersonItemRenderer;
import blockdelta.client.animation.AnimationSnapshot;
import blockdelta.client.animation.FirstPersonPoseSampler;
import blockdelta.client.render.PlayerSkinContext;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FirstPersonHandsAndItemsRenderer.class})
public abstract class FirstPersonHandsAndItemsRendererMixin {
  @Inject(
      method = {"submitArmWithItem"},
      at = {@At("HEAD")},
      cancellable = true)
  private void renderAnimatedHandsAndItems(
      final PlayerRenderState playerRenderState,
      final FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
      final float n,
      final float n2,
      final InteractionHand interactionHand,
      final float n3,
      final ItemStack itemStack,
      final float n4,
      final PoseStack poseStack,
      final SubmitNodeCollector submitNodeCollector,
      final int n5,
      final CallbackInfo callbackInfo) {
    if (interactionHand == InteractionHand.MAIN_HAND
        && (MedicalItemType.forIdentifier(
                    BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString())
                != null
            || ClientPlayerHooks.medicalAnimationController.isActive(
                (double) Util.getMillis() / 1000.0))) {
      callbackInfo.cancel();
      final LocalPlayer player = Minecraft.getInstance().player;
      if (!firstPersonHandsAndItemsRenderState.isScoping
          && playerRenderState.hasPlayer
          && player != null) {
        FirstPersonItemRenderer.renderMedicalItem(
            (AbstractClientPlayer) player,
            n,
            interactionHand,
            itemStack,
            poseStack,
            submitNodeCollector,
            n5);
      }
      return;
    }
    final WeaponDefinition weapon =
        WeaponRegistry.findWeapon(BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString());
    if (weapon == null) {
      return;
    }
    callbackInfo.cancel();
    final LocalPlayer player2 = Minecraft.getInstance().player;
    final AvatarRenderState avatarRenderState = playerRenderState.avatarRenderState;
    if (firstPersonHandsAndItemsRenderState.isScoping
        || !playerRenderState.hasPlayer
        || player2 == null
        || avatarRenderState == null
        || avatarRenderState.id != player2.getId()) {
      return;
    }
    final double n6 = Util.getMillis() / 1000.0;
    final AnimationSnapshot sampleWeapon =
        BlockDeltaClient.animationController.sampleWeapon(
            interactionHand == InteractionHand.OFF_HAND, weapon.identifier(), n6);
    if (sampleWeapon == null) {
      return;
    }
    FirstPersonItemRenderer.renderWeapon(
        new PlayerSkinContext(
            Minecraft.getInstance()
                .getEntityRenderDispatcher()
                .getRenderer(avatarRenderState)
                .getModel(),
            avatarRenderState.skin.body().texturePath(),
            avatarRenderState.mainArm,
            avatarRenderState.skin.model() == PlayerModelType.SLIM,
            avatarRenderState.isInvisible,
            avatarRenderState.showRightSleeve,
            avatarRenderState.showLeftSleeve,
            firstPersonHandsAndItemsRenderState.offHandItem.isEmpty()),
        interactionHand,
        FirstPersonPoseSampler.sampleWeaponForForm(
            weapon,
            sampleWeapon,
            n6,
            BlockDeltaClient.animationController.selectedForm(
                interactionHand == InteractionHand.OFF_HAND, weapon.identifier())),
        poseStack,
        submitNodeCollector,
        n5);
  }
}

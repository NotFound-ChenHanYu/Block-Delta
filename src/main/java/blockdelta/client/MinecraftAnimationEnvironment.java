//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.render.IrisShaderIntegration;
import blockdelta.client.sound.AnimationEnvironment;
import blockdelta.client.sound.ListenerPositionProvider;
import blockdelta.client.sound.SpatialAudioRuntime;
import blockdelta.common.BlockDeltaMod;
import blockdelta.common.config.EffectiveConfiguration;
import blockdelta.common.network.WeaponAttackRequestPayload;
import blockdelta.common.weapon.PlayerInputState;
import blockdelta.common.weapon.ServerAttackRequests;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponFormSelection;
import java.util.Iterator;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Pose;

public final class MinecraftAnimationEnvironment implements AnimationEnvironment {
  @Override
  public void onAttackDamageTime(final String s, final boolean b, final int n, final long n2) {
    WeaponFormSelection.applyDrawnFormAtDamageTime(s, b, n, n2);
  }

  @Override
  public Object playSound(final String s, final boolean b, final boolean b2) {
    final Identifier parse = Identifier.parse(s);
    if (!(BlockDeltaMod.identifiers).contains(parse)) {
      return null;
    }
    if (b2) {
      ListenerPositionProvider.reset();
      return SpatialAudioRuntime.playLocalSound(s, b);
    }
    final SimpleSoundInstance simpleSoundInstance =
        new SimpleSoundInstance(
            parse,
            SoundSource.PLAYERS,
            1.0f,
            1.0f,
            SoundInstance.createUnseededRandom(),
            b,
            0,
            SoundInstance.Attenuation.NONE,
            0.0,
            0.0,
            0.0,
            true);
    ((Minecraft.getInstance()).getSoundManager()).play((SoundInstance) simpleSoundInstance);
    return simpleSoundInstance;
  }

  @Override
  public void preloadTextures(final WeaponDefinition weaponDefinition, final Set<String> set) {
    final TextureManager textureManager = (Minecraft.getInstance()).getTextureManager();
    final Iterator<String> iterator = (set).iterator();
    while ((iterator).hasNext()) {
      (textureManager)
          .getTexture(Identifier.parse((weaponDefinition).texturePath((iterator).next())));
    }
  }

  @Override
  public void synchronizeAnimation(
      final String s, final String s2, final boolean b, final String s3, final double n) {
    ClientPlayerHooks.synchronizeAnimation(s, s2, b, s3, n);
  }

  @Override
  public void selectForm(final String s) {
    WeaponFormSelection.selectForm(s);
  }

  @Override
  public Object currentLevel() {
    return (Minecraft.getInstance()).level;
  }

  @Override
  public boolean canSendAttackRequests() {
    return (Minecraft.getInstance()).getConnection() != null
        && ClientPlayNetworking.canSend((CustomPacketPayload.Type) WeaponAttackRequestPayload.TYPE);
  }

  @Override
  public Object playOneShotSound(final String s) {
    return this.playNonSpatialSound(s, false);
  }

  @Override
  public String selectedForm(final String s, final boolean b) {
    return WeaponFormSelection.selectedForm(s, b);
  }

  @Override
  public Object heldItemIdentity(final String s, final boolean b) {
    final LocalPlayer player = (Minecraft.getInstance()).player;
    return (player == null)
        ? null
        : ServerAttackRequests.itemIdentity(
            b ? (player).getOffhandItem() : (player).getMainHandItem());
  }

  @Override
  public Object playNonSpatialSound(final String s, final boolean b) {
    return this.playSound(s, b, false);
  }

  @Override
  public void stopSound(final Object o) {
    SpatialAudioRuntime.stopSound(o);
  }

  @Override
  public boolean shadersDisabled() {
    return !IrisShaderIntegration.shadersEnabled();
  }

  @Override
  public boolean isPrivateSingleplayer() {
    return EffectiveConfiguration.isPrivateSingleplayer();
  }

  @Override
  public void sendAttackRequest(
      final String weapon, final int slot, final int stage, final long request) {
    WeaponFormSelection.synchronizeForm(weapon, request);
    ClientPlayNetworking.send(
        (CustomPacketPayload) new WeaponAttackRequestPayload(weapon, slot, stage, request));
  }

  @Override
  public PlayerInputState input() {
    final Minecraft instance = Minecraft.getInstance();
    final LocalPlayer player = (instance).player;
    return new PlayerInputState(
        player,
        (player == null) ? -1 : ((player).getInventory()).getSelectedSlot(),
        (player == null)
            ? ""
            : (((DefaultedRegistry) BuiltInRegistries.ITEM)
                    .getKey((Object) ((player).getMainHandItem()).getItem()))
                .toString(),
        (player == null)
            ? ""
            : (((DefaultedRegistry) BuiltInRegistries.ITEM)
                    .getKey((Object) ((player).getOffhandItem()).getItem()))
                .toString(),
        Util.getMillis() / 1000.0,
        player != null && (instance).level != null,
        MinecraftClientAccess.isScreenOpen(),
        player != null && (player).isUsingItem(),
        player != null && (player).isSpectator(),
        false,
        (player == null) ? 0.0 : ((player).getDeltaMovement()).horizontalDistance(),
        player != null && (player).isSprinting(),
        player != null && (player).getPose() == Pose.SWIMMING && !(player).isInWater(),
        player != null && (player).isInWater(),
        (player == null)
            ? 0.0
            : (-((player).getDeltaMovement()).x
                    * Math.sin(Math.toRadians((double) (player).getYRot()))
                + ((player).getDeltaMovement()).z
                    * Math.cos(Math.toRadians((double) (player).getYRot()))),
        (player == null)
            ? 0.0
            : (((player).getDeltaMovement()).x
                    * Math.cos(Math.toRadians((double) (player).getYRot()))
                + ((player).getDeltaMovement()).z
                    * Math.sin(Math.toRadians((double) (player).getYRot()))),
        (player == null) ? 0.0 : ((player).getDeltaMovement()).y);
  }
}

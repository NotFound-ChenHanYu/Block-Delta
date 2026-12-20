//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.animation.CrawlingStateAccess;
import blockdelta.client.animation.LocomotionInput;
import blockdelta.client.animation.RemoteAnimationRegistry;
import blockdelta.client.render.PlayerWeaponRenderState;
import blockdelta.client.sound.ListenerPositionProvider;
import blockdelta.client.sound.RemoteWeaponAudio;
import blockdelta.client.sound.SpatialAudioRuntime;
import blockdelta.common.config.EffectiveConfiguration;
import blockdelta.common.medical.MedicalAnimationController;
import blockdelta.common.medical.MedicalItem;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.network.AnimationRequestPayload;
import blockdelta.common.network.CrawlingPayload;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponFormSelection;
import blockdelta.common.weapon.WeaponItemIdentity;
import blockdelta.common.weapon.WeaponRegistry;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ClientPlayerHooks {
  private static Object lastConnection;
  private static boolean serverSupportsAnimations;
  private static final RemoteAnimationRegistry remoteAnimationRegistry;
  public static final MedicalAnimationController medicalAnimationController;
  private static final blockdelta.client.PlayerAnimationPreferences userAcceptancePreferences;
  private static Object lastLevel;
  private static final RemoteWeaponAudio remoteWeaponAudio;
  private static long requestSequence;

  private ClientPlayerHooks() {}

  private static void sendAnimationRequest(
      final String weapon, final boolean offhand, final String clip) {
    final Minecraft instance = Minecraft.getInstance();
    if ((instance).player == null
        || (instance).getConnection() == null
        || !ClientPlayNetworking.canSend((CustomPacketPayload.Type) AnimationRequestPayload.TYPE)) {
      return;
    }
    ClientPlayNetworking.send(
        (CustomPacketPayload)
            new AnimationRequestPayload(
                (ClientPlayerHooks.userAcceptancePreferences).fineAnimations(),
                weapon,
                offhand,
                clip,
                ++ClientPlayerHooks.requestSequence));
  }

  private static MedicalItemType medicalItemForPlayer(
      final AbstractClientPlayer abstractClientPlayer) {
    if (abstractClientPlayer != null
        && (abstractClientPlayer).isAlive()
        && !(abstractClientPlayer).isSpectator()) {
      final Item item = ((abstractClientPlayer).getMainHandItem()).getItem();
      if (item instanceof final MedicalItem medicalItem) {
        return medicalItem.definition();
      }
    }
    return null;
  }

  static {
    medicalAnimationController =
        new MedicalAnimationController(new MinecraftAnimationEnvironment());
    remoteAnimationRegistry =
        new RemoteAnimationRegistry(
            () -> (ClientPlayerHooks.medicalAnimationController).selectedSlot());
    remoteWeaponAudio = new RemoteWeaponAudio(SpatialAudioRuntime.backend());
    userAcceptancePreferences =
        new blockdelta.client.PlayerAnimationPreferences(
            (((Minecraft.getInstance()).gameDirectory).toPath()).resolve("config/blockdelta.json"));
  }

  public static PlayerWeaponRenderState weaponRenderState(
      final AbstractClientPlayer abstractClientPlayer, final double n) {
    if (!(abstractClientPlayer).isAlive()
        || (abstractClientPlayer).isRemoved()
        || (abstractClientPlayer).isSpectator()
        || (abstractClientPlayer).isSleeping()
        || (abstractClientPlayer).isPassenger()
        || (abstractClientPlayer).isFallFlying()
        || (abstractClientPlayer).isAutoSpinAttack()) {
      return null;
    }
    final WeaponDefinition weaponForPlayer = weaponForPlayer(abstractClientPlayer);
    final boolean b = false;
    final PlayerWeaponRenderState samplePlayer =
        (ClientPlayerHooks.remoteAnimationRegistry)
            .samplePlayer(
                (abstractClientPlayer).getUUID(),
                n,
                (abstractClientPlayer).getMainArm() == HumanoidArm.LEFT != b,
                true);
    if (blockdelta.client.ExternalWeaponAnimationCompatibility.isExternalWeaponItem(
            ((abstractClientPlayer).getMainHandItem()).getItem())
        && (samplePlayer == null || ((samplePlayer).clip()).startsWith("medical_"))) {
      return null;
    }
    return (samplePlayer != null
            && (samplePlayer).weapon() == weaponForPlayer
            && (samplePlayer).offhand() == b)
        ? samplePlayer
        : null;
  }

  public static void attack() {
    final Minecraft instance = Minecraft.getInstance();
    resetWorldState(instance);
    if ((instance).player != null
        && (instance).level != null
        && !MinecraftClientAccess.isScreenOpen()
        && ((instance).player).isAlive()
        && !((instance).player).isSpectator()
        && weaponForPlayer((AbstractClientPlayer) (instance).player) == null
        && !blockdelta.client.ExternalWeaponAnimationCompatibility.isExternalWeaponItem(
            (((instance).player).getMainHandItem()).getItem())) {
      (ClientPlayerHooks.remoteAnimationRegistry)
          .setPlayerAnimation(
              ((instance).player).getUUID(),
              "",
              "default",
              false,
              "punch",
              (double) Util.getMillis() / 1000.0);
      sendAnimationRequest("", false, "punch");
    }
  }

  public static void synchronizeAnimation(
      final String s, final String s2, final boolean b, final String s3, final double n) {
    final Minecraft instance = Minecraft.getInstance();
    resetWorldState(instance);
    if ((instance).player != null && !b) {
      (ClientPlayerHooks.remoteAnimationRegistry)
          .setPlayerAnimation(((instance).player).getUUID(), s, s2, b, s3, n);
      if ((s3).startsWith("equip") || (s3).startsWith("inspect")) {
        sendAnimationRequest(s, b, s3);
      }
    }
  }

  private static void resetWorldState(final Minecraft minecraft) {
    ListenerPositionProvider.setListenerPosition(() -> (MinecraftClientAccess.camera()).position());
    if (ClientPlayerHooks.lastLevel != (minecraft).level) {
      (ClientPlayerHooks.medicalAnimationController)
          .updateMedicalAction(null, null, false, 0.0, (double) Util.getMillis() / 1000.0);
      ClientPlayerHooks.lastLevel = (minecraft).level;
      ClientPlayerHooks.lastConnection = null;
      ClientPlayerHooks.serverSupportsAnimations = false;
    }
    (ClientPlayerHooks.remoteAnimationRegistry)
        .removePlayer(
            ClientPlayerHooks.lastLevel,
            ((minecraft).level == null)
                ? ""
                : ((ResourceKey) ((minecraft).level).dimension()).toString());
    (ClientPlayerHooks.remoteWeaponAudio)
        .resetWorld(
            ClientPlayerHooks.lastLevel,
            ((minecraft).level == null)
                ? ""
                : ((ResourceKey) ((minecraft).level).dimension()).toString(),
            ((minecraft).player == null) ? null : ((minecraft).player).getUUID());
    SpatialAudioRuntime.updateSoundEnvironment(ClientPlayerHooks.lastLevel);
  }

  private static boolean mayUseMedicalItem(
      final AbstractClientPlayer abstractClientPlayer, final MedicalItemType medicalItemType) {
    return medicalItemType != null
        && (abstractClientPlayer).isUsingItem()
        && (abstractClientPlayer).hurtTime == 0
        && (abstractClientPlayer).getHealth() < (abstractClientPlayer).getMaxHealth()
        && (abstractClientPlayer).getUsedItemHand() == InteractionHand.MAIN_HAND
        && ((abstractClientPlayer).getUseItem()).getItem()
            == ((abstractClientPlayer).getMainHandItem()).getItem()
        && ((abstractClientPlayer).getMainHandItem()).getDamageValue()
            < (medicalItemType).capacityUnits();
  }

  public static void tick() {
    final Minecraft instance = Minecraft.getInstance();
    resetWorldState(instance);
    initializeDefaultBindings(instance);
    handleKeyBindings(instance);
    final LocalPlayer player = (instance).player;
    final MedicalItemType medicalItemForPlayer =
        medicalItemForPlayer((AbstractClientPlayer) player);
    final boolean b =
        mayUseMedicalItem(player, medicalItemForPlayer)
            && !MinecraftClientAccess.isScreenOpen()
            && (((instance).options).keyUse).isDown();
    (ClientPlayerHooks.medicalAnimationController)
        .updateMedicalAction(
            (player != null && (player).isAlive() && !(player).isSpectator()) ? player : null,
            medicalItemForPlayer,
            b,
            b ? ((player).getTicksUsingItem() / 20.0) : 0.0,
            (double) Util.getMillis() / 1000.0);
    while ((ModKeyBindings.INSPECT).consumeClick()) {
      (BlockDeltaClient.animationController).reset();
    }
    while ((ModKeyBindings.FINE_ANIMATIONS).consumeClick()) {
      if (!MinecraftClientAccess.isScreenOpen()) {
        (ClientPlayerHooks.userAcceptancePreferences)
            .setFineAnimations(!(ClientPlayerHooks.userAcceptancePreferences).fineAnimations());
        if ((instance).player != null) {
          ((instance).player)
              .sendOverlayMessage(
                  (Component)
                      Component.translatable(
                          ((ClientPlayerHooks.userAcceptancePreferences).fineAnimations()
                              ? "message.blockdelta.fine_animations_on"
                              : "message.blockdelta.fine_animations_off")));
        }
        sendAnimationRequest("", false, "");
      }
    }
    if ((instance).level != null && (instance).player != null) {
      final boolean canSend =
          ClientPlayNetworking.canSend((CustomPacketPayload.Type) AnimationRequestPayload.TYPE);
      if (ClientPlayerHooks.lastConnection != (instance).getConnection()
          || ClientPlayerHooks.serverSupportsAnimations != canSend) {
        ClientPlayerHooks.lastConnection = (instance).getConnection();
        ClientPlayerHooks.serverSupportsAnimations = canSend;
        if (canSend) {
          sendAnimationRequest("", false, "");
        }
      }
      final double n = Util.getMillis() / 1000.0;
      final HashSet<UUID> set = new HashSet<UUID>();
      final Iterator iterator = ((List) ((instance).level).players()).iterator();
      while ((iterator).hasNext()) {
        final AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) (iterator).next();
        (set).add((abstractClientPlayer).getUUID());
        final WeaponDefinition weaponForPlayer = weaponForPlayer(abstractClientPlayer);
        final boolean b2 = false;
        final ItemStack mainHandItem = (abstractClientPlayer).getMainHandItem();
        final String s =
            (weaponForPlayer == null)
                ? "default"
                : ((abstractClientPlayer == (instance).player)
                    ? WeaponFormSelection.selectedForm((weaponForPlayer).identifier(), b2)
                    : WeaponItemIdentity.form(mainHandItem));
        double n2 = (abstractClientPlayer).getX() - (abstractClientPlayer).xo;
        double n3 = (abstractClientPlayer).getZ() - (abstractClientPlayer).zo;
        double vertical = (abstractClientPlayer).getY() - (abstractClientPlayer).yo;
        if (n2 * n2 + vertical * vertical + n3 * n3 > 4.0) {
          vertical = (n2 = (n3 = 0.0));
        }
        final double radians = Math.toRadians((abstractClientPlayer).yBodyRot);
        final LocomotionInput locomotionInput =
            new LocomotionInput(
                -n2 * Math.sin(radians) + n3 * Math.cos(radians),
                n2 * Math.cos(radians) + n3 * Math.sin(radians),
                vertical,
                (abstractClientPlayer).isSprinting(),
                (abstractClientPlayer).isCrouching(),
                (abstractClientPlayer).isInWater(),
                (abstractClientPlayer).onGround(),
                (abstractClientPlayer).getPose() == Pose.SWIMMING
                    && !(abstractClientPlayer).isInWater());
        final MedicalItemType medicalItemForPlayer2 = medicalItemForPlayer(abstractClientPlayer);
        blockdelta.client.ExternalWeaponAnimationCompatibility.suppressEquipmentAnimations(
            abstractClientPlayer, weaponForPlayer != null || medicalItemForPlayer2 != null);
        final boolean b3 =
            mayUseMedicalItem(abstractClientPlayer, medicalItemForPlayer2)
                && (abstractClientPlayer != (instance).player
                    || (!MinecraftClientAccess.isScreenOpen()
                        && (((instance).options).keyUse).isDown()));
        (ClientPlayerHooks.remoteAnimationRegistry)
            .updatePlayerState(
                (abstractClientPlayer).getUUID(),
                locomotionInput,
                weaponForPlayer,
                s,
                b2,
                abstractClientPlayer == (instance).player,
                (ClientPlayerHooks.userAcceptancePreferences).fineAnimations(),
                n,
                medicalItemForPlayer2,
                b3,
                b3 ? ((abstractClientPlayer).getTicksUsingItem() / 20.0) : 0.0,
                (medicalItemForPlayer2 == null)
                    ? 0
                    : (EffectiveConfiguration.configuration())
                        .medicalPreparationTicks(medicalItemForPlayer2));
        (ClientPlayerHooks.remoteWeaponAudio)
            .applyMedicalState(
                (abstractClientPlayer).getUUID(),
                weaponForPlayer,
                medicalItemForPlayer2,
                b3,
                b3 ? ((abstractClientPlayer).getTicksUsingItem() / 20.0) : 0.0,
                (medicalItemForPlayer2 == null)
                    ? 0
                    : (EffectiveConfiguration.configuration())
                        .medicalPreparationTicks(medicalItemForPlayer2),
                (abstractClientPlayer).isAlive()
                    && !(abstractClientPlayer).isRemoved()
                    && !(abstractClientPlayer).isSpectator(),
                n);
      }
      (ClientPlayerHooks.remoteAnimationRegistry).retainPlayers(set);
      (ClientPlayerHooks.remoteWeaponAudio).retainPlayers(set);
    }
  }

  public static void receiveAnimationState(final PlayerAnimationState playerAnimationState) {
    resetWorldState(Minecraft.getInstance());
    (ClientPlayerHooks.remoteAnimationRegistry)
        .applySynchronizedState(playerAnimationState, (double) Util.getMillis() / 1000.0);
    (ClientPlayerHooks.remoteWeaponAudio)
        .applyAnimationState(playerAnimationState, (double) Util.getMillis() / 1000.0);
  }

  private static void initializeDefaultBindings(final Minecraft minecraft) {
    if (!(ClientPlayerHooks.userAcceptancePreferences).sdlDefaultsMigrated()
        && (minecraft).options != null) {
      int n = 0;
      if (((ModKeyBindings.INSPECT).saveString()).equals("key.keyboard.keypad.1")) {
        (ModKeyBindings.INSPECT).setKey((ModKeyBindings.INSPECT).getDefaultKey());
        n = 1;
      }
      if (((ModKeyBindings.FINE_ANIMATIONS).saveString()).equals("key.keyboard.297")) {
        (ModKeyBindings.FINE_ANIMATIONS).setKey((ModKeyBindings.FINE_ANIMATIONS).getDefaultKey());
        n = 1;
      }
      if (n != 0) {
        KeyMapping.resetMapping();
        ((minecraft).options).save();
      }
      (ClientPlayerHooks.userAcceptancePreferences).markSdlDefaultsMigrated();
    }
  }

  private static WeaponDefinition weaponForPlayer(final AbstractClientPlayer abstractClientPlayer) {
    return WeaponRegistry.findWeapon(
        (((DefaultedRegistry) BuiltInRegistries.ITEM)
                .getKey((Object) ((abstractClientPlayer).getMainHandItem()).getItem()))
            .toString());
  }

  private static void handleKeyBindings(final Minecraft minecraft) {
    boolean b = false;
    while ((ModKeyBindings.CRAWL).consumeClick()) {
      b = !b;
    }
    if ((minecraft).player != null
        && (minecraft).level != null
        && !MinecraftClientAccess.isScreenOpen()
        && ClientPlayNetworking.canSend((CustomPacketPayload.Type) CrawlingPayload.TYPE)) {
      final CrawlingStateAccess crawlingStateAccess = (CrawlingStateAccess) (minecraft).player;
      final boolean crawling = (crawlingStateAccess).isCrawling();
      final boolean b2 = !(((minecraft).options).keyJump).isDown() && b != crawling;
      if (crawling != b2) {
        (crawlingStateAccess).setCrawling(b2);
        ClientPlayNetworking.send((CustomPacketPayload) new CrawlingPayload(b2));
      }
    }
  }
}

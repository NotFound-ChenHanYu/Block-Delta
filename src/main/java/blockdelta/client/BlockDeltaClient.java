//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client;

import blockdelta.client.animation.ClientAnimationController;
import blockdelta.client.model.MedicalItemModel;
import blockdelta.client.model.WeaponItemModel;
import blockdelta.client.render.WeaponRenderPipelines;
import blockdelta.client.screen.DisclaimerAcceptance;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.network.ActionResponsePayload;
import blockdelta.common.network.AnimationStatePayload;
import blockdelta.common.network.WeaponFormPayload;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponFormSelection;
import blockdelta.common.weapon.WeaponRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

public final class BlockDeltaClient implements ClientModInitializer {
  public static final ClientAnimationController animationController;
  private static final blockdelta.client.LowFpsWarningGate inputGate;

  private static boolean shouldHandleWeaponInput() {
    final LocalPlayer player = (Minecraft.getInstance()).player;
    return player != null
        && (isWeaponStack((player).getMainHandItem())
            || isWeaponStack((player).getOffhandItem())
            || (ClientPlayerHooks.medicalAnimationController)
                .isTreatmentActive((double) Util.getMillis() / 1000.0));
  }

  private static boolean isWeaponStack(final ItemStack itemStack) {
    return !(itemStack).isEmpty()
        && "blockdelta"
            .equals(
                (((DefaultedRegistry) BuiltInRegistries.ITEM)
                        .getKey((Object) (itemStack).getItem()))
                    .getNamespace());
  }

  @Override
  public void onInitializeClient() {
    DisclaimerAcceptance.initialize(
        FabricLoader.getInstance().getConfigDir().resolve("blockdelta"));
    ModKeyBindings.register();
    ClientPlayNetworking.registerGlobalReceiver(
        WeaponFormPayload.TYPE,
        (payload, context) ->
            context
                .client()
                .execute(() ->
                    WeaponFormSelection.beginFormChange(
                        payload.form(), payload.pending(), payload.revision())));
    ClientPlayNetworking.registerGlobalReceiver(
        ActionResponsePayload.TYPE,
        (payload, context) ->
            context
                .client()
                .execute(() ->
                    animationController.applyAttackResponse(
                        payload.request(), payload.accepted(), payload.retryAfter())));
    ClientPlayNetworking.registerGlobalReceiver(
        AnimationStatePayload.TYPE,
        (payload, context) ->
            context
                .client()
                .execute(() -> ClientPlayerHooks.receiveAnimationState(payload.state())));
    WeaponRegistry.weapons.forEach(WeaponRenderPipelines::preloadWeaponPipelines);
    ClientRuntimeRegistration.registerRuntimeFlag(BlockDeltaClient::shouldHandleWeaponInput);
    ClientTickEvents.START_CLIENT_TICK.register(client -> {
      animationController.cancelInspect();
      ClientPlayerHooks.tick();
      boolean warning =
          inputGate.update(
              client.getConnection(),
              client.level != null
                  && client.player != null
                  && !MinecraftClientAccess.isScreenOpen(),
              client.player != null
                  && (isWeaponStack(client.player.getMainHandItem())
                      || isWeaponStack(client.player.getOffhandItem())),
              client.getFps(),
              System.nanoTime() / 1.0E9);
      if (warning)
        MinecraftClientAccess.showMessage(Component.translatable("blockdelta.low_fps_warning"));
    });
    ModelLoadingPlugin.register(context ->
        context
            .modifyItemModelAfterBake()
            .register((itemModel, bakeContext) -> {
              if (MedicalItemType.forIdentifier(bakeContext.itemId().toString()) != null)
                return new MedicalItemModel(itemModel);
              WeaponDefinition weapon = WeaponRegistry.findWeapon(bakeContext.itemId().toString());
              if (weapon == null) return itemModel;
              ItemModel.Unbaked sourceModel = bakeContext.sourceModel();
              Identifier baseModel =
                  sourceModel instanceof CuboidItemModelWrapper.Unbaked cuboid
                      ? cuboid.model()
                      : Identifier.fromNamespaceAndPath(
                          "blockdelta", "item/" + weapon.itemIdentifier());
              return WeaponItemModel.bake(
                  weapon, bakeContext.bakingContext(), baseModel, bakeContext.transformation());
            }));
  }

  static {
    animationController = new ClientAnimationController(new MinecraftAnimationEnvironment());
    inputGate = new blockdelta.client.LowFpsWarningGate();
  }
}

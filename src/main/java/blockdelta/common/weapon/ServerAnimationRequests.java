//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.weapon;

import blockdelta.client.animation.CrawlingStateAccess;
import blockdelta.common.network.ActionResponsePayload;
import blockdelta.common.network.AnimationRequestPayload;
import blockdelta.common.network.AnimationStatePayload;
import blockdelta.common.network.CrawlingPayload;
import blockdelta.common.network.PlayerAnimationState;
import blockdelta.common.network.WeaponAttackRequestPayload;
import blockdelta.common.network.WeaponFormPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class ServerAnimationRequests {
  public static boolean sendForm(
      final ServerPlayer serverPlayer, final String form, final int pending, final long revision) {
    if (!ServerPlayNetworking.canSend(
        serverPlayer, (CustomPacketPayload.Type) WeaponFormPayload.TYPE)) {
      return false;
    }
    ServerPlayNetworking.send(
        serverPlayer, (CustomPacketPayload) new WeaponFormPayload(form, pending, revision));
    return true;
  }

  public static boolean supportsAnimationProtocol(final ServerPlayer serverPlayer) {
    return ServerPlayNetworking.canSend(
        serverPlayer, (CustomPacketPayload.Type) AnimationStatePayload.TYPE);
  }

  public static void registerNetworking() {
    PayloadTypeRegistry.serverboundPlay()
        .register(CrawlingPayload.TYPE, CrawlingPayload.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(WeaponAttackRequestPayload.TYPE, WeaponAttackRequestPayload.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(AnimationRequestPayload.TYPE, AnimationRequestPayload.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(ActionResponsePayload.TYPE, ActionResponsePayload.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(WeaponFormPayload.TYPE, WeaponFormPayload.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(AnimationStatePayload.TYPE, AnimationStatePayload.STREAM_CODEC);
    ServerPlayNetworking.registerGlobalReceiver(
        CrawlingPayload.TYPE,
        (payload, context) ->
            context
                .server()
                .execute(() ->
                    ((CrawlingStateAccess) context.player()).setCrawling(payload.crawling())));
    ServerPlayNetworking.registerGlobalReceiver(
        AnimationRequestPayload.TYPE,
        (payload, context) ->
            context
                .server()
                .execute(
                    () -> ServerWeaponHooks.handleAnimationRequest(context.player(), payload)));
    ServerPlayNetworking.registerGlobalReceiver(
        WeaponAttackRequestPayload.TYPE,
        (payload, context) ->
            context
                .server()
                .execute(() -> {
                  ActionAcceptance acceptance =
                      ServerMeleeCombat.requestAttack(
                          context.player(),
                          payload.weapon(),
                          payload.slot(),
                          payload.stage(),
                          payload.request());
                  ServerPlayNetworking.send(
                      context.player(),
                      new ActionResponsePayload(
                          payload.request(),
                          acceptance.accepted(),
                          (float) acceptance.retryAfter()));
                }));
  }

  public static boolean sendAnimationState(
      final ServerPlayer serverPlayer, final PlayerAnimationState state) {
    if (!supportsAnimationProtocol(serverPlayer)) {
      return false;
    }
    ServerPlayNetworking.send(serverPlayer, (CustomPacketPayload) new AnimationStatePayload(state));
    return true;
  }

  private ServerAnimationRequests() {}
}

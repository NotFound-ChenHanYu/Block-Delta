//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AnimationStatePayload(PlayerAnimationState state) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<AnimationStatePayload> TYPE;
  public static final StreamCodec<RegistryFriendlyByteBuf, AnimationStatePayload> STREAM_CODEC;

  public CustomPacketPayload.Type<AnimationStatePayload> type() {
    return AnimationStatePayload.TYPE;
  }

  public PlayerAnimationState state() {
    return this.state;
  }

  private static AnimationStatePayload decode(
      final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
    return new AnimationStatePayload(
        new PlayerAnimationState(
            (registryFriendlyByteBuf).readUUID(),
            (registryFriendlyByteBuf).readUtf(256),
            (registryFriendlyByteBuf).readBoolean(),
            (registryFriendlyByteBuf).readUtf(80),
            (registryFriendlyByteBuf).readUtf(32),
            (registryFriendlyByteBuf).readUtf(32),
            (registryFriendlyByteBuf).readBoolean(),
            (registryFriendlyByteBuf).readVarLong(),
            (registryFriendlyByteBuf).readDouble()));
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:player_animation_state"));
    STREAM_CODEC =
        StreamCodec.ofMember(AnimationStatePayload::encode, AnimationStatePayload::decode);
  }

  private void encode(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
    (registryFriendlyByteBuf).writeUUID((this.state).player());
    (registryFriendlyByteBuf).writeUtf((this.state).dimension(), 256);
    (registryFriendlyByteBuf).writeBoolean((this.state).enabled());
    (registryFriendlyByteBuf).writeUtf((this.state).weapon(), 80);
    (registryFriendlyByteBuf).writeUtf((this.state).form(), 32);
    (registryFriendlyByteBuf).writeUtf((this.state).clip(), 32);
    (registryFriendlyByteBuf).writeBoolean((this.state).offhand());
    (registryFriendlyByteBuf).writeVarLong((this.state).revision());
    (registryFriendlyByteBuf).writeDouble((this.state).elapsed());
  }
}

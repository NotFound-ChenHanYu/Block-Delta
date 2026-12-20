//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AnimationRequestPayload(
    boolean enabled, String weapon, boolean offhand, String clip, long request)
    implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<AnimationRequestPayload> TYPE;
  public static final StreamCodec<RegistryFriendlyByteBuf, AnimationRequestPayload> STREAM_CODEC;

  public boolean enabled() {
    return this.enabled;
  }

  private void encode(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
    (registryFriendlyByteBuf).writeBoolean(this.enabled);
    (registryFriendlyByteBuf).writeUtf(this.weapon, 80);
    (registryFriendlyByteBuf).writeBoolean(this.offhand);
    (registryFriendlyByteBuf).writeUtf(this.clip, 32);
    (registryFriendlyByteBuf).writeVarLong(this.request);
  }

  public long request() {
    return this.request;
  }

  public boolean offhand() {
    return this.offhand;
  }

  public CustomPacketPayload.Type<AnimationRequestPayload> type() {
    return AnimationRequestPayload.TYPE;
  }

  public String clip() {
    return this.clip;
  }

  public String weapon() {
    return this.weapon;
  }

  private static AnimationRequestPayload decode(
      final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
    return new AnimationRequestPayload(
        (registryFriendlyByteBuf).readBoolean(),
        (registryFriendlyByteBuf).readUtf(80),
        (registryFriendlyByteBuf).readBoolean(),
        (registryFriendlyByteBuf).readUtf(32),
        (registryFriendlyByteBuf).readVarLong());
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:player_animation"));
    STREAM_CODEC =
        StreamCodec.ofMember(AnimationRequestPayload::encode, AnimationRequestPayload::decode);
  }
}

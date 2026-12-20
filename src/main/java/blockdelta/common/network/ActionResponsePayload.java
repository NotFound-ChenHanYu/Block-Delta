//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ActionResponsePayload(long request, boolean accepted, float retryAfter)
    implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<ActionResponsePayload> TYPE;
  public static final StreamCodec<RegistryFriendlyByteBuf, ActionResponsePayload> STREAM_CODEC;

  public long request() {
    return this.request;
  }

  public float retryAfter() {
    return this.retryAfter;
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:attack_result"));
    STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.VAR_LONG,
            ActionResponsePayload::request,
            ByteBufCodecs.BOOL,
            ActionResponsePayload::accepted,
            ByteBufCodecs.FLOAT,
            ActionResponsePayload::retryAfter,
            ActionResponsePayload::new);
  }

  public CustomPacketPayload.Type<ActionResponsePayload> type() {
    return ActionResponsePayload.TYPE;
  }

  public boolean accepted() {
    return this.accepted;
  }
}

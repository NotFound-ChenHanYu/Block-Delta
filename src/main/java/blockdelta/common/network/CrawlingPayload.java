//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CrawlingPayload(boolean crawling) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<CrawlingPayload> TYPE;
  public static final StreamCodec<RegistryFriendlyByteBuf, CrawlingPayload> STREAM_CODEC;

  public boolean crawling() {
    return this.crawling;
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:crawl"));
    STREAM_CODEC =
        StreamCodec.ofMember(
            ((crawlingPayload, registryFriendlyByteBuf) ->
                ((RegistryFriendlyByteBuf) registryFriendlyByteBuf)
                    .writeBoolean(((CrawlingPayload) crawlingPayload).crawling())),
            (registryFriendlyByteBuf ->
                new CrawlingPayload(
                    ((RegistryFriendlyByteBuf) registryFriendlyByteBuf).readBoolean())));
  }

  public CustomPacketPayload.Type<CrawlingPayload> type() {
    return CrawlingPayload.TYPE;
  }
}

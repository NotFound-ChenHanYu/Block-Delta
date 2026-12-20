//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WeaponFormPayload(String form, int pending, long revision)
    implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<WeaponFormPayload> TYPE;
  public static final StreamCodec<RegistryFriendlyByteBuf, WeaponFormPayload> STREAM_CODEC;

  public String form() {
    return this.form;
  }

  public long revision() {
    return this.revision;
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:weapon_form"));
    STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.stringUtf8(16),
            WeaponFormPayload::form,
            ByteBufCodecs.VAR_INT,
            WeaponFormPayload::pending,
            ByteBufCodecs.VAR_LONG,
            WeaponFormPayload::revision,
            WeaponFormPayload::new);
  }

  public CustomPacketPayload.Type<WeaponFormPayload> type() {
    return WeaponFormPayload.TYPE;
  }

  public int pending() {
    return this.pending;
  }
}

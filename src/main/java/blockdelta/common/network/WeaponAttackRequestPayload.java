//
// Decompiled by Procyon v0.6.0
//

package blockdelta.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WeaponAttackRequestPayload(String weapon, int slot, int stage, long request)
    implements CustomPacketPayload {
  public static final StreamCodec<RegistryFriendlyByteBuf, WeaponAttackRequestPayload> STREAM_CODEC;
  public static final CustomPacketPayload.Type<WeaponAttackRequestPayload> TYPE;

  public int stage() {
    return this.stage;
  }

  public CustomPacketPayload.Type<WeaponAttackRequestPayload> type() {
    return WeaponAttackRequestPayload.TYPE;
  }

  public String weapon() {
    return this.weapon;
  }

  static {
    TYPE = new CustomPacketPayload.Type(Identifier.parse("blockdelta:attack"));
    STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.stringUtf8(80),
            WeaponAttackRequestPayload::weapon,
            ByteBufCodecs.VAR_INT,
            WeaponAttackRequestPayload::slot,
            ByteBufCodecs.VAR_INT,
            WeaponAttackRequestPayload::stage,
            ByteBufCodecs.VAR_LONG,
            WeaponAttackRequestPayload::request,
            WeaponAttackRequestPayload::new);
  }

  public int slot() {
    return this.slot;
  }

  public long request() {
    return this.request;
  }
}

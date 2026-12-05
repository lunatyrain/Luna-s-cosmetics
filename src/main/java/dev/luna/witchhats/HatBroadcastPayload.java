package dev.luna.witchhats;

import java.util.UUID;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: "this player is wearing this hat". */
public record HatBroadcastPayload(UUID player, String data) implements CustomPacketPayload {
    public static final Type<HatBroadcastPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("witchhats", "broadcast"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HatBroadcastPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, HatBroadcastPayload::player,
            ByteBufCodecs.stringUtf8(HatWire.MAX_LENGTH), HatBroadcastPayload::data,
            HatBroadcastPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

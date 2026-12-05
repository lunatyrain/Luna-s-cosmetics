package dev.luna.witchhats;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: "this is my hat now". */
public record HatUpdatePayload(String data) implements CustomPacketPayload {
    public static final Type<HatUpdatePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("witchhats", "update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HatUpdatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(HatWire.MAX_LENGTH), HatUpdatePayload::data,
            HatUpdatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.betterskipp.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RefreshTradesPayload(int syncId) implements CustomPacketPayload {
    public static final Type<RefreshTradesPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("betterskipp", "refresh_trades"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, RefreshTradesPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, RefreshTradesPayload::syncId, RefreshTradesPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
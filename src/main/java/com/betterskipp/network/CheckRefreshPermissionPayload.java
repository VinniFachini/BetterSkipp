package com.betterskipp.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CheckRefreshPermissionPayload(int syncId) implements CustomPacketPayload {
    public static final Type<CheckRefreshPermissionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("betterskipp", "check_refresh_permission"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, CheckRefreshPermissionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, CheckRefreshPermissionPayload::syncId, CheckRefreshPermissionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
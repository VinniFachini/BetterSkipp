package com.betterskipp.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RefreshPermissionResponsePayload(boolean canRefresh) implements CustomPacketPayload {
    public static final Type<RefreshPermissionResponsePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("betterskipp", "refresh_permission_response"));

    public static final StreamCodec<io.netty.buffer.ByteBuf, RefreshPermissionResponsePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, RefreshPermissionResponsePayload::canRefresh, RefreshPermissionResponsePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
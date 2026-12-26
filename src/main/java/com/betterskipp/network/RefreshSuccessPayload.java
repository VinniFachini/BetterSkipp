package com.betterskipp.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.trading.MerchantOffers;

public record RefreshSuccessPayload(MerchantOffers offers) implements CustomPacketPayload {
    public static final Type<RefreshSuccessPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("betterskipp", "refresh_success"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RefreshSuccessPayload> CODEC =
            StreamCodec.composite(MerchantOffers.STREAM_CODEC, RefreshSuccessPayload::offers, RefreshSuccessPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
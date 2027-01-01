package com.example.slide;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SlidePayload(int entityId, boolean sliding) implements CustomPacketPayload {
    public static final Type<SlidePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("tacticalslide", "slide"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SlidePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SlidePayload::entityId,
            ByteBufCodecs.BOOL, SlidePayload::sliding,
            SlidePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

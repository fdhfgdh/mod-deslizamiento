package com.example.slide;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class SlideMod implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(SlidePayload.TYPE, SlidePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SlidePayload.TYPE, SlidePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SlidePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            Slider slider = (Slider) player;
            if (payload.sliding()) {
                if (!slider.slide$canStart()) return;
                slider.slide$start();
            } else {
                slider.slide$stop();
            }
            // Avisar a los demas jugadores (se usa el id real, no el recibido)
            SlidePayload aviso = new SlidePayload(player.getId(), payload.sliding());
            for (ServerPlayer otro : PlayerLookup.tracking(player)) {
                if (otro != player) ServerPlayNetworking.send(otro, aviso);
            }
        });
    }
}

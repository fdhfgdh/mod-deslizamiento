package com.example.slide.client;

import com.example.slide.SlidePayload;
import com.example.slide.Slider;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class SlideClient implements ClientModInitializer {
    private static final double VEL_INICIAL = 0.65; // bloques por tick
    private static final double VEL_FINAL = 0.20;

    private static KeyMapping tecla;
    private static boolean teclaAntes;
    private static boolean saltoAntes;
    private static Vec3 direccion = Vec3.ZERO;

    @Override
    public void onInitializeClient() {
        tecla = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.tacticalslide.slide", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C, "category.tacticalslide"));

        ClientTickEvents.START_CLIENT_TICK.register(SlideClient::tick);

        ClientPlayNetworking.registerGlobalReceiver(SlidePayload.TYPE, (payload, context) -> {
            if (context.client().level == null) return;
            Entity e = context.client().level.getEntity(payload.entityId());
            if (e instanceof Slider slider) {
                if (payload.sliding()) slider.slide$start();
                else slider.slide$stop();
            }
        });
    }

    private static boolean teclaPulsada(Minecraft mc) {
        // C tambien la usa Minecraft ("guardar barra"), por eso se lee el teclado directo.
        boolean click = false;
        while (tecla.consumeClick()) click = true;
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(tecla);
        if (key.getType() != InputConstants.Type.KEYSYM || key.getValue() < 0) return click;
        boolean ahora = mc.screen == null
                && InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue());
        boolean nueva = ahora && !teclaAntes;
        teclaAntes = ahora;
        return nueva;
    }

    private static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) return;
        Slider slider = (Slider) player;

        boolean pulsada = teclaPulsada(mc);
        boolean salto = mc.options.keyJump.isDown();
        boolean saltoNuevo = salto && !saltoAntes;
        saltoAntes = salto;

        if (pulsada && slider.slide$canStart() && player.isSprinting() && player.onGround()) {
            Vec3 v = player.getDeltaMovement().multiply(1, 0, 1);
            direccion = v.lengthSqr() > 0.01
                    ? v.normalize()
                    : Vec3.directionFromRotation(0, player.getYRot());
            slider.slide$start();
            ClientPlayNetworking.send(new SlidePayload(player.getId(), true));
        }

        int ticks = slider.slide$ticks();
        if (ticks <= 0) return;

        // Cancelar al saltar (conserva el impulso), chocar o entrar al agua
        if (saltoNuevo || player.horizontalCollision || player.isInWater() || player.isPassenger()) {
            slider.slide$stop();
            ClientPlayNetworking.send(new SlidePayload(player.getId(), false));
            return;
        }

        double t = (double) ticks / Slider.DURACION; // 1 -> 0
        double vel = VEL_FINAL + (VEL_INICIAL - VEL_FINAL) * t;
        player.setDeltaMovement(direccion.x * vel, player.getDeltaMovement().y, direccion.z * vel);
        player.yBodyRot = (float) Math.toDegrees(Math.atan2(-direccion.x, direccion.z));
    }
}

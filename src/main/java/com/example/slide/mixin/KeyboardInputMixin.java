package com.example.slide.mixin;

import com.example.slide.Slider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bloquea WASD y agacharse durante el deslizamiento. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void slide$lockInput(boolean slow, float factor, CallbackInfo ci) {
        Slider slider = (Slider) Minecraft.getInstance().player;
        if (slider != null && slider.slide$ticks() > 0) {
            forwardImpulse = 0;
            leftImpulse = 0;
            shiftKeyDown = false;
        }
    }
}

package com.example.slide.mixin;

import com.example.slide.Slider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Inclina el cuerpo hacia atras y lo baja hasta el suelo. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("TAIL"))
    private void slide$lean(AbstractClientPlayer player, PoseStack pose, float bob, float bodyYaw,
                            float partialTick, float scale, CallbackInfo ci) {
        float s = ((Slider) player).slide$amount(partialTick);
        if (s <= 0) return;
        pose.translate(0, -0.5f * s, 0);
        pose.translate(0, 0.75f, 0);
        pose.mulPose(Axis.XP.rotationDegrees(38f * s));
        pose.translate(0, -0.75f, 0);
    }
}

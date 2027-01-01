package com.example.slide.mixin;

import com.example.slide.Slider;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements Slider {
    @Unique private int slideTicks;
    @Unique private int slideCooldown;
    @Unique private float slideAmount;
    @Unique private float slideAmountOld;

    @Override public int slide$ticks() { return slideTicks; }

    @Override
    public boolean slide$canStart() {
        Player p = (Player) (Object) this;
        return slideTicks == 0 && slideCooldown == 0 && !p.isSpectator() && !p.isPassenger()
                && !p.isInWater() && !p.isFallFlying() && !p.getAbilities().flying && !p.onClimbable();
    }

    @Override
    public void slide$start() {
        slideTicks = DURACION;
        ((Player) (Object) this).refreshDimensions();
    }

    @Override
    public void slide$stop() {
        if (slideTicks == 0) return;
        slideTicks = 0;
        slideCooldown = ESPERA;
        ((Player) (Object) this).refreshDimensions();
    }

    @Override
    public float slide$amount(float partialTick) {
        return slideAmountOld + (slideAmount - slideAmountOld) * partialTick;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void slide$tick(CallbackInfo ci) {
        if (slideTicks > 1) slideTicks--;
        else if (slideTicks == 1) slide$stop();
        else if (slideCooldown > 0) slideCooldown--;

        slideAmountOld = slideAmount;
        slideAmount = slideTicks > 0
                ? Math.min(1f, slideAmount + 0.34f)
                : Math.max(0f, slideAmount - 0.25f);
    }

    // Hitbox baja (1 bloque) y camara baja mientras se desliza
    @Inject(method = "getDefaultDimensions", at = @At("HEAD"), cancellable = true)
    private void slide$dimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        if (slideTicks > 0) {
            cir.setReturnValue(EntityDimensions.scalable(0.6f, 1.0f).withEyeHeight(0.8f));
        }
    }
}

package com.example.slide.mixin;

import com.example.slide.Slider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pose: piernas al frente (una flexionada) y una mano atras. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> extends HumanoidModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;
    @Shadow @Final public ModelPart leftPants;
    @Shadow @Final public ModelPart rightPants;

    private PlayerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void slide$pose(T entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        if (!(entity instanceof Slider slider)) return;
        float s = slider.slide$amount(Mth.frac(c));
        if (s <= 0) return;

        slide$set(rightLeg, s, -0.85f, 0.10f, 0.05f);
        slide$set(leftLeg, s, -0.45f, -0.25f, -0.10f);
        slide$set(rightArm, s, -0.70f, 0.10f, 0.30f);
        slide$set(leftArm, s, 0.45f, 0.00f, -0.55f);
        head.xRot += 0.65f * s; // mirar al frente aunque el torso se incline

        hat.copyFrom(head);
        leftPants.copyFrom(leftLeg);
        rightPants.copyFrom(rightLeg);
        leftSleeve.copyFrom(leftArm);
        rightSleeve.copyFrom(rightArm);
    }

    private static void slide$set(ModelPart part, float s, float x, float y, float z) {
        part.xRot = Mth.lerp(s, part.xRot, x);
        part.yRot = Mth.lerp(s, part.yRot, y);
        part.zRot = Mth.lerp(s, part.zRot, z);
    }
}

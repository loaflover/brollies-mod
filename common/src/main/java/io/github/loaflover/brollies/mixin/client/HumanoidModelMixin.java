package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.SeatEntityBase;
import io.github.loaflover.brollies.Shelter;
import io.github.loaflover.brollies.client.LyingHead;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds the umbrella arm steady and out in front, instead of swinging it by the side. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public float swimAmount;
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;

    /** One model draws everybody, and the game never puts this part back. */
    @Unique
    private boolean brollies$lifted;

    /** Whoever lies on a beach towel is a passenger, but does not sit. */
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void brollies$lie(T entity, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        if (brollies$lifted) head.z = 0;
        brollies$lifted = false;
        if (SeatEntityBase.lies(entity) != null) ((HumanoidModel<?>) (Object) this).riding = false;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void brollies$restHead(T entity, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        if (SeatEntityBase.lies(entity) == null) return;
        float shown = LyingHead.yaw(yaw);
        head.yRot = shown * Mth.DEG_TO_RAD;
        head.xRot = LyingHead.pitch(pitch) * Mth.DEG_TO_RAD;
        head.z = -LyingHead.lift(shown);
        hat.copyFrom(head);
        brollies$lifted = true;
    }

    @Inject(method = "poseRightArm", at = @At("TAIL"))
    private void brollies$rightArm(T entity, CallbackInfo ci) {
        brollies$raise(entity, rightArm, HumanoidArm.RIGHT);
    }

    @Inject(method = "poseLeftArm", at = @At("TAIL"))
    private void brollies$leftArm(T entity, CallbackInfo ci) {
        brollies$raise(entity, leftArm, HumanoidArm.LEFT);
    }

    @Unique
    private void brollies$raise(T entity, ModelPart arm, HumanoidArm side) {
        InteractionHand hand = entity.getMainArm() == side ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (swimAmount > 0 || entity.isFallFlying() || !Shelter.isOpen(entity, hand)) return;
        arm.xRot = -1.4F; // the same angle zombies hold their arms at, so one item pose suits both
        arm.yRot = side == HumanoidArm.RIGHT ? -0.15F : 0.15F;
    }
}

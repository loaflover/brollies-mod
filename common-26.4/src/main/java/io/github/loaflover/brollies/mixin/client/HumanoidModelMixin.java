package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.UmbrellaItemBase;
import io.github.loaflover.brollies.client.Dressed;
import io.github.loaflover.brollies.client.LyingHead;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds the umbrella arm steady and out in front, instead of swinging it by the side. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin<T extends HumanoidRenderState> {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart head;

    /** On a beach towel. The turned head comes up a little, and lies on its edge. */
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void brollies$restHead(T state, CallbackInfo ci) {
        if (((Dressed) state).brollies$lies()) head.z -= LyingHead.lift(state.yRot);
    }

    @Inject(method = "poseRightArm", at = @At("TAIL"))
    private void brollies$rightArm(T entity, CallbackInfo ci) {
        brollies$raise(entity, entity.rightHandItemStack, rightArm, -0.15F);
    }

    @Inject(method = "poseLeftArm", at = @At("TAIL"))
    private void brollies$leftArm(T entity, CallbackInfo ci) {
        brollies$raise(entity, entity.leftHandItemStack, leftArm, 0.15F);
    }

    @Unique
    private void brollies$raise(T entity, ItemStack held, ModelPart arm, float outwards) {
        if (entity.swimAmount > 0 || entity.isFallFlying || !UmbrellaItemBase.isOpen(held)) return;
        arm.xRot = -1.4F; // the same angle zombies hold their arms at, so one item pose suits both
        arm.yRot = outwards;
    }
}

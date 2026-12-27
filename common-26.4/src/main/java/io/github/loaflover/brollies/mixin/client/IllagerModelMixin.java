package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.UmbrellaItemBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds the umbrella up while the other arm fights. HumanoidModelMixin does it for most others. */
@Mixin(IllagerModel.class)
abstract class IllagerModelMixin {
    @Shadow @Final private ModelPart rightArm;
    @Shadow @Final private ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/IllagerRenderState;)V", at = @At("TAIL"))
    private void brollies$raise(IllagerRenderState illager, CallbackInfo ci) {
        boolean right = illager.mainArm == HumanoidArm.LEFT;
        if (!((right ? illager.rightHandItemStack : illager.leftHandItemStack).getItem() instanceof UmbrellaItemBase)) return;
        ModelPart arm = right ? rightArm : leftArm;
        arm.xRot = -1.4F;
        arm.yRot = right ? -0.15F : 0.15F;
        arm.zRot = 0;
    }
}

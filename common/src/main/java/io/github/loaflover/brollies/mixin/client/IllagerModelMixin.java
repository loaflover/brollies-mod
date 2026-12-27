package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractIllager;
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

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/monster/AbstractIllager;FFFFF)V", at = @At("TAIL"))
    private void brollies$raise(AbstractIllager illager, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        if (!Shelter.isUmbrella(illager, InteractionHand.OFF_HAND)) return;
        boolean right = illager.getMainArm() == HumanoidArm.LEFT;
        ModelPart arm = right ? rightArm : leftArm;
        arm.xRot = -1.4F;
        arm.yRot = right ? -0.15F : 0.15F;
        arm.zRot = 0;
    }
}

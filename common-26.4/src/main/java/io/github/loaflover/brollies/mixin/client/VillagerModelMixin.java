package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.RainyVillager;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lowers a villager in a deck chair onto the seat, bends the legs, and folds the robe over them. The game undoes it by itself. */
@Mixin(VillagerModel.class)
abstract class VillagerModelMixin extends EntityModel<VillagerRenderState> {
    @Shadow @Final private ModelPart rightLeg;
    @Shadow @Final private ModelPart leftLeg;

    private VillagerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V", at = @At("TAIL"))
    private void brollies$sit(VillagerRenderState state, CallbackInfo ci) {
        if (!((RainyVillager) state).brollies$sits()) return;
        root.y += 10;
        root.getChild("body").getChild("jacket").yScale = 0.66F;
        rightLeg.xRot = leftLeg.xRot = -1.45F;
        rightLeg.yRot = 0.15F;
        leftLeg.yRot = -0.15F;
    }
}

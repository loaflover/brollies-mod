package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.Relax;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bends the legs of a villager in a deck chair, and folds the robe over them. */
@Mixin(VillagerModel.class)
abstract class VillagerModelMixin {
    @Shadow @Final private ModelPart root;
    @Shadow @Final private ModelPart rightLeg;
    @Shadow @Final private ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", at = @At("TAIL"))
    private void brollies$sit(Entity entity, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        ModelPart robe = root.getChild("body").getChild("jacket");
        boolean sits = entity instanceof Villager villager && Relax.sits(villager) != null;
        robe.yScale = sits ? 0.66F : 1;
        if (!sits) return;
        rightLeg.xRot = leftLeg.xRot = -1.45F;
        rightLeg.yRot = 0.15F;
        leftLeg.yRot = -0.15F;
    }
}

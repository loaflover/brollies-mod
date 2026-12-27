//#if old: the new versions have a file of their own
package io.github.loaflover.brollies.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.RainOutfit;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The raincoat reaches down over the legs, and the hat is drawn by CustomHeadLayer. */
@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin<T extends LivingEntity, A extends HumanoidModel<T>> {
    @Unique private boolean brollies$coat;
    @Unique private boolean brollies$hat;

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            at = @At("HEAD"), require = 0)
    private void brollies$look(PoseStack pose, MultiBufferSource buffers, int light, T entity, float walk, float speed, float part, float age, float yaw, float pitch, CallbackInfo info) {
        brollies$coat = RainOutfit.Piece.COAT.isWornBy(entity);
        brollies$hat = RainOutfit.Piece.HAT.isWornBy(entity);
    }

    @Inject(method = "setPartVisibility", at = @At("TAIL"), require = 0)
    private void brollies$show(A model, EquipmentSlot slot, CallbackInfo info) {
        if (slot == EquipmentSlot.CHEST && brollies$coat) model.rightLeg.visible = model.leftLeg.visible = true;
        if (slot == EquipmentSlot.HEAD && brollies$hat) model.setAllVisible(false);
    }
}
//#endif

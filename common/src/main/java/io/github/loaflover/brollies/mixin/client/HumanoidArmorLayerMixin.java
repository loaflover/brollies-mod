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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The raincoat reaches down over the legs, and the hat is drawn by CustomHeadLayer. */
@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin<T extends LivingEntity, A extends HumanoidModel<T>> {
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void brollies$noHelmet(PoseStack pose, MultiBufferSource buffers, T entity, EquipmentSlot slot, int light, A model, CallbackInfo info) {
        if (slot == EquipmentSlot.HEAD && RainOutfit.Piece.HAT.isWornBy(entity)) info.cancel();
    }

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
            require = 0, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void brollies$longCoat(PoseStack pose, MultiBufferSource buffers, T entity, EquipmentSlot slot, int light, A model, CallbackInfo info) {
        if (slot == EquipmentSlot.CHEST && RainOutfit.Piece.COAT.isWornBy(entity)) model.rightLeg.visible = model.leftLeg.visible = true;
    }
}
//#endif

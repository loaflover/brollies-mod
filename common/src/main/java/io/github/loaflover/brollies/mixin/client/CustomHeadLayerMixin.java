//#if old: from 26.1 on the item itself says that it has no picture as armour, and this file is left out there
package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.RainOutfit;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A helmet is never drawn as an item on the head. The rain hat is, because of its wide brim. */
@Mixin(CustomHeadLayer.class)
abstract class CustomHeadLayerMixin {
    @Redirect(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
            require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getEquipmentSlot()Lnet/minecraft/world/entity/EquipmentSlot;"))
    private EquipmentSlot brollies$drawHat(ArmorItem item) {
        return item == RainOutfit.Piece.HAT.item() ? EquipmentSlot.MAINHAND : item.getEquipmentSlot();
    }
}
//#endif

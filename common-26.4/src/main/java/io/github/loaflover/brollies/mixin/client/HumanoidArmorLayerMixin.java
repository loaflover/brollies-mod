package io.github.loaflover.brollies.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.RainOutfit;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The raincoat reaches down over the legs. A chestplate of the game has no legs, so they are drawn with the shape of boots. */
@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, A extends HumanoidModel<S>> {
    @Shadow @Final private EquipmentLayerRenderer equipmentRenderer;

    @Shadow
    private A getArmorModel(S state, EquipmentSlot slot) {
        throw new AssertionError();
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At("HEAD"), require = 0)
    private void brollies$longCoat(PoseStack pose, SubmitNodeCollector out, int light, S state, float yaw, float pitch, CallbackInfo info) {
        if (state.isBaby || !state.chestEquipment.is(RainOutfit.Piece.COAT.item())) return;
        equipmentRenderer.renderLayers(EquipmentClientInfo.LayerType.HUMANOID, ResourceKey.create(EquipmentAssets.ROOT_ID, Brollies.id(RainOutfit.Piece.COAT.id)),
                getArmorModel(state, EquipmentSlot.FEET), state, state.chestEquipment, pose, out, light, state.outlineColor);
    }
}

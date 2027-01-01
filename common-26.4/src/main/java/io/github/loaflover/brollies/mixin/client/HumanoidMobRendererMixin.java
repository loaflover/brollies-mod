package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.SeatEntityBase;
import io.github.loaflover.brollies.client.Dressed;
import io.github.loaflover.brollies.client.LyingHead;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever lies on a beach towel is a passenger, but does not sit. */
@Mixin(HumanoidMobRenderer.class)
abstract class HumanoidMobRendererMixin {
    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void brollies$lie(LivingEntity entity, HumanoidRenderState state, float partialTick, ItemModelResolver items, CallbackInfo info) {
        boolean lies = SeatEntityBase.lies(entity) != null;
        if (lies) {
            state.isPassenger = false;
            state.yRot = LyingHead.yaw(state.yRot);
            state.xRot = LyingHead.pitch(state.xRot);
        }
        ((Dressed) state).brollies$lie(lies);
    }
}

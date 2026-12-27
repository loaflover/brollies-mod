package io.github.loaflover.brollies.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Relax;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lowers a villager in a deck chair onto the seat, with everything that is drawn on them. */
@Mixin(VillagerRenderer.class)
abstract class VillagerRendererMixin {
    @Inject(method = "scale(Lnet/minecraft/world/entity/npc/Villager;Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("TAIL"))
    private void brollies$sit(Villager villager, PoseStack pose, float partialTick, CallbackInfo ci) {
        if (Relax.sits(villager) == null) return;
        pose.translate(0, 10 / 16F, 0);
    }
}

package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.Relax;
import io.github.loaflover.brollies.client.RainyVillager;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerRenderer.class)
abstract class VillagerRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/villager/Villager;Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V", at = @At("TAIL"))
    private void brollies$umbrella(Villager villager, VillagerRenderState state, float partialTick, CallbackInfo info) {
        ((RainyVillager) state).brollies$look(villager);
        ((RainyVillager) state).brollies$sit(Relax.sits(villager) != null);
    }
}

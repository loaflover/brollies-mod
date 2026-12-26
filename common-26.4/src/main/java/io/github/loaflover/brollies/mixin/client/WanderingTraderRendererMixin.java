package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.RainyVillager;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTraderRenderer.class)
abstract class WanderingTraderRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/npc/wanderingtrader/WanderingTrader;Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;F)V", at = @At("TAIL"))
    private void brollies$umbrella(WanderingTrader villager, VillagerRenderState state, float partialTick, CallbackInfo info) {
        ((RainyVillager) state).brollies$look(villager);
    }
}

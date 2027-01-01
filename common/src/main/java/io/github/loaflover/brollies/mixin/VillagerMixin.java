package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Brellasmith;
import io.github.loaflover.brollies.Goals;
import io.github.loaflover.brollies.Relax;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
abstract class VillagerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void brollies$face(CallbackInfo ci) {
        Relax.face((Villager) (Object) this);
    }

    @Inject(method = "rewardTradeXp", at = @At("HEAD"))
    private void brollies$traded(MerchantOffer offer, CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        Goals.traded(self.getTradingPlayer(), Brellasmith.is(self));
    }
}

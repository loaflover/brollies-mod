package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Relax;
import net.minecraft.world.entity.npc.Villager;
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
}

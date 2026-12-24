package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Shelter;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
abstract class MobMixin {
    @Inject(method = "isSunBurnTick", at = @At("RETURN"), cancellable = true)
    private void brollies$shade(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && Shelter.blockSun((Mob) (Object) this)) cir.setReturnValue(false);
    }
}

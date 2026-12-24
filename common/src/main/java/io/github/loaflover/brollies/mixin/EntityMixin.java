package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Shelter;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class EntityMixin {
    /** Every "is this entity wet from rain" check in the game ends up here. */
    @Inject(method = "isInRain", at = @At("RETURN"), cancellable = true)
    private void brollies$keepDry(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && Shelter.isSheltered((Entity) (Object) this)) cir.setReturnValue(false);
    }
}

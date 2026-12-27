package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.SeatEntityBase;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void brollies$tick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide && self.isAlive()) Shelter.tick(self);
    }

    /** On a beach towel. The game asks this to draw somebody who lies down. */
    @Inject(method = "getBedOrientation", at = @At("HEAD"), cancellable = true)
    private void brollies$lie(CallbackInfoReturnable<Direction> info) {
        Direction head = SeatEntityBase.lies((LivingEntity) (Object) this);
        if (head != null) info.setReturnValue(head);
    }
}

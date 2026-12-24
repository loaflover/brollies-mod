package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Lightning;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "findLightningTargetAround", at = @At("RETURN"), cancellable = true)
    private void brollies$attract(BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        BlockPos target = Lightning.redirect((ServerLevel) (Object) this, cir.getReturnValue());
        if (target != null) cir.setReturnValue(target);
    }
}

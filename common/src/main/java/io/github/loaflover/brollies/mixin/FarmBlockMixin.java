package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.RainOutfit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Rubber boots do not trample fields. The fall itself still counts. */
@Mixin(FarmBlock.class)
abstract class FarmBlockMixin {
    @Inject(method = "fallOn", at = @At("HEAD"), cancellable = true)
    private void brollies$spare(Level level, BlockState state, BlockPos pos, Entity entity, float distance, CallbackInfo info) {
        if (!RainOutfit.spares(entity)) return;
        entity.causeFallDamage(distance, 1, level.damageSources().fall());
        info.cancel();
    }
}

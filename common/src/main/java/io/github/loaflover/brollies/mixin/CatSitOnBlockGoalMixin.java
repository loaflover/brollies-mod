package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.SeekShelterGoal;
import io.github.loaflover.brollies.Switch;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A chest out in the rain is no place for a cat. */
@Mixin(CatSitOnBlockGoal.class)
abstract class CatSitOnBlockGoalMixin {
    @Inject(method = "isValidTarget", at = @At("RETURN"), cancellable = true)
    private void brollies$notInTheRain(LevelReader reader, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValue() && reader instanceof Level level && Switch.PETS_SHELTER.isOn(level) && SeekShelterGoal.isWet(level, pos.above())) info.setReturnValue(false);
    }
}

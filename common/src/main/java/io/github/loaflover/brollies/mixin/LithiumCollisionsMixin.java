package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.MushroomParasolBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lithium and Radium replace the check that BlockCollisionsMixin changes with their own copy, so this changes
 * that copy too. It does nothing when neither is installed. The package name depends on their version.
 */
@Pseudo
@Mixin(targets = {
        "me.jellysquid.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeper",
        "net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeper"}, remap = false)
abstract class LithiumCollisionsMixin {
    /** edges: how many sides of the searched area this block is on. Two means diagonally beside it. */
    @Inject(method = "canInteractWithBlock", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void brollies$capCorners(BlockState state, int edges, CallbackInfoReturnable<Boolean> cir) {
        if (edges == 2 && state.getBlock() instanceof MushroomParasolBlock) cir.setReturnValue(true);
    }
}

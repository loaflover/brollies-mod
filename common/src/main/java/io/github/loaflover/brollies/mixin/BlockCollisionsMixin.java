package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.MushroomParasolBlock;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A block that is wider than one block is only felt straight beside it, never diagonally, unless it is a moving piston.
 * This adds the giant mushroom, so nobody falls through the corners of its cap. If another mod already changed
 * the same check, only the corners are lost.
 */
@Mixin(value = BlockCollisions.class, priority = 900)
abstract class BlockCollisionsMixin {
    @Redirect(method = "computeNext", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean brollies$capCorners(BlockState state, Block movingPiston) {
        return state.is(movingPiston) || state.getBlock() instanceof MushroomParasolBlock;
    }
}

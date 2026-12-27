package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** A block to sit or lie on. */
public interface Seat {
    /** Where somebody on it looks. Lying down, that is towards the feet. */
    Direction view(BlockState state);

    boolean lying();

    /** The block that holds the seat, for things that take up more than one. */
    default BlockPos seat(BlockState state, BlockPos pos) {
        return pos;
    }

    /** How high above the block's floor the game puts the rider, and how far from its middle, against the view. */
    double height();

    double back();
}

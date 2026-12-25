package io.github.loaflover.brollies;

import net.minecraft.world.level.block.state.BlockState;

/** A block that keeps rain and sun off what is below it. */
public interface Canopy {
    /** Whether it covers the column this many blocks east (dx) and south (dz) of its own. Never more than one away. */
    boolean covers(BlockState state, int dx, int dz);
}

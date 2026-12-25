package io.github.loaflover.brollies;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A block that keeps rain and sun off what is below it. */
public interface Canopy {
    /** Whether it covers the column this many blocks east (dx) and south (dz) of its own. Never more than one away. */
    boolean covers(BlockState state, int dx, int dz);

    /** A random spot on its edge, where the rain runs off. Measured from the block's low corner. Null when closed. */
    Vec3 edge(BlockState state, RandomSource random);

    /** A random spot on the edge of a square around the middle of the block. */
    static Vec3 around(RandomSource random, double radius, double height) {
        double along = radius * (2 * random.nextDouble() - 1);
        double across = random.nextBoolean() ? radius : -radius;
        return random.nextBoolean() ? new Vec3(0.5 + along, height, 0.5 + across) : new Vec3(0.5 + across, height, 0.5 + along);
    }
}

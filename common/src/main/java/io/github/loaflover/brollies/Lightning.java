package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class Lightning {
    private static final double RANGE = 64;

    private Lightning() {}

    /** Where a natural strike aimed at this spot should land instead, or null to leave it alone. */
    public static BlockPos redirect(ServerLevel level, BlockPos target) {
        BlockState hit = level.getBlockState(target.below());
        if (!Config.lightning || hit.is(Blocks.LIGHTNING_ROD) || hit.is(Content.lightningParasol)) return null;
        AABB area = new AABB(target.getX() - RANGE, level.getMinBuildHeight(), target.getZ() - RANGE,
                target.getX() + RANGE, level.getMaxBuildHeight(), target.getZ() + RANGE);
        BlockPos best = null;
        double bestDistance = RANGE * RANGE;
        for (LivingEntity holder : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && !e.isSpectator() && Shelter.isHolding(e, UmbrellaKind.COPPER))) {
            BlockPos pos = holder.blockPosition();
            double dx = pos.getX() - target.getX();
            double dz = pos.getZ() - target.getZ();
            double distance = dx * dx + dz * dz;
            if (distance <= bestDistance && level.isRainingAt(pos)) {
                best = pos;
                bestDistance = distance;
            }
        }
        return best;
    }
}

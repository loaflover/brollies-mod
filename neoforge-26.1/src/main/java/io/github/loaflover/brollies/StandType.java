package io.github.loaflover.brollies;

import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

final class StandType {
    private StandType() {}

    static BlockEntityType<StandBlockEntity> of(Block... blocks) {
        return new BlockEntityType<>(StandBlockEntity::new, Set.of(blocks));
    }
}

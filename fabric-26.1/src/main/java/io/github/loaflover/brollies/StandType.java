package io.github.loaflover.brollies;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

final class StandType {
    private StandType() {}

    static BlockEntityType<StandBlockEntity> of(Block... blocks) {
        return FabricBlockEntityTypeBuilder.create(StandBlockEntity::new, blocks).build();
    }
}

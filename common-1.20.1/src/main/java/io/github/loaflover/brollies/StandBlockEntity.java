package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class StandBlockEntity extends StandBlockEntityBase {
    public StandBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        umbrella = ItemStack.of(tag.getCompound(ITEM_KEY));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        // Written even when empty, so the client is told when the umbrella is taken out.
        tag.put(ITEM_KEY, umbrella.save(new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}

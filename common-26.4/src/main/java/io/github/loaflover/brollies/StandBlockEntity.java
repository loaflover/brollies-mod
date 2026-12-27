package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class StandBlockEntity extends StandBlockEntityBase {
    public StandBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        umbrellas.clear();
        input.listOrEmpty(LIST_KEY, ItemStack.OPTIONAL_CODEC).stream().forEach(umbrellas::add);
        input.read(OLD_KEY, ItemStack.OPTIONAL_CODEC).ifPresent(umbrellas::add);
        umbrellas.removeIf(ItemStack::isEmpty);
        lamps = checkedLamps(input.getStringOr(LAMPS_KEY, ""));
        snow = Math.min(input.getIntOr(SNOW_KEY, 0), SnowLoad.MOST);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        // Written even when empty, so the client is told when the last umbrella is taken out.
        ValueOutput.TypedOutputList<ItemStack> list = output.list(LIST_KEY, ItemStack.CODEC);
        for (ItemStack umbrella : umbrellas) list.add(umbrella);
        if (!lamps.isEmpty()) output.putString(LAMPS_KEY, lamps);
        if (snow > 0) output.putInt(SNOW_KEY, snow);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /** The block is about to go. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) return;
        for (ItemStack umbrella : umbrellas) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, umbrella);
    }
}

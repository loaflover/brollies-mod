package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class StandBlockEntity extends StandBlockEntityBase {
    public StandBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        umbrellas.clear();
        for (Tag stored : tag.getList(LIST_KEY, Tag.TAG_COMPOUND)) umbrellas.add(ItemStack.parseOptional(registries, (CompoundTag) stored));
        if (tag.contains(OLD_KEY)) umbrellas.add(ItemStack.parseOptional(registries, tag.getCompound(OLD_KEY)));
        umbrellas.removeIf(ItemStack::isEmpty);
        lamps = checkedLamps(tag.getString(LAMPS_KEY));
        snow = Math.min(tag.getInt(SNOW_KEY), SnowLoad.MOST);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        // Written even when empty, so the client is told when the last umbrella is taken out.
        ListTag list = new ListTag();
        for (ItemStack umbrella : umbrellas) list.add(umbrella.save(registries));
        tag.put(LIST_KEY, list);
        if (!lamps.isEmpty()) tag.putString(LAMPS_KEY, lamps);
        if (snow > 0) tag.putInt(SNOW_KEY, snow);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}

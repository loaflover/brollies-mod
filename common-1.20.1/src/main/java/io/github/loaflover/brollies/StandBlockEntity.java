package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class StandBlockEntity extends StandBlockEntityBase {
    public StandBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        umbrellas.clear();
        for (Tag stored : tag.getList(LIST_KEY, Tag.TAG_COMPOUND)) umbrellas.add(ItemStack.of((CompoundTag) stored));
        if (tag.contains(OLD_KEY)) umbrellas.add(ItemStack.of(tag.getCompound(OLD_KEY)));
        umbrellas.removeIf(ItemStack::isEmpty);
        lamps = checkedLamps(tag.getString(LAMPS_KEY));
        snow = Math.min(tag.getInt(SNOW_KEY), SnowLoad.MOST);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        // Written even when empty, so the client is told when the last umbrella is taken out.
        ListTag list = new ListTag();
        for (ItemStack umbrella : umbrellas) list.add(umbrella.save(new CompoundTag()));
        tag.put(LIST_KEY, list);
        if (!lamps.isEmpty()) tag.putString(LAMPS_KEY, lamps);
        if (snow > 0) tag.putInt(SNOW_KEY, snow);
    }

    /** Forge asks this to know when it is out of view. A hanging umbrella is bigger than its block. */
    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(1);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}

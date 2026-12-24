package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds up to four umbrellas. Saving lives in the per-version subclass because its signature changed. */
public abstract class StandBlockEntityBase extends BlockEntity {
    public static final int SIZE = 4;
    protected static final String LIST_KEY = "Umbrellas";
    /** Version 1.0.0 stored a single umbrella under this name. */
    protected static final String OLD_KEY = "Umbrella";
    protected final List<ItemStack> umbrellas = new ArrayList<>();

    protected StandBlockEntityBase(BlockPos pos, BlockState state) {
        super(Content.standEntity, pos, state);
    }

    /** In the order they were put in. For reading only. */
    public List<ItemStack> umbrellas() {
        return umbrellas;
    }

    public void add(ItemStack stack) {
        umbrellas.add(stack);
        changed();
    }

    /** Takes out the one that was put in last. */
    public ItemStack takeLast() {
        ItemStack out = umbrellas.remove(umbrellas.size() - 1);
        changed();
        return out;
    }

    private void changed() {
        setChanged(); // also refreshes comparators
        if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

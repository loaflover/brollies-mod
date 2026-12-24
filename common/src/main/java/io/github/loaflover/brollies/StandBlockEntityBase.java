package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds one umbrella. Saving lives in the per-version subclass because its signature changed. */
public abstract class StandBlockEntityBase extends BlockEntity {
    protected static final String ITEM_KEY = "Umbrella";
    protected ItemStack umbrella = ItemStack.EMPTY;

    protected StandBlockEntityBase(BlockPos pos, BlockState state) {
        super(Content.standEntity, pos, state);
    }

    public ItemStack getUmbrella() {
        return umbrella;
    }

    public void setUmbrella(ItemStack stack) {
        umbrella = stack;
        setChanged(); // also refreshes comparators
        if (level != null) level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

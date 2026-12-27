package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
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
    protected static final String LAMPS_KEY = "Lanterns";
    protected static final String SNOW_KEY = "Snow";

    protected final List<ItemStack> umbrellas = new ArrayList<>();

    /** On a parasol: one letter for the lantern at each side of the pole, south first and then clockwise. Empty before version 1.7.0. */
    protected String lamps = "";

    /** On a parasol or awning: how much snow lies on it, see SnowLoad. */
    protected int snow;

    protected StandBlockEntityBase(BlockPos pos, BlockState state) {
        super(Content.standEntity, pos, state);
    }

    /** Whether the game knows that this is a place to work at. Only asked once each time the stand is loaded. */
    private boolean isJobSite;

    void tick(ServerLevel level) {
        if (isJobSite) return;
        isJobSite = true;
        Brellasmith.addJobSite(level, getBlockPos());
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

    /** Up to version 1.6.0 there was one lantern at most, always to the east, and only the block knew about it. */
    public Lamp lamp(Direction side) {
        if (lamps.isEmpty()) return side == Direction.EAST ? getBlockState().getValue(ParasolBlockBase.LAMP) : Lamp.NONE;
        return Lamp.of(lamps.charAt(side.get2DDataValue()));
    }

    void setLamp(Direction side, Lamp lamp) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            Direction each = Direction.from2DDataValue(i);
            out.append((each == side ? lamp : lamp(each)).letter());
        }
        lamps = out.toString();
        changed();
    }

    /** A parasol that is made taller takes its lanterns and its snow along. */
    void copyTop(StandBlockEntityBase other) {
        lamps = other.lamps;
        snow = other.snow;
        changed();
    }

    public int snow() {
        return snow;
    }

    public void setSnow(int now) {
        snow = now;
        changed();
    }

    protected static String checkedLamps(String saved) {
        return saved.length() == 4 ? saved : "";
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

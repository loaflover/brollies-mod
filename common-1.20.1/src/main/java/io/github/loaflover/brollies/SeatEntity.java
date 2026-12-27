package io.github.loaflover.brollies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class SeatEntity extends SeatEntityBase {
    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** A hook of Forge. Fabric has none, so HumanoidModelMixin does the same there. */
    public boolean shouldRiderSit() {
        return getFirstPassenger() == null || lies(getFirstPassenger()) == null;
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}

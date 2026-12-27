package io.github.loaflover.brollies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;

public class SkyLantern extends SkyLanternBase {
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(SkyLantern.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> END = SynchedEntityData.defineId(SkyLantern.class, EntityDataSerializers.LONG);

    public SkyLantern(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public DyeColor colour() {
        return DyeColor.byId(entityData.get(COLOUR));
    }

    @Override
    protected long end() {
        return entityData.get(END);
    }

    @Override
    protected void set(DyeColor colour, long end) {
        entityData.set(COLOUR, colour.getId());
        entityData.set(END, end);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(COLOUR, 0);
        entityData.define(END, 0L);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}

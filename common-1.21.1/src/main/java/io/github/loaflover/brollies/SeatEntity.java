package io.github.loaflover.brollies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class SeatEntity extends SeatEntityBase {
    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** A hook of NeoForge. Fabric has none, so HumanoidModelMixin does the same there. */
    public boolean shouldRiderSit() {
        return getFirstPassenger() == null || lies(getFirstPassenger()) == null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}

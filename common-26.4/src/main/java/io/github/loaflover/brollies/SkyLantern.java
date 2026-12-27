package io.github.loaflover.brollies;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOUR, 0);
        builder.define(END, 0L);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
}

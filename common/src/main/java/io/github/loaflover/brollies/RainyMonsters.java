package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Now and then a monster that spawns out in the rain or snow has brought an umbrella: every kind of zombie and skeleton, witches and illagers. */
public final class RainyMonsters {
    private static final float CHANCE = 0.1F;
    /** Looting adds to this, as it does for everything else monsters carry. */
    private static final float DROP_CHANCE = 0.25F;

    private RainyMonsters() {}

    private static boolean isOne(Mob mob) {
        return mob instanceof Zombie && !(mob instanceof ZombifiedPiglin) || mob instanceof AbstractSkeleton && !(mob instanceof WitherSkeleton)
                || mob instanceof Witch || mob instanceof AbstractIllager;
    }

    public static void equip(Mob monster) {
        Level level = monster.level();
        if (!isOne(monster) || !Switch.MONSTER_UMBRELLAS.isOn(level)) return;
        RandomSource random = monster.getRandom();
        if (!level.isRaining() || random.nextFloat() >= CHANCE) return;
        // Structures place monsters while the world is still being made, on other threads. Leave those alone.
        MinecraftServer server = level.getServer();
        if (server == null || !server.isSameThread() || !level.hasChunkAt(monster.blockPosition())) return;
        if (!isOut(level, monster.blockPosition()) || !monster.getOffhandItem().isEmpty()) return;
        // In the other hand, so that they can still use their weapon.
        monster.setItemSlot(EquipmentSlot.OFFHAND, Compat.dyed(DyeColor.byId(random.nextInt(DyeColor.values().length))));
        monster.setDropChance(EquipmentSlot.OFFHAND, DROP_CHANCE);
    }

    /** Whether rain or snow comes down here, or on the water right above, for the drowned. */
    private static boolean isOut(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos top = pos.mutable();
        while (top.getY() < level.getMaxBuildHeight() && level.getFluidState(top).is(FluidTags.WATER)) top.setY(top.getY() + 1);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, top.getX(), top.getZ()) <= top.getY() && level.dimensionType().hasSkyLight() && Compat.hasRain(level, top);
    }
}

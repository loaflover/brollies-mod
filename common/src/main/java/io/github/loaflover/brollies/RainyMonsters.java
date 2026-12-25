package io.github.loaflover.brollies;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;

/** Now and then a zombie or skeleton that spawns in the rain has brought an umbrella. */
public final class RainyMonsters {
    private static final float CHANCE = 0.1F;
    /** Looting adds to this, as it does for everything else monsters carry. */
    private static final float DROP_CHANCE = 0.25F;

    private RainyMonsters() {}

    public static void equip(Mob monster, RandomSource random) {
        Level level = monster.level();
        if (!Config.monsters || !level.isRaining() || random.nextFloat() >= CHANCE) return;
        // Structures place monsters while the world is still being made, on other threads. Leave those alone.
        MinecraftServer server = level.getServer();
        if (server == null || !server.isSameThread() || !level.hasChunkAt(monster.blockPosition())) return;
        if (!level.isRainingAt(monster.blockPosition()) || !monster.getOffhandItem().isEmpty()) return;
        // In the other hand, so that skeletons can still use their bows.
        monster.setItemSlot(EquipmentSlot.OFFHAND, Compat.dyed(DyeColor.byId(random.nextInt(DyeColor.values().length))));
        monster.setDropChance(EquipmentSlot.OFFHAND, DROP_CHANCE);
    }
}

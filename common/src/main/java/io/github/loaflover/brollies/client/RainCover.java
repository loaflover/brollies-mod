package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Shelter;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Works out how low the drawn rain may fall in each column. Remembered for one tick. */
public final class RainCover {
    private static final double HELD_RADIUS = 1.3;
    private static final Long2IntOpenHashMap CACHE = new Long2IntOpenHashMap();
    private static Level cachedLevel;
    private static long cachedTime;

    private RainCover() {}

    public static int height(Level level, int x, int z, int ground) {
        if (level != cachedLevel || level.getGameTime() != cachedTime) {
            CACHE.clear();
            cachedLevel = level;
            cachedTime = level.getGameTime();
        }
        long key = (long) x << 32 | z & 0xFFFFFFFFL;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        int height = compute(level, x, z, ground);
        CACHE.put(key, height);
        return height;
    }

    private static int compute(Level level, int x, int z, int ground) {
        int height = ground;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int nx = x - 1; nx <= x + 1; nx++) {
            for (int nz = z - 1; nz <= z + 1; nz++) {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, nx, nz);
                if (top >= height && Shelter.isCanopy(level.getBlockState(pos.set(nx, top - 1, nz)))) {
                    height = top + 1; // the canopy slopes up into the block above
                }
            }
        }
        for (Player player : level.players()) {
            double dx = x + 0.5 - player.getX();
            double dz = z + 0.5 - player.getZ();
            if (dx * dx + dz * dz < HELD_RADIUS * HELD_RADIUS
                    && (Shelter.isUmbrella(player, InteractionHand.MAIN_HAND) || Shelter.isUmbrella(player, InteractionHand.OFF_HAND))) {
                height = Math.max(height, (int) Math.floor(player.getY() + 3.3));
            }
        }
        return height;
    }
}

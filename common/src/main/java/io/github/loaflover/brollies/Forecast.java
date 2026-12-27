package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Rain that is on its way, read from the timer the game itself uses. */
public final class Forecast {
    /** How long before the rain it is known: one minute. */
    public static final int NOTICE = 1200;

    private Forecast() {}

    /** Whether rain or snow will start here within the next minute. Not any more once it has started. */
    public static boolean rainIsNear(ServerLevel level, BlockPos pos) {
        int ticks = ticksUntilRain(level);
        return ticks >= 0 && ticks <= NOTICE && Compat.hasRain(level, pos);
    }

    /** Or -1 when it rains already, or nobody can say. */
    public static int ticksUntilRain(ServerLevel level) {
        if (!level.dimensionType().hasSkyLight() || level.getLevelData().isRaining() || !Compat.weatherChanges(level)) return -1;
        // After "/weather clear" the game counts down that time first, and lets it rain right after it.
        int clear = Compat.clearTime(level);
        if (clear > 0) return clear + 1;
        int rain = Compat.rainTime(level);
        return rain > 0 ? rain : -1;
    }
}

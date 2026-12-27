package io.github.loaflover.brollies;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Where the wind goes. It turns slowly, and is the same everywhere in a world, for players and for the server. */
public final class Wind {
    /** Three slow waves of different length together. Each of them fits this many ticks exactly, so nothing jumps when it starts again. */
    private static final int ROUND = 240000;
    private static final float DAY = Mth.TWO_PI / 24000;

    private Wind() {}

    /** The way it blows, as the game counts directions: 0 is south, 90 is west. */
    public static float yaw(long gameTime, float partialTick) {
        float time = (gameTime % ROUND + partialTick) * DAY;
        return 130 * Mth.sin(time * 1.1F) + 75 * Mth.sin(time * 3.2F + 1) + 20 * Mth.sin(time * 9 + 2);
    }

    public static Vec3 push(long gameTime) {
        float yaw = yaw(gameTime, 0) * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }
}

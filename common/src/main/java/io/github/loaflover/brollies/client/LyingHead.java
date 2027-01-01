package io.github.loaflover.brollies.client;

import net.minecraft.util.Mth;

/**
 * The head of somebody on a beach towel. They can look all around, but seen from outside the head stays down and
 * only follows a little. Otherwise looking up would bend it back into the ground. All angles are in degrees.
 */
public final class LyingHead {
    private static final float MOST_TURN = 22;
    private static final float MOST_NOD = 14;

    private LyingHead() {}

    public static float yaw(float yaw) {
        return MOST_TURN * (float) Math.tanh(Mth.wrapDegrees(yaw) / 60);
    }

    /** Towards the feet only. Looking up at the sky it lies flat. */
    public static float pitch(float pitch) {
        return MOST_NOD * (1 - Mth.cos(Mth.clamp(pitch, 0, 90) * Mth.DEG_TO_RAD));
    }

    /** How far the head has to come up, in pixels, so that none of its edges goes into the towel when it is turned. */
    public static float lift(float shownYaw) {
        float turn = Math.abs(shownYaw) * Mth.DEG_TO_RAD;
        return 4 * (Mth.cos(turn) + Mth.sin(turn) - 1);
    }
}

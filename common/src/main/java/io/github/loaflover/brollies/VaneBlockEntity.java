package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Where the rooster looks. It has nothing to save and only lives in a player's own game. */
public class VaneBlockEntity extends BlockEntity {
    /** Before rain: a bit more than one turn a second, in degrees per tick. */
    private static final float SPIN = 21;

    private float yaw;
    private float oldYaw;
    private float speed;
    private boolean started;

    public VaneBlockEntity(BlockPos pos, BlockState state) {
        super(Content.vaneEntity, pos, state);
    }

    public float yaw(float partialTick) {
        return Mth.lerp(partialTick, oldYaw, yaw);
    }

    /** Forge asks this to know when it is out of view. */
    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(0.5).expandTowards(0, 0.5, 0);
    }

    void tick(Level level) {
        // Against the wind, so towards where it comes from. Gusts push it about, more in bad weather.
        long now = level.getGameTime();
        int own = Math.floorMod((int) Mth.getSeed(getBlockPos()), 360);
        float time = now % 24000 + own;
        float gusts = (4 + 9 * level.getRainLevel(1) + 14 * level.getThunderLevel(1)) * (Mth.sin(time * 0.05F) + Mth.sin(time * 0.13F)) / 2;
        float to = Wind.yaw(now, 0) + 180 + gusts;
        if (!started) {
            started = true;
            yaw = to;
        }
        oldYaw = yaw;
        if (getBlockState().getValue(WeatherVaneBlock.WARNING)) speed += (SPIN - speed) * 0.04F;
        else if (speed > SPIN / 3) speed *= 0.97F; // runs down first
        else speed = (speed + Mth.wrapDegrees(to - yaw) * 0.012F) * 0.9F;
        yaw += speed;
        if (yaw > 360) {
            yaw -= 360;
            oldYaw -= 360;
        }
    }
}

package io.github.loaflover.brollies;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

/**
 * A paper lantern on its way up. It goes with the wind and is gone after a minute. It touches nothing, burns nothing and is never
 * saved, and a world holds so many of them at most: one more, and the oldest goes out.
 */
public abstract class SkyLanternBase extends Entity {
    public static final int MOST = 100;
    public static final int LIFE = 1200;
    /** The last part of that. They get paler and smaller. */
    public static final int FADE = 100;
    /** For the oldest, when there are too many. */
    private static final int FADE_FAST = 20;
    private static final double RISE = 0.05;
    private static final double DRIFT = 0.018;

    /** All that fly, the oldest first. Only the server asks. */
    private static final Map<Level, Deque<SkyLanternBase>> FLYING = new WeakHashMap<>();

    protected SkyLanternBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** The two things a player's game is told: its colour, and when it will be gone. */
    public abstract DyeColor colour();

    protected abstract long end();

    protected abstract void set(DyeColor colour, long end);

    /** Whether the next one makes an older one go. */
    static boolean isFull(Level level) {
        Deque<SkyLanternBase> flying = FLYING.get(level);
        if (flying == null) return false;
        flying.removeIf(Entity::isRemoved);
        return flying.size() >= MOST;
    }

    /** Somebody lets one go, right in front of them. */
    static void release(Level level, Player player, DyeColor colour) {
        Vec3 front = Vec3.directionFromRotation(0, player.getYRot()).scale(0.9);
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(front).add(0, -0.7, 0);
        // Not into a wall.
        if (!level.getBlockState(BlockPos.containing(to)).getCollisionShape(level, BlockPos.containing(to)).isEmpty()) to = from.add(0, -0.7, 0);
        release(level, to, colour, SoundSource.PLAYERS);
        Goals.letGo(player);
    }

    /** Always true. */
    static boolean release(Level level, Vec3 to, DyeColor colour, SoundSource who) {
        Deque<SkyLanternBase> flying = FLYING.computeIfAbsent(level, l -> new ArrayDeque<>());
        flying.removeIf(Entity::isRemoved);
        long now = level.getGameTime();
        int over = flying.size() + 1 - MOST;
        for (SkyLanternBase old : flying) {
            if (over-- <= 0) break;
            // The oldest fades quickly. Were they let go faster than that, it would be gone at once.
            if (flying.size() >= MOST + MOST / 10) old.discard();
            else if (old.end() > now + FADE_FAST) old.set(old.colour(), now + FADE_FAST);
        }
        SkyLantern lantern = new SkyLantern(Content.lanternEntity, level);
        lantern.setPos(to.x, to.y, to.z);
        lantern.set(colour, now + LIFE);
        flying.add(lantern);
        level.addFreshEntity(lantern);
        level.playSound(null, to.x, to.y, to.z, Content.lanternSound, who, 0.8F, 0.92F + 0.16F * level.random.nextFloat());
        return true;
    }

    /** From 1 down to 0. */
    public float strength(float partialTick) {
        return Mth.clamp((end() - level().getGameTime() - partialTick) / FADE, 0, 1);
    }

    /** Lets each one move a little differently. */
    public int own() {
        return Math.floorMod(getId() * 73, 360);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && level().getGameTime() >= end()) {
            discard();
            return;
        }
        // Slow at first, as if it still has to fill with warm air. Everybody's game works out the same way for it.
        float start = Mth.clamp((level().getGameTime() - end() + LIFE) / 60F, 0.25F, 1);
        float time = level().getGameTime() % 24000 + own();
        double up = RISE * start * (1 + 0.2 * Mth.sin(time * 0.03F));
        Vec3 wind = Wind.push(level().getGameTime()).scale(DRIFT * start * (1 + 0.4 * Mth.sin(time * 0.021F)));
        setDeltaMovement(wind.x, up, wind.z);
        move(MoverType.SELF, getDeltaMovement());
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    /** Seen from much further than its size would tell the game, because that is what they are for. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160 * 160;
    }
}

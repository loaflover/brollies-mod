package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Snow on top of open parasols and awnings. It grows when the game would have put a layer of snow on that very block,
 * so nothing here runs every tick. How much there is, is kept beside the block: as a property it would make four times as
 * many kinds of block. Every bit that lies here is one layer the game did not lay itself, and no more than that ever
 * comes down again. So opening and closing makes no snow.
 */
public final class SnowLoad {
    /** The deepest there is. */
    public static final int MOST = 3;
    /** Snow is laid where the light of blocks is below this, and melts above the other. The game's own numbers. */
    private static final int LAID_BELOW = 10;
    private static final int MELTS_ABOVE = 11;
    /** How far down it falls, and how deep a heap may get before the rest comes as snowballs. */
    private static final int FALL = 8;
    private static final int HEAP = 2;
    /** Just short of frozen: frost at the edge of the screen for a few seconds, and never any damage. */
    private static final int FROST_TICKS = 130;
    private static final int SLOW_TICKS = 60;

    private SnowLoad() {}

    static boolean isOpen(BlockState state) {
        return Shelter.isCanopy(state);
    }

    /** What lies on this block, or 0. */
    public static int at(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StandBlockEntityBase stored ? stored.snow() : 0;
    }

    /** The game picks this block for a bit of snow or rain about once in three and a half minutes. */
    static void precipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation kind) {
        if (!isOpen(state)) return;
        if (kind == Biome.Precipitation.RAIN) {
            melt(level, pos);
            return;
        }
        if (kind != Biome.Precipitation.SNOW || level.getBrightness(LightLayer.BLOCK, pos.above()) >= LAID_BELOW
                || level.getGameRules().getInt(net.minecraft.world.level.GameRules.RULE_SNOW_ACCUMULATION_HEIGHT) <= 0) return;
        // Up to version 1.7.0 the game laid its snow in the block above, half inside the cloth.
        if (level.getBlockState(pos.above()).is(Blocks.SNOW)) level.removeBlock(pos.above(), false);
        BlockPos least = pos;
        if (state.getBlock() instanceof AwningBlock) {
            // Along a row it spreads a little, so it does not get deep on one and stay bare on the next.
            for (BlockPos next : AwningBlock.beside(level, pos, state)) if (at(level, next) < at(level, least)) least = next;
        }
        if (level.getBlockEntity(least) instanceof StandBlockEntityBase stored && stored.snow() < MOST) stored.setSnow(stored.snow() + 1);
    }

    /** Lanterns and other lights melt it, as they do with all snow. */
    static void randomTick(BlockState state, ServerLevel level, BlockPos pos) {
        if (isOpen(state) && level.getBrightness(LightLayer.BLOCK, pos.above()) > MELTS_ABOVE) melt(level, pos);
    }

    private static void melt(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof StandBlockEntityBase stored && stored.snow() > 0) stored.setSnow(stored.snow() - 1);
    }

    /** Everything slides off these canopies, which have just been closed. The state is how they were before. closer: who did it, or null for redstone. */
    static void slideOff(Level world, List<BlockPos> canopies, List<BlockState> before, Player closer) {
        if (!(world instanceof ServerLevel level)) return;
        int total = 0;
        BlockPos loudest = null;
        for (int i = 0; i < canopies.size(); i++) {
            BlockPos pos = canopies.get(i);
            if (!isOpen(before.get(i)) || !(level.getBlockEntity(pos) instanceof StandBlockEntityBase stored) || stored.snow() == 0) continue;
            int load = stored.snow();
            stored.setSnow(0);
            slideOff(level, pos, before.get(i), load, closer);
            if (loudest == null) loudest = pos;
            total += load;
        }
        if (total > 0) {
            level.playSound(null, loudest, Content.snowSound, SoundSource.BLOCKS, Math.min(1.4F, 0.6F + 0.12F * total), 0.92F + 0.16F * level.random.nextFloat());
        }
    }

    private static void slideOff(ServerLevel level, BlockPos pos, BlockState state, int load, Player closer) {
        Canopy canopy = (Canopy) state.getBlock();
        RandomSource random = level.random;
        BlockParticleOption lumps = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState());
        for (int i = 0; i < 6 + 6 * load; i++) {
            Vec3 edge = canopy.edge(state, random);
            if (edge == null) break;
            level.sendParticles(lumps, pos.getX() + edge.x, pos.getY() + edge.y, pos.getZ() + edge.z, 3, 0.12, 0.1, 0.12, 0.02);
            if (i % 2 == 0) level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + edge.x, pos.getY() + edge.y - 0.3, pos.getZ() + edge.z, 1, 0.15, 0.3, 0.15, 0.01);
        }
        List<BlockPos> below = new ArrayList<>();
        AABB area = null;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!canopy.covers(state, dx, dz)) continue;
                BlockPos ground = ground(level, pos.offset(dx, 0, dz));
                AABB column = new AABB(pos.getX() + dx, ground.getY(), pos.getZ() + dz, pos.getX() + dx + 1, pos.getY() + 1, pos.getZ() + dz + 1);
                area = area == null ? column : area.minmax(column);
                // It slides outwards, so nothing lands right at the wall or the pole.
                if (dx != 0 || dz != 0) below.add(ground);
            }
        }
        if (area == null) return;
        if (AwningBlock.goesIn(state)) { // down the valley, to where the fringes meet
            below.add(ground(level, pos.relative(state.getValue(AwningBlock.FACING)).relative(AwningBlock.fromSecondWall(state))));
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area.inflate(0.4, 0, 0.4), LivingEntity::isAlive)) {
            if (!victim.isSpectator() && isOpenAbove(level, victim, pos.getY())) {
                bury(level, victim, lumps);
                if (closer != null && victim != closer) Goals.buried(closer);
            }
        }
        for (int i = 0; i < load && !below.isEmpty(); i++) {
            BlockPos spot = below.get(random.nextInt(below.size()));
            if (!layDown(level, spot)) {
                ItemEntity ball = new ItemEntity(level, spot.getX() + 0.5, spot.getY() + 0.2, spot.getZ() + 0.5, new ItemStack(Items.SNOWBALL));
                ball.setDefaultPickUpDelay();
                level.addFreshEntity(ball);
            }
            level.sendParticles(ParticleTypes.POOF, spot.getX() + 0.5, spot.getY() + 0.2, spot.getZ() + 0.5, 3, 0.3, 0.05, 0.3, 0.01);
        }
    }

    /** The lowest free block below here that the snow reaches. */
    private static BlockPos ground(Level level, BlockPos from) {
        BlockPos.MutableBlockPos pos = from.mutable();
        for (int i = 0; i < FALL; i++) {
            pos.move(0, -1, 0);
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty() || !state.getFluidState().isEmpty()) return pos.above();
        }
        return pos.immutable();
    }

    private static boolean isOpenAbove(Level level, LivingEntity entity, int canopy) {
        BlockPos.MutableBlockPos pos = entity.blockPosition().mutable();
        for (int y = (int) Math.floor(entity.getBoundingBox().maxY) + 1; y < canopy; y++) {
            pos.setY(y);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return false;
        }
        return true;
    }

    private static void bury(ServerLevel level, LivingEntity victim, BlockParticleOption lumps) {
        double top = victim.getY() + victim.getBbHeight();
        level.sendParticles(lumps, victim.getX(), top, victim.getZ(), 30, 0.25, 0.15, 0.25, 0.08);
        level.sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), top - 0.3, victim.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
        if (Shelter.holdsAny(victim)) return; // it lands on the umbrella
        if (victim.canFreeze()) victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), Math.min(FROST_TICKS, victim.getTicksRequiredToFreeze() - 2)));
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 1, false, false, true), null);
    }

    /** One layer, on the ground or on a heap that is still low. */
    private static boolean layDown(Level level, BlockPos pos) {
        BlockState old = level.getBlockState(pos);
        BlockState snow = Blocks.SNOW.defaultBlockState();
        if (old.is(Blocks.SNOW)) {
            int layers = old.getValue(SnowLayerBlock.LAYERS);
            if (layers >= HEAP) return false;
            snow = old.setValue(SnowLayerBlock.LAYERS, layers + 1);
        } else if (!old.isAir() || !snow.canSurvive(level, pos)) return false;
        Block.pushEntitiesUp(old, snow, level, pos);
        return level.setBlock(pos, snow, Block.UPDATE_ALL);
    }
}

package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A parasol that is a giant mushroom. The whole 3x3 cap is solid, and whoever lands on an overworld one bounces.
 * The game normally ignores the parts of a block that stick out diagonally; BlockCollisionsMixin lets these count.
 */
public class MushroomParasolBlock extends ParasolBlock {
    /** Falling slower than this just lands. Without it, standing still would never settle. */
    private static final double SOFTEST_BOUNCE = 0.2;

    private static final VoxelShape STEM = Block.box(5.5, 0, 5.5, 10.5, 16, 10.5);
    private static final VoxelShape BASE = Shapes.or(STEM, Block.box(3.5, 0, 3.5, 12.5, 4, 12.5));
    private static final VoxelShape CLOSED = Shapes.or(STEM, Block.box(1, 5, 1, 15, 14, 15), Block.box(3, 14, 3, 13, 17, 13));
    // The rim stays just inside the block's own height, or the game would skip the parts beside it.
    private static final VoxelShape RIM = Shapes.or(slab(24, 16, 13, 15.99), STEM);

    /** The part to click on, one block wide like every other block. */
    private final VoxelShape outline;
    private final VoxelShape cap;

    private final boolean bouncy;

    /** The overworld ones bounce. dome: how wide and how high the part above the rim is. */
    public static MushroomParasolBlock bouncy(MapColor onMaps, int domeRadius, int domeTop) {
        return new MushroomParasolBlock(onMaps, SoundType.WOOD, 0, domeRadius, domeTop);
    }

    /** The Nether ones glow, but nobody bounces on them. */
    public static MushroomParasolBlock glowing(MapColor onMaps, int domeRadius, int domeTop) {
        return new MushroomParasolBlock(onMaps, SoundType.NETHER_WOOD, 12, domeRadius, domeTop);
    }

    private MushroomParasolBlock(MapColor onMaps, SoundType sound, int glow, int domeRadius, int domeTop) {
        super(onMaps, sound, glow);
        bouncy = glow == 0;
        cap = Shapes.or(RIM, slab(domeRadius, domeRadius - 6, 15, domeTop));
        outline = Shapes.or(STEM, Block.box(0, 13, 0, 16, domeTop, 16));
    }

    /** A square around the middle with its corners cut off, in pixels. */
    private static VoxelShape slab(int radius, int side, double bottom, double top) {
        return Shapes.or(Block.box(8 - radius, bottom, 8 - side, 8 + radius, top, 8 + side),
                Block.box(8 - side, bottom, 8 - radius, 8 + side, top, 8 + radius));
    }

    public boolean isBouncy() {
        return bouncy;
    }

    @Override
    protected boolean takesDye() {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (isTop(state)) return state.getValue(OPEN) ? outline : CLOSED;
        return state.getValue(MIDDLE) ? STEM : BASE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return isTop(state) && state.getValue(OPEN) ? cap : getShape(state, level, pos, context);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        if (!bouncy || entity.isSuppressingBounce()) super.fallOn(level, state, pos, entity, distance);
        else entity.causeFallDamage(distance, 0.0F, level.damageSources().fall());
    }

    //#if old
    /** The same bounce as a slime block. Sneaking lands normally there, and here. */
    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        Vec3 speed = entity.getDeltaMovement();
        if (!bouncy || entity.isSuppressingBounce() || speed.y > -SOFTEST_BOUNCE) {
            super.updateEntityAfterFallOn(level, entity);
            return;
        }
        entity.setDeltaMovement(speed.x, -speed.y * (entity instanceof LivingEntity ? 1.0 : 0.8), speed.z);
        entity.playSound(Content.bounceSound, 0.6F, 0.95F + 0.1F * entity.level().random.nextFloat());
    }
    //#else
    //$ /** The same bounce as a slime block. The game does it by itself. Sneaking lands normally there, and here. */
    //$ @Override
    //$ public float getBounceRestitution() {
    //$     return bouncy ? 1 : 0;
    //$ }
    //$
    //$ @Override
    //$ public void bounceOn(Level level, BlockState state, BlockPos pos, Entity entity, double distance) {
    //$     entity.playSound(Content.bounceSound, 0.6F, 0.95F + 0.1F * entity.level().random.nextFloat());
    //$ }
    //#endif
}

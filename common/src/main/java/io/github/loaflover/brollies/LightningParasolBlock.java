package io.github.loaflover.brollies;

import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import io.github.loaflover.brollies.mixin.PoiTypesAccessor;

/**
 * A copper parasol with a lightning rod on it. Lightning goes there from as far away as to any lightning rod, and does no harm.
 * Unlike the others it does not open and close by redstone. It gives a signal itself, when it is hit.
 */
public class LightningParasolBlock extends ParasolBlock implements Patina.Copper {
    /** As long as that of a lightning rod. */
    private static final int PULSE_TICKS = 8;
    private static final int SPARKS = 3002;
    private static final VoxelShape ROD = Block.box(7, 20, 7, 9, 32, 9);

    public LightningParasolBlock() {
        super(MapColor.COLOR_ORANGE, SoundType.COPPER, 0);
        registerDefaultState(Patina.fresh(defaultBlockState()));
    }

    @Override
    protected boolean takesDye() {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        Patina.addTo(builder);
    }

    /** The game keeps a list of the lightning rods in a world. With this, ours are on it. Call it before any world is loaded. */
    static void addToRods() {
        Map<BlockState, Holder<PoiType>> known = PoiTypesAccessor.brollies$byState();
        // On some loaders this is not what it says it is, so it goes from one place to the other without a look.
        @SuppressWarnings({"unchecked", "rawtypes"})
        Map<Object, Object> any = (Map) known;
        Object rod = any.get(Blocks.LIGHTNING_ROD.defaultBlockState());
        for (BlockState state : Content.lightningParasol.getStateDefinition().getPossibleStates()) if (isTop(state)) any.put(state, rod);
    }

    /** Called for each lightning before it does anything. */
    public static void catches(ServerLevel level, LightningBolt bolt) {
        BlockPos top = BlockPos.containing(bolt.getX(), bolt.getY() - 1.0E-6, bolt.getZ());
        Patina.struck(level, top);
        BlockState state = level.getBlockState(top);
        if (!(state.getBlock() instanceof LightningParasolBlock parasol) || !isTop(state)) return;
        bolt.setVisualOnly(true); // no fire, and nobody is hurt
        BlockPos base = end(level, top, false);
        if (base == null) return;
        parasol.power(level, base, top, true);
        level.scheduleTick(base, parasol, PULSE_TICKS);
        Goals.caught(level, top);
        level.levelEvent(SPARKS, top.above(), Direction.Axis.Y.ordinal());
    }

    private void power(Level level, BlockPos base, BlockPos top, boolean on) {
        changeAll(level, base, top, s -> s.setValue(POWERED, on));
        // Strong enough to go through the block it stands on, like a lightning rod.
        level.updateNeighborsAt(base.below(), this);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos base = end(level, pos, false);
        BlockPos top = end(level, pos, true);
        if (base != null && top != null && level.getBlockState(base).getValue(POWERED)) power(level, base, top, false);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == Direction.UP && isBase(state) ? getSignal(state, level, pos, side) : 0;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {}

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(POWERED, false);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = super.getShape(state, level, pos, context);
        return isTop(state) ? Shapes.or(shape, ROD) : shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return super.getShape(state, level, pos, context);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return super.isRandomlyTicking(state) || Patina.ages(state);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        Patina.randomTick(level.getBlockState(pos), level, pos, random);
    }

    @Override
    public void change(Level level, BlockPos pos, UnaryOperator<BlockState> how) {
        BlockPos base = end(level, pos, false);
        BlockPos top = end(level, pos, true);
        if (base != null && top != null) changeAll(level, base, top, how);
    }

    @Override
    public boolean counts(BlockState state) {
        return isTop(state);
    }

    @Override
    protected ItemStack picked(BlockState state) {
        return Patina.item(state);
    }
}

package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Two to four blocks tall. The top block carries the canopy and shelters the 3x3 area around the pole.
 * Each stick used on it puts one more "middle" block, a bare piece of pole, under the canopy.
 */
public abstract class ParasolBlockBase extends Block {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** True for the bare pieces of pole. Their half is "lower". */
    public static final BooleanProperty MIDDLE = BooleanProperty.create("middle");
    private static final int MAX_HEIGHT = 4;

    private static final VoxelShape LOWER = Shapes.or(Block.box(4, 0, 4, 12, 3, 12), Block.box(7, 3, 7, 9, 16, 9));
    private static final VoxelShape POLE = Block.box(7, 0, 7, 9, 16, 9);
    private static final VoxelShape UPPER = Shapes.or(Block.box(7, 0, 7, 9, 15, 9), Block.box(0, 15, 0, 16, 20, 16));

    protected ParasolBlockBase() {
        // forceSolidOn makes the canopy count for the height map, so rain visibly stops on it.
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(1.0F).sound(SoundType.WOOL)
                .noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY).ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(MIDDLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, MIDDLE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER : state.getValue(MIDDLE) ? POLE : LOWER;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        Level level = context.getLevel();
        if (above.getY() >= level.getMaxBuildHeight() || !level.getBlockState(above).canBeReplaced(context)) return null;
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    private static boolean isBase(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && !state.getValue(MIDDLE);
    }

    private static boolean isTop(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        if (isBase(state)) return canSupportCenter(level, below, Direction.UP);
        BlockState under = level.getBlockState(below);
        return under.is(this) && !isTop(under);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        boolean lostTop = side == Direction.UP && !isTop(state) && !(neighbour.is(this) && !isBase(neighbour));
        if (lostTop || side == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    /** Raises the canopy by one block for one stick. */
    protected static InteractionResult extend(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.STICK)) return InteractionResult.PASS;
        BlockPos base = pos;
        while (!isBase(level.getBlockState(base))) {
            base = base.below();
            if (!level.getBlockState(base).is(state.getBlock())) return InteractionResult.PASS;
        }
        BlockPos top = base;
        while (!isTop(level.getBlockState(top))) {
            top = top.above();
            if (!level.getBlockState(top).is(state.getBlock())) return InteractionResult.PASS;
        }
        BlockPos above = top.above();
        if (above.getY() - base.getY() >= MAX_HEIGHT || above.getY() >= level.getMaxBuildHeight()
                || !level.getBlockState(above).isAir()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockState canopy = level.getBlockState(top);
            level.setBlock(above, canopy, Block.UPDATE_ALL);
            level.setBlock(top, canopy.setValue(HALF, DoubleBlockHalf.LOWER).setValue(MIDDLE, true), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, top, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A creative player gets no drops, whichever part is broken, so the other parts are taken away quietly first. */
    protected static void removeQuietly(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || !player.isCreative()) return;
        int flags = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState part = state;
        for (BlockPos p = pos.below(); !isBase(part) && (part = level.getBlockState(p)).is(state.getBlock()); p = p.below()) level.setBlock(p, air, flags);
        part = state;
        for (BlockPos p = pos.above(); !isTop(part) && (part = level.getBlockState(p)).is(state.getBlock()); p = p.above()) level.setBlock(p, air, flags);
    }
}

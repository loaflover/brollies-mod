package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Striped cloth on a wall, sloping down over its own block and the one in front.
 * Awnings side by side on the same wall open and close as one.
 */
public class AwningBlock extends UsableBlock implements Canopy {
    /** Away from the wall. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final EnumProperty<DyeColor> COLOR = ParasolBlockBase.COLOR;
    /** How far a row is followed in each direction. */
    private static final int ROW = 32;

    // Steps from the wall outwards: near, far, bottom and top. The first two are inside the block itself.
    private static final double[][] STEPS = {{0, 8, 11, 15.5}, {8, 16, 8, 12.5}, {16, 24, 4.5, 9}, {24, 30, 1.5, 6}};

    public AwningBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.8F).sound(SoundType.WOOL)
                .noOcclusion().pushReaction(PushReaction.DESTROY).ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(OPEN, true)
                .setValue(POWERED, false).setValue(COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, COLOR);
    }

    @Override
    public boolean covers(BlockState state, int dx, int dz) {
        Direction out = state.getValue(FACING);
        return state.getValue(OPEN) && (dx == 0 && dz == 0 || dx == out.getStepX() && dz == out.getStepZ());
    }

    /** A box as wide as the block, measured from the wall it hangs on. */
    private static VoxelShape strip(Direction out, double near, double far, double bottom, double top) {
        return switch (out) {
            case NORTH -> Block.box(0, bottom, 16 - far, 16, top, 16 - near);
            case WEST -> Block.box(16 - far, bottom, 0, 16 - near, top, 16);
            case EAST -> Block.box(near, bottom, 0, far, top, 16);
            default -> Block.box(0, bottom, near, 16, top, far);
        };
    }

    private static VoxelShape shape(BlockState state, int steps) {
        Direction out = state.getValue(FACING);
        if (!state.getValue(OPEN)) return strip(out, 0, 5, 10.5, 15.5);
        VoxelShape all = Shapes.empty();
        for (int i = 0; i < steps; i++) all = Shapes.or(all, strip(out, STEPS[i][0], STEPS[i][1], STEPS[i][2], STEPS[i][3]));
        return all;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state, 2);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state, STEPS.length);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        List<Direction> tries = new ArrayList<>(List.of(context.getClickedFace()));
        for (Direction looking : context.getNearestLookingDirections()) tries.add(looking.getOpposite());
        for (Direction out : tries) {
            if (out.getAxis().isVertical()) continue;
            BlockState state = defaultBlockState().setValue(FACING, out);
            if (!canSurvive(state, level, pos)) continue;
            for (Direction side : new Direction[]{out.getClockWise(), out.getCounterClockWise()}) {
                BlockState next = level.getBlockState(pos.relative(side));
                if (joins(state, next)) return state.setValue(OPEN, next.getValue(OPEN)).setValue(POWERED, next.getValue(POWERED));
            }
            return state.setValue(POWERED, level.hasNeighborSignal(pos));
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction out = state.getValue(FACING);
        BlockPos wall = pos.relative(out.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, out);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    private static boolean joins(BlockState one, BlockState other) {
        return other.is(one.getBlock()) && other.getValue(FACING) == one.getValue(FACING);
    }

    /** This awning and all that hang beside it on the same wall without a gap. */
    private static List<BlockPos> row(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> out = new ArrayList<>(List.of(pos));
        Direction facing = state.getValue(FACING);
        for (Direction side : new Direction[]{facing.getClockWise(), facing.getCounterClockWise()}) {
            BlockPos p = pos.relative(side);
            for (int i = 0; i < ROW && joins(state, level.getBlockState(p)); i++, p = p.relative(side)) out.add(p);
        }
        return out;
    }

    /** Only sent to players, not to neighbours, or every awning in the row would answer the others. */
    private static void changeRow(Level level, List<BlockPos> row, UnaryOperator<BlockState> change) {
        for (BlockPos p : row) level.setBlock(p, change.apply(level.getBlockState(p)), Block.UPDATE_CLIENTS);
    }

    private static void flap(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, open ? 1.1F : 0.7F);
    }

    /** A dye paints one piece, so a row can have several colours. Anything else opens or closes the row. */
    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof DyeItem dye) {
            if (state.getValue(COLOR) == dye.getDyeColor()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(COLOR, dye.getDyeColor()), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Someone is building a row, or hanging something below it.
        if (held.is(asItem()) || held.is(Content.chimesItem) || held.getItem() instanceof UmbrellaItemBase) return InteractionResult.PASS;
        if (!level.isClientSide) {
            boolean open = !state.getValue(OPEN);
            changeRow(level, row(level, pos, state), s -> s.setValue(OPEN, open));
            flap(level, pos, open);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Power anywhere in the row opens all of it. When the last power goes off, all of it closes. */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        BlockState now = level.getBlockState(pos);
        if (!now.is(this)) return;
        List<BlockPos> row = row(level, pos, now);
        boolean on = row.stream().anyMatch(level::hasNeighborSignal);
        if (on == now.getValue(POWERED)) return;
        changeRow(level, row, s -> s.setValue(POWERED, on).setValue(OPEN, on));
        if (now.getValue(OPEN) != on) flap(level, pos, on);
    }

    @Override
    protected ItemStack picked(BlockState state) {
        return Compat.coloured(asItem(), state.getValue(COLOR));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }
}

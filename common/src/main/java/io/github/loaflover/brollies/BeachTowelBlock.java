package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Two blocks long, laid out like a bed but thin as a carpet: the far half is for the head. The facing points from the feet to the head. */
public class BeachTowelBlock extends BeachBlock {
    public static final BooleanProperty HEAD = BooleanProperty.create("head");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    public BeachTowelBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.1F).sound(SoundType.WOOL)
                .noOcclusion().pushReaction(PushReaction.DESTROY).ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HEAD, false).setValue(COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HEAD);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static Direction toOther(BlockState state) {
        return state.getValue(HEAD) ? state.getValue(FACING).getOpposite() : state.getValue(FACING);
    }

    private boolean isOther(BlockState state, BlockState other) {
        return other.is(this) && other.getValue(HEAD) != state.getValue(HEAD) && other.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        BlockPos far = context.getClickedPos().relative(toOther(state));
        boolean room = level.getBlockState(far).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(far);
        return room && canSurvive(state, level, context.getClickedPos()) && canSurvive(state, level, far) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        // The colour is only on the block now, not yet when the place was chosen.
        BlockState now = level.getBlockState(pos);
        if (now.is(this)) level.setBlock(pos.relative(toOther(now)), now.setValue(HEAD, !now.getValue(HEAD)), Block.UPDATE_ALL);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (side == toOther(state) && !isOther(state, neighbour)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, side, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected void paint(BlockState state, Level level, BlockPos pos, DyeColor colour) {
        super.paint(state, level, pos, colour);
        BlockPos other = pos.relative(toOther(state));
        BlockState there = level.getBlockState(other);
        if (isOther(state, there)) super.paint(there, level, other, colour);
    }

    /** The half for the head drops the towel. In creative mode nothing should drop, so that half goes first and without a sound. */
    @Override
    protected void brokenBy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || !player.getAbilities().instabuild || state.getValue(HEAD)) return;
        BlockPos head = pos.relative(toOther(state));
        if (isOther(state, level.getBlockState(head))) level.setBlock(head, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
    }

    @Override
    public BlockPos seat(BlockState state, BlockPos pos) {
        return state.getValue(HEAD) ? pos : pos.relative(toOther(state));
    }

    @Override
    public Direction view(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    @Override
    public boolean lying() {
        return true;
    }

    @Override
    public double height() {
        return 0.24;
    }

    @Override
    public double back() {
        return 0.1;
    }
}

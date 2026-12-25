package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A banner on a short arm at the pole of a parasol, one for each side. There is no item for it:
 * you hang up a banner and get that banner back.
 */
public class ParasolBannerBlock extends StandBlock {
    /** Away from the pole. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape NORTH = Block.box(1, 0, 14, 15, 13, 16);
    private static final VoxelShape SOUTH = Block.box(1, 0, 0, 15, 13, 2);
    private static final VoxelShape WEST = Block.box(14, 0, 1, 16, 13, 15);
    private static final VoxelShape EAST = Block.box(0, 0, 1, 2, 13, 15);

    public ParasolBannerBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.5F).sound(SoundType.WOOD)
                .noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> SOUTH;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState pole = level.getBlockState(pos.relative(state.getValue(FACING).getOpposite()));
        return pole.getBlock() instanceof ParasolBlockBase && pole.getValue(ParasolBlockBase.HALF) == DoubleBlockHalf.UPPER;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** Hangs the held banner on the side of the pole that the player is looking at. */
    static void hang(Level level, BlockPos top, Player player, ItemStack held) {
        Direction side = player.getDirection().getOpposite();
        BlockPos pos = top.relative(side);
        if (level.isClientSide || !level.isEmptyBlock(pos) || !level.isInWorldBounds(pos) || !player.mayUseItemAt(pos, side, held)) return;
        level.setBlock(pos, Content.parasolBanner.defaultBlockState().setValue(FACING, side), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof StandBlockEntityBase stored) {
            stored.add(player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1));
        }
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** An empty hand takes it down. */
    @Override
    protected InteractionResult interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
        return HangingUmbrellaBlock.takeDown(level, pos, player, hand);
    }

    @Override
    protected ItemStack picked(BlockGetter level, BlockPos pos) {
        return HangingUmbrellaBlock.stored(level, pos);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}

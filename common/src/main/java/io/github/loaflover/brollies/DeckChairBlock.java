package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Striped canvas on a wooden frame. It faces whoever puts it down, like a chair one pulls up. */
public class DeckChairBlock extends BeachBlock {
    private static final VoxelShape SEAT = Block.box(1, 0, 1, 15, 7, 15);

    public DeckChairBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F).sound(SoundType.WOOD)
                .noOcclusion().pushReaction(PushReaction.DESTROY).ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COLOR, DyeColor.RED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.or(SEAT, switch (state.getValue(FACING)) {
            case SOUTH -> Block.box(1, 7, 0, 15, 16, 3);
            case WEST -> Block.box(13, 7, 1, 16, 16, 15);
            case EAST -> Block.box(0, 7, 1, 3, 16, 15);
            default -> Block.box(1, 7, 13, 15, 16, 16);
        });
    }

    @Override
    public Direction view(BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    public boolean lying() {
        return false;
    }

    @Override
    public double height() {
        return -0.2;
    }

    @Override
    public double back() {
        return 0.12;
    }

    @Override
    protected boolean isInTheWay() {
        return true;
    }
}

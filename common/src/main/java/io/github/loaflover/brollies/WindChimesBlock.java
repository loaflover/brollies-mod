package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hangs from a ceiling, a wall or the pole of a parasol. Rings by itself, more often in bad weather. */
public class WindChimesBlock extends UsableBlock {
    /** Where it is held: from above, or by an arm towards one side. */
    public static final EnumProperty<Direction> HELD = EnumProperty.create("held", Direction.class, d -> d != Direction.DOWN);
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);
    /** Five notes that sound good together in any order, in half steps from the middle one. */
    private static final int[] NOTES = {-5, -3, 0, 2, 4, 7, 9};
    // One in this many. The game asks a few times a second for someone right beside it, and less often further away.
    private static final int CALM = 40;
    private static final int RAIN = 12;
    private static final int THUNDER = 3;

    public WindChimesBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.3F).sound(SoundType.CHAIN)
                .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(HELD, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HELD);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        List<Direction> tries = new ArrayList<>(List.of(context.getClickedFace().getOpposite(), Direction.UP));
        tries.addAll(List.of(context.getNearestLookingDirections()));
        for (Direction side : tries) {
            if (side == Direction.DOWN) continue;
            BlockState state = defaultBlockState().setValue(HELD, side);
            if (canSurvive(state, context.getLevel(), context.getClickedPos())) return state;
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction side = state.getValue(HELD);
        BlockPos holder = pos.relative(side);
        if (side == Direction.UP) return canHangBelow(level, holder);
        BlockState beside = level.getBlockState(holder);
        return beside.getBlock() instanceof ParasolBlockBase && beside.getValue(ParasolBlockBase.HALF) == DoubleBlockHalf.UPPER
                || beside.isFaceSturdy(level, holder, side.getOpposite());
    }

    /** Whether something light can hang from the underside of this block. */
    static boolean canHangBelow(LevelReader level, BlockPos holder) {
        BlockState above = level.getBlockState(holder);
        return above.is(Blocks.TRIPWIRE) || above.is(BlockTags.LEAVES) || above.getBlock() instanceof AwningBlock
                || canSupportCenter(level, holder, Direction.DOWN);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == state.getValue(HELD) && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    private static float pitch(RandomSource random) {
        return (float) Math.pow(2, NOTES[random.nextInt(NOTES.length)] / 12.0);
    }

    /** Runs only in a player's own game, so ringing costs the server nothing. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!Config.chimes || random.nextInt(level.isThundering() ? THUNDER : level.isRaining() ? RAIN : CALM) != 0) return;
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS,
                0.2F + 0.2F * random.nextFloat(), pitch(random), false);
    }

    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) level.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6F, pitch(level.random));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HELD, rotation.rotate(state.getValue(HELD)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(HELD, mirror.mirror(state.getValue(HELD)));
    }
}

package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** What string lights and clotheslines share: a straight row of blocks between two things that can hold it. */
public final class Lines {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** Whether the line is tied to something at its west or north end, and at its east or south end. */
    public static final BooleanProperty START = BooleanProperty.create("start");
    public static final BooleanProperty END = BooleanProperty.create("end");
    public static final int LONGEST = 16;

    private Lines() {}

    static void properties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, START, END);
    }

    static BlockState defaults(BlockState state) {
        return state.setValue(AXIS, Direction.Axis.X).setValue(START, false).setValue(END, false);
    }

    /** Whether a line can be tied to this side of the block. */
    static boolean holds(LevelReader level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof ParasolBlockBase && state.getValue(ParasolBlockBase.HALF) == DoubleBlockHalf.UPPER
                || state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || state.getBlock() instanceof IronBarsBlock
                || state.isFaceSturdy(level, pos, side);
    }

    /** Lights of all kinds can be in one line, because pieces can be painted. */
    private static boolean continues(BlockState line, BlockState other) {
        return (other.is(line.getBlock()) || line.getBlock() instanceof StringLightsBlock && other.getBlock() instanceof StringLightsBlock) && other.getValue(AXIS) == line.getValue(AXIS);
    }

    static boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction.AxisDirection way : Direction.AxisDirection.values()) {
            Direction side = Direction.fromAxisAndDirection(state.getValue(AXIS), way);
            if (!continues(state, level.getBlockState(pos.relative(side))) && !holds(level, pos.relative(side), side.getOpposite())) return false;
        }
        return true;
    }

    /** One end or one piece gone, and all of it comes down. */
    static BlockState updateShape(BlockState state, Direction side, LevelReader level, BlockPos pos) {
        return side.getAxis() == state.getValue(AXIS) && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState() : state;
    }

    /** Every piece of the line that this one belongs to. */
    static List<BlockPos> whole(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> out = new ArrayList<>(List.of(pos));
        for (Direction.AxisDirection way : Direction.AxisDirection.values()) {
            Direction side = Direction.fromAxisAndDirection(state.getValue(AXIS), way);
            BlockPos p = pos.relative(side);
            for (int i = 0; i < LONGEST && continues(state, level.getBlockState(p)); i++, p = p.relative(side)) out.add(p);
        }
        return out;
    }

    /** Ties one end to the clicked block and pulls the line straight to whatever stands opposite. Uses one item per block. */
    static InteractionResult hang(UseOnContext context, Block line) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos holder = context.getClickedPos();
        if (player == null) return InteractionResult.PASS;
        // The top of a parasol is mostly canopy, so there the line simply leaves towards the player.
        Direction away = context.getClickedFace().getAxis().isVertical() || level.getBlockState(holder).getBlock() instanceof ParasolBlockBase
                ? player.getDirection().getOpposite() : context.getClickedFace();
        if (level.getBlockState(holder).getBlock() instanceof ParasolBlockBase) {
            holder = ParasolBlockBase.end(level, holder, true);
            if (holder == null) return InteractionResult.PASS;
        }
        if (!holds(level, holder, away)) return InteractionResult.PASS;

        List<BlockPos> path = new ArrayList<>();
        BlockPos p = holder.relative(away);
        while (path.size() < LONGEST && level.isInWorldBounds(p) && level.isEmptyBlock(p)) {
            path.add(p);
            p = p.relative(away);
        }
        String problem = path.isEmpty() ? "blocked" : !holds(level, p, away.getOpposite()) ? "no_end"
                : !player.getAbilities().instabuild && context.getItemInHand().getCount() < path.size() ? "too_few" : null;
        for (BlockPos piece : path) if (!player.mayUseItemAt(piece, away, context.getItemInHand())) return InteractionResult.FAIL;
        if (problem != null) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.brollies." + problem, path.size()), true);
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            boolean forwards = away.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            for (int i = 0; i < path.size(); i++) {
                boolean first = i == 0;
                boolean last = i == path.size() - 1;
                BlockState piece = line.defaultBlockState().setValue(AXIS, away.getAxis()).setValue(START, forwards ? first : last).setValue(END, forwards ? last : first);
                if (line instanceof StringLightsBlock lights) piece = lights.piece(piece, i, forwards);
                level.setBlock(path.get(i), piece, Block.UPDATE_ALL);
            }
            if (!player.getAbilities().instabuild) context.getItemInHand().shrink(path.size());
            level.playSound(null, path.get(0), SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static BlockState rotate(BlockState state, Rotation rotation) {
        Direction end = rotation.rotate(Direction.fromAxisAndDirection(state.getValue(AXIS), Direction.AxisDirection.POSITIVE));
        return turned(state, end);
    }

    static BlockState mirror(BlockState state, Mirror mirror) {
        Direction end = mirror.mirror(Direction.fromAxisAndDirection(state.getValue(AXIS), Direction.AxisDirection.POSITIVE));
        return turned(state, end);
    }

    private static BlockState turned(BlockState state, Direction end) {
        boolean swapped = end.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
        if (swapped && state.getBlock() instanceof StringLightsBlock lights) state = lights.endsSwapped(state);
        return state.setValue(AXIS, end.getAxis()).setValue(START, state.getValue(swapped ? END : START))
                .setValue(END, state.getValue(swapped ? START : END));
    }
}

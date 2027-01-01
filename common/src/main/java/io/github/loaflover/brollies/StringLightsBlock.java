package io.github.loaflover.brollies;

import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.shapes.VoxelShape;

/** Three small bulbs per block on a wire. The whole line goes on and off as one. How they twinkle is in their pictures, so it costs nothing here. */
public class StringLightsBlock extends UsableBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** White is the ordinary warm light. */
    public static final EnumProperty<DyeColor> COLOR = ParasolBlockBase.COLOR;
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);
    public static final int BULBS = 3;
    private static final VoxelShape ALONG_X = Block.box(0, 4, 6, 16, 13, 10);
    private static final VoxelShape ALONG_Z = Block.box(6, 4, 0, 10, 13, 16);

    public enum Mode implements StringRepresentable {
        STEADY, TWINKLING, RUNNING;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public StringLightsBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.2F).sound(SoundType.CHAIN)
                .noCollission().noOcclusion().lightLevel(s -> s.getValue(LIT) ? 14 : 0).pushReaction(PushReaction.DESTROY));
        registerDefaultState(start(Lines.defaults(stateDefinition.any()).setValue(LIT, true).setValue(POWERED, false).setValue(MODE, Mode.STEADY)));
    }

    /** What only this kind of lights has. Asked while the block is still being made. */
    protected BlockState start(BlockState state) {
        return state.setValue(COLOR, DyeColor.WHITE);
    }

    protected static void addShared(StateDefinition.Builder<Block, BlockState> builder) {
        Lines.properties(builder);
        builder.add(LIT, POWERED, MODE);
    }

    /** The bulbs are counted from the west or north. */
    DyeColor colour(BlockState state, int bulb) {
        return state.getValue(COLOR);
    }

    public static DyeColor colourOf(BlockState state, int bulb) {
        return ((StringLightsBlock) state.getBlock()).colour(state, bulb);
    }

    /** One piece of a new line. index: counted from the end it is hung from. forwards: towards the east or south. */
    BlockState piece(BlockState state, int index, boolean forwards) {
        return state;
    }

    /** The line was turned so that its west or north end is now the other one. */
    BlockState endsSwapped(BlockState state) {
        return state;
    }

    protected BlockState painted(BlockState state, DyeColor colour) {
        return state.setValue(COLOR, colour);
    }

    /** This block in the place of another kind of lights. */
    BlockState like(BlockState other) {
        return defaultBlockState().setValue(Lines.AXIS, other.getValue(Lines.AXIS)).setValue(Lines.START, other.getValue(Lines.START)).setValue(Lines.END, other.getValue(Lines.END))
                .setValue(LIT, other.getValue(LIT)).setValue(POWERED, other.getValue(POWERED)).setValue(MODE, other.getValue(MODE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        addShared(builder);
        builder.add(COLOR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(Lines.AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    private static void changeAll(Level level, List<BlockPos> line, UnaryOperator<BlockState> change) {
        for (BlockPos p : line) level.setBlock(p, change.apply(level.getBlockState(p)), Block.UPDATE_CLIENTS);
    }

    /** A dye paints the three bulbs of one piece. An empty hand is the switch, and while sneaking it changes how they shine. */
    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof DyeItem dye) {
            BlockState painted = painted(state, dye.getDyeColor());
            if (painted == state) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.setBlock(pos, painted, Block.UPDATE_CLIENTS);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (player.isSecondaryUseActive()) {
            if (!level.isClientSide) {
                Mode next = state.cycle(MODE).getValue(MODE);
                changeAll(level, Lines.whole(level, pos, state), s -> s.setValue(MODE, next).setValue(LIT, true));
                click(level, pos, true);
                player.displayClientMessage(Component.translatable("message.brollies.lights_" + next.getSerializedName()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            boolean lit = !state.getValue(LIT);
            changeAll(level, Lines.whole(level, pos, state), s -> s.setValue(LIT, lit));
            click(level, pos, lit);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void click(Level level, BlockPos pos, boolean lit) {
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, lit ? 0.8F : 0.6F);
    }

    /** Power at any piece, or at a block that holds an end, lights the line. When the last power goes off, so do the lights. */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        BlockState now = level.getBlockState(pos);
        if (!now.is(this)) return;
        List<BlockPos> line = Lines.whole(level, pos, now);
        boolean on = line.stream().anyMatch(level::hasNeighborSignal);
        if (on == now.getValue(POWERED)) return;
        changeAll(level, line, s -> s.setValue(POWERED, on).setValue(LIT, on));
        if (now.getValue(LIT) != on) click(level, pos, on);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Lines.canSurvive(state, level, pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return Lines.updateShape(state, side, level, pos);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Lines.rotate(state, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Lines.mirror(state, mirror);
    }
}

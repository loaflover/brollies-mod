package io.github.loaflover.brollies;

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

/** Three small bulbs per block on a wire. The whole line goes on and off as one. */
public class StringLightsBlock extends UsableBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** White is the ordinary warm light. */
    public static final EnumProperty<DyeColor> COLOR = ParasolBlockBase.COLOR;
    private static final VoxelShape ALONG_X = Block.box(0, 4, 6, 16, 13, 10);
    private static final VoxelShape ALONG_Z = Block.box(6, 4, 0, 10, 13, 16);

    public StringLightsBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.2F).sound(SoundType.CHAIN)
                .noCollission().noOcclusion().lightLevel(s -> s.getValue(LIT) ? 14 : 0).pushReaction(PushReaction.DESTROY));
        registerDefaultState(Lines.defaults(stateDefinition.any()).setValue(LIT, true).setValue(POWERED, false).setValue(COLOR, DyeColor.WHITE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        Lines.properties(builder);
        builder.add(LIT, POWERED, COLOR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(Lines.AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    private static void changeAll(Level level, List<BlockPos> line, UnaryOperator<BlockState> change) {
        for (BlockPos p : line) level.setBlock(p, change.apply(level.getBlockState(p)), Block.UPDATE_CLIENTS);
    }

    /** A dye paints the three bulbs of one piece. An empty hand is the switch. */
    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof DyeItem dye) {
            if (state.getValue(COLOR) == dye.getDyeColor()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(COLOR, dye.getDyeColor()), Block.UPDATE_CLIENTS);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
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

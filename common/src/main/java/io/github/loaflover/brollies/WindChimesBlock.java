package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Hangs from a ceiling, a wall or the pole of a parasol. Rings by itself, more often in bad weather. See ChimesBlockEntity.
 * The greener the tubes, the duller they sound, and at last they are silent.
 */
public class WindChimesBlock extends UsableBlock implements EntityBlock, Patina.Copper {
    /** Where it is held: from above, or by an arm towards one side. */
    public static final EnumProperty<Direction> HELD = EnumProperty.create("held", Direction.class, d -> d != Direction.DOWN);
    /** Whether fully green ones are silent here, which only the server knows. It means nothing on the others. */
    public static final BooleanProperty SILENT = BooleanProperty.create("silent");
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);
    /** Under a rolled up awning they hang from the roll, which is close to the wall. */
    private static final double AT_WALL = 4.6;
    /** Under an awning they hang partly in the space of the awning itself, or the string would be very long. */
    private static final double RAISED = 5;
    /** How far above the bottom of an awning its cloth is, right above the chimes: open and rolled up. */
    private static final double CLOTH = 11.7;
    private static final double ROLL = 11.2;

    public WindChimesBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.3F).sound(SoundType.CHAIN)
                .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));
        registerDefaultState(Patina.fresh(stateDefinition.any()).setValue(HELD, Direction.UP).setValue(SILENT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HELD, SILENT);
        Patina.addTo(builder);
    }

    private static boolean isGreen(BlockState state) {
        return state.getValue(Patina.STAGE) == Patina.Stage.OXIDIZED;
    }

    public static boolean isSilent(BlockState state) {
        return isGreen(state) && state.getValue(SILENT);
    }

    static SoundEvent sound(BlockState state) {
        return switch (state.getValue(Patina.STAGE)) {
            case UNAFFECTED -> Content.chimeSound;
            case EXPOSED -> Content.dullChimeSound;
            case WEATHERED, OXIDIZED -> Content.muffledChimeSound;
        };
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return Patina.ages(state);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Patina.randomTick(state, level, pos, random);
    }

    @Override
    protected ItemStack picked(BlockState state) {
        return Patina.item(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Hang hang = hang(state, level, pos);
        return SHAPE.move(hang.x / 16, 0, hang.z / 16);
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

    /**
     * Where they hang exactly, in pixels: how far they moved from the middle of their block, how far up, and how long the
     * string above them or the arm beside them is.
     */
    public record Hang(double x, double y, double z, double length) {}

    public static Hang hang(BlockState state, BlockGetter level, BlockPos pos) {
        Direction side = state.getValue(HELD);
        BlockState holder = level.getBlockState(pos.relative(side));
        if (side != Direction.UP) {
            // The arm reaches the pole of a parasol, or goes a little way into a wall.
            if (!(holder.getBlock() instanceof ParasolBlockBase parasol)) return new Hang(0, 0, 0, 9);
            double in = 0;
            if (!holder.getValue(ParasolBlockBase.OPEN)) {
                // Close to the folded canopy but clear of it, or just past a lantern on the same side.
                boolean lamp = ParasolBlockBase.hasLamp(holder) && level.getBlockEntity(pos.relative(side)) instanceof StandBlockEntityBase stored
                        && stored.lamp(side.getOpposite()) != Lamp.NONE;
                in = parasol.isMushroom() ? lamp ? -1.5 : 3 : lamp ? 3 : 8;
            }
            return new Hang(side.getStepX() * in, 0, side.getStepZ() * in, 15 - in);
        }
        if (!(holder.getBlock() instanceof AwningBlock)) return new Hang(0, 0, 0, 3.5);
        if (holder.getValue(AwningBlock.OPEN)) return new Hang(0, RAISED, 0, 3.5 + CLOTH - RAISED);
        Direction wall = holder.getValue(AwningBlock.FACING).getOpposite();
        double x = wall.getStepX();
        double z = wall.getStepZ();
        if (holder.getValue(AwningBlock.CORNER)) {
            x += wall.getClockWise().getStepX();
            z += wall.getClockWise().getStepZ();
        }
        return new Hang(x * AT_WALL, RAISED, z * AT_WALL, 3.5 + ROLL - RAISED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChimesBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return (l, p, s, entity) -> ((ChimesBlockEntity) entity).tick(l);
        // Only fully green ones do anything on the server: they follow the game rule.
        return !isGreen(state) ? null : (l, p, s, entity) -> {
            boolean silent = Switch.SILENT_CHIMES.isOn(l);
            if (s.getValue(SILENT) != silent) l.setBlock(p, s.setValue(SILENT, silent), Block.UPDATE_CLIENTS);
        };
    }

    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (player.mayBuild() && Patina.click(level, pos, player, hand)) return InteractionResult.sidedSuccess(level.isClientSide);
        if (!player.getItemInHand(hand).isEmpty() || isSilent(state)) return InteractionResult.PASS;
        if (!level.isClientSide) level.playSound(null, pos, sound(state), SoundSource.BLOCKS, 0.6F, ChimesBlockEntity.randomPitch(level.random));
        else if (level.getBlockEntity(pos) instanceof ChimesBlockEntity chimes) chimes.push(level);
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

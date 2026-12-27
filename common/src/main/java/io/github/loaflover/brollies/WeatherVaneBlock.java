package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A copper rooster that looks into the wind. In the last minute before rain it spins, and gives a redstone signal.
 * The rooster itself is drawn by client/VaneRenderer.
 */
public class WeatherVaneBlock extends UsableBlock implements EntityBlock, Patina.Copper {
    /** Rain is on its way. */
    public static final BooleanProperty WARNING = BooleanProperty.create("warning");
    private static final int LOOK_UP_TICKS = 20;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(5, 0, 5, 11, 2, 11), Block.box(7, 2, 7, 9, 12, 9));
    private static final VoxelShape OUTLINE = Shapes.or(SHAPE, Block.box(2, 6, 2, 14, 10, 14), Block.box(4, 12, 4, 12, 22, 12));

    public WeatherVaneBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5F).sound(SoundType.COPPER).noOcclusion().pushReaction(PushReaction.DESTROY));
        registerDefaultState(Patina.fresh(stateDefinition.any()).setValue(WARNING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WARNING);
        Patina.addTo(builder);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isInTheWay() {
        return true;
    }

    /** On anything that is not just air or grass, so also on a ridge of stairs. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!old.is(this)) level.scheduleTick(pos, this, 2);
    }

    /** Nothing tells a block about the weather, so it looks at the timer once a second. */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean warning = Forecast.rainIsNear(level, pos);
        if (warning != state.getValue(WARNING)) {
            level.setBlock(pos, state.setValue(WARNING, warning), Block.UPDATE_ALL);
            if (warning) level.playSound(null, pos, Content.vaneSound, SoundSource.BLOCKS, 0.7F, 0.95F + 0.1F * random.nextFloat());
        }
        level.scheduleTick(pos, this, LOOK_UP_TICKS);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(WARNING) ? 15 : 0;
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
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        return player.mayBuild() && Patina.click(level, pos, player, hand) ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected ItemStack picked(BlockState state) {
        return Patina.item(state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VaneBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, p, s, entity) -> ((VaneBlockEntity) entity).tick(l) : null;
    }
}

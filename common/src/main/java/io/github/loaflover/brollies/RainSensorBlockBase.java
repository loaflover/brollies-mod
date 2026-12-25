package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A daylight detector for rain. It has to stand under open sky to get wet, and an open parasol or an umbrella keeps it dry. */
public abstract class RainSensorBlockBase extends Block {
    /** 0 dry, 1 rain, 2 thunderstorm. */
    public static final IntegerProperty WEATHER = IntegerProperty.create("weather", 0, 2);
    public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;
    /** Nothing tells a block that the weather changed, so it looks up once a second. */
    private static final int LOOK_UP_TICKS = 20;
    private static final int[] SIGNAL = {0, 10, 15};
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    protected RainSensorBlockBase() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.2F).sound(SoundType.WOOD).ignitedByLava());
        registerDefaultState(stateDefinition.any().setValue(WEATHER, 0).setValue(INVERTED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WEATHER, INVERTED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WEATHER, weather(context.getLevel(), context.getClickedPos()));
    }

    private static int weather(Level level, BlockPos pos) {
        return !level.isRainingAt(pos.above()) || Shelter.covers(level, pos) ? 0 : level.isThundering() ? 2 : 1;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        level.scheduleTick(pos, this, LOOK_UP_TICKS);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int now = weather(level, pos);
        if (now != state.getValue(WEATHER)) level.setBlock(pos, state.setValue(WEATHER, now), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, LOOK_UP_TICKS);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    /** 10 in rain and 15 in a thunderstorm. Reversed: 15 when dry. */
    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        int weather = state.getValue(WEATHER);
        if (state.getValue(INVERTED)) return weather == 0 ? 15 : 0;
        return SIGNAL[weather];
    }

    protected static InteractionResult invert(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.mayBuild()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockState next = state.cycle(INVERTED);
            level.setBlock(pos, next, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, next.getValue(INVERTED) ? 0.55F : 0.5F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}

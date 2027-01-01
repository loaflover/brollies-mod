package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Two to four blocks tall. The top block carries the canopy and shelters the 3x3 area around the pole.
 * Each stick used on it puts one more "middle" block, a bare piece of pole, under the canopy.
 * Every part has the same colour and is open or closed together.
 */
public abstract class ParasolBlockBase extends Block implements Canopy, EntityBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** True for the bare pieces of pole. Their half is "lower". */
    public static final BooleanProperty MIDDLE = BooleanProperty.create("middle");
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    protected static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);
    /** The brightest lantern at the top part, see StandBlockEntityBase.lamp. Always "none" on the others. */
    public static final EnumProperty<Lamp> LAMP = EnumProperty.create("lamp", Lamp.class);
    private static final int MAX_HEIGHT = 4;
    /** Who has made one taller since the game started. Everyone else reads how, after placing one. */
    private static final Set<UUID> KNOW_STICKS = ConcurrentHashMap.newKeySet();

    private static final VoxelShape LOWER = Shapes.or(Block.box(4, 0, 4, 12, 3, 12), Block.box(7, 3, 7, 9, 16, 9));
    private static final VoxelShape POLE = Block.box(7, 0, 7, 9, 16, 9);
    private static final VoxelShape UPPER = Shapes.or(Block.box(7, 0, 7, 9, 15, 9), Block.box(0, 15, 0, 16, 20, 16));

    private static final VoxelShape FOLDED = Shapes.or(Block.box(7, 0, 7, 9, 26, 9), Block.box(5, 4, 5, 11, 25, 11));

    /** glow: the light an open canopy gives by itself. The glowing ones come from the Nether and do not burn, and copper does not either. */
    protected ParasolBlockBase(MapColor onMaps, SoundType sound, int glow) {
        super(properties(onMaps, sound, glow));
        BlockState state = stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(MIDDLE, false)
                .setValue(OPEN, true).setValue(POWERED, false).setValue(LAMP, Lamp.NONE);
        registerDefaultState(takesDye() ? state.setValue(COLOR, DyeColor.RED) : state);
    }

    private static BlockBehaviour.Properties properties(MapColor onMaps, SoundType sound, int glow) {
        // forceSolidOn makes the canopy count for the height map, so rain visibly stops on it.
        BlockBehaviour.Properties out = BlockBehaviour.Properties.of().mapColor(onMaps).strength(1.0F).sound(sound)
                .noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY)
                .lightLevel(s -> !isTop(s) ? 0 : Math.max(s.getValue(LAMP).brightness, s.getValue(OPEN) ? glow : glow / 2));
        return glow > 0 || sound == SoundType.COPPER ? out : out.ignitedByLava();
    }

    @Override
    public boolean covers(BlockState state, int dx, int dz) {
        return isTop(state) && state.getValue(OPEN);
    }

    @Override
    public Vec3 edge(BlockState state, RandomSource random) {
        return covers(state, 0, 0) ? Canopy.around(random, 1.51, isMushroom() ? 0.45 : 0.8) : null;
    }

    /** Whether it has coloured stripes. Asked while the block is still being made, so it may not depend on fields. */
    protected boolean takesDye() {
        return true;
    }

    /** They have a thicker stem and a thicker cap. */
    protected boolean isMushroom() {
        return false;
    }

    /** What the pick block key gives. */
    protected ItemStack picked(BlockState state) {
        return takesDye() ? Compat.parasol(state.getValue(COLOR)) : new ItemStack(this);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, MIDDLE, OPEN, POWERED, LAMP);
        if (takesDye()) builder.add(COLOR);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (isTop(state)) return state.getValue(OPEN) ? UPPER : FOLDED;
        return state.getValue(MIDDLE) ? POLE : LOWER;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        Level level = context.getLevel();
        if (above.getY() >= level.getMaxBuildHeight() || !level.getBlockState(above).canBeReplaced(context)) return null;
        if (overlaps(level, above, above)) {
            if (context.getPlayer() != null) tell(context.getPlayer(), "message.brollies.parasol_overlaps");
            return null;
        }
        return defaultBlockState().setValue(POWERED, level.hasNeighborSignal(context.getClickedPos()));
    }

    /**
     * Whether a canopy at top would run into that of another parasol, open or closed. Those that already stand like that stay.
     * own: the top of the parasol that asks, which does not count.
     */
    private static boolean overlaps(LevelReader level, BlockPos top, BlockPos own) {
        for (BlockPos p : BlockPos.betweenClosed(top.offset(-2, -1, -2), top.offset(2, 1, 2))) {
            BlockState other = level.getBlockState(p);
            if (!p.equals(own) && other.getBlock() instanceof ParasolBlockBase && isTop(other)) return true;
        }
        return false;
    }

    /** A line above the hotbar. Only the server sends it, so it shows once. */
    private static void tell(Player player, String message, Object... words) {
        if (!player.level().isClientSide) player.displayClientMessage(Component.translatable(message, words), true);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        if (placer instanceof Player player && !KNOW_STICKS.contains(player.getUUID())) tell(player, "message.brollies.use_stick", MAX_HEIGHT);
    }

    static boolean isBase(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && !state.getValue(MIDDLE);
    }

    public static boolean isTop(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        if (isBase(state)) return canSupportCenter(level, below, Direction.UP);
        BlockState under = level.getBlockState(below);
        return under.is(this) && !isTop(under);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        boolean lostTop = side == Direction.UP && !isTop(state) && !(neighbour.is(this) && !isBase(neighbour));
        if (lostTop || side == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return state;
    }

    /** The bottom or the top of the parasol this block belongs to, or null while it is being built or removed. */
    static BlockPos end(BlockGetter level, BlockPos pos, boolean top) {
        BlockState state = level.getBlockState(pos);
        for (int i = 0; i < MAX_HEIGHT && state.getBlock() instanceof ParasolBlockBase; i++) {
            if (top ? isTop(state) : isBase(state)) return pos;
            pos = top ? pos.above() : pos.below();
            state = level.getBlockState(pos);
        }
        return null;
    }

    static void changeAll(Level level, BlockPos base, BlockPos top, UnaryOperator<BlockState> change) {
        for (BlockPos p = base; p.getY() <= top.getY(); p = p.above()) level.setBlock(p, change.apply(level.getBlockState(p)), Block.UPDATE_ALL);
    }

    /** Things that do something to a parasol. When they cannot, they should not close it by surprise either. */
    protected static boolean isTool(ItemStack held) {
        return held.is(Items.STICK) || held.getItem() instanceof DyeItem || Lamp.of(held) != Lamp.NONE || held.is(Content.chimesItem) || held.getItem() instanceof LineItem;
    }

    /** A stick makes it taller, a dye paints the stripes, lanterns get hung up. Passes for anything else. */
    protected static InteractionResult useOn(Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        BlockPos base = end(level, pos, false);
        BlockPos top = end(level, pos, true);
        if (base == null || top == null) return InteractionResult.PASS;
        if (level.getBlockState(top).getBlock() instanceof Patina.Copper) {
            if (Patina.click(level, top, player, hand)) return InteractionResult.sidedSuccess(level.isClientSide);
            if (held.is(Items.HONEYCOMB)) return InteractionResult.CONSUME; // waxed already
        }
        if (held.is(Items.STICK)) return extend(level, base, top, player, held);
        if (held.getItem() instanceof BannerItem) {
            ParasolBannerBlock.hang(level, top, player, held);
            // Also when there is no room, or the game would try to stick the banner to the canopy in its own way.
            return InteractionResult.CONSUME;
        }
        if (Lamp.of(held) != Lamp.NONE) return hang(level, top, player, held);
        if (held.isEmpty() && player.isSecondaryUseActive()) return takeLamp(level, top, player, hand);
        if (!(held.getItem() instanceof DyeItem dye) || !((ParasolBlockBase) level.getBlockState(base).getBlock()).takesDye()
                || level.getBlockState(base).getValue(COLOR) == dye.getDyeColor()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            changeAll(level, base, top, s -> s.setValue(COLOR, dye.getDyeColor()));
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The side of the pole that the player stands at. */
    private static Direction near(Player player) {
        return player.getDirection().getOpposite();
    }

    /** A lantern goes to the side of the player, or to the next free side. There is room for one at each. */
    private static InteractionResult hang(Level level, BlockPos top, Player player, ItemStack held) {
        BlockState state = level.getBlockState(top);
        Direction side = near(player);
        for (int i = 0; i < 4 && lamp(level, top, side) != Lamp.NONE; i++) side = side.getClockWise();
        if (lamp(level, top, side) != Lamp.NONE) {
            tell(player, "message.brollies.lanterns_full");
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            Lamp lamp = Lamp.of(held);
            boolean first = state.getValue(LAMP) == Lamp.NONE;
            if (first) level.setBlock(top, state.setValue(LAMP, lamp), Block.UPDATE_ALL);
            if (level.getBlockEntity(top) instanceof StandBlockEntityBase stored) {
                if (first) for (Direction each : Direction.Plane.HORIZONTAL) stored.setLamp(each, Lamp.NONE);
                stored.setLamp(side, lamp);
                shine(level, top, stored);
            }
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, top, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The one at the player's side comes off first. */
    private static InteractionResult takeLamp(Level level, BlockPos top, Player player, InteractionHand hand) {
        Direction side = near(player);
        for (int i = 0; i < 4 && lamp(level, top, side) == Lamp.NONE; i++) side = side.getClockWise();
        Lamp lamp = lamp(level, top, side);
        if (lamp == Lamp.NONE) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(top) instanceof StandBlockEntityBase stored) {
            stored.setLamp(side, Lamp.NONE);
            shine(level, top, stored);
            player.setItemInHand(hand, new ItemStack(lamp.item()));
            level.playSound(null, top, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Lamp lamp(Level level, BlockPos top, Direction side) {
        return level.getBlockState(top).getValue(LAMP) != Lamp.NONE && level.getBlockEntity(top) instanceof StandBlockEntityBase stored
                ? stored.lamp(side) : Lamp.NONE;
    }

    /** The block itself only knows the brightest one, for its light. */
    private static void shine(Level level, BlockPos top, StandBlockEntityBase stored) {
        Lamp brightest = Lamp.NONE;
        for (Direction side : Direction.Plane.HORIZONTAL) if (stored.lamp(side).brightness > brightest.brightness) brightest = stored.lamp(side);
        level.setBlock(top, level.getBlockState(top).setValue(LAMP, brightest), Block.UPDATE_ALL);
    }

    /** How far from the middle of the pole the lanterns hang, in pixels. On a closed mushroom that is further out, past the folded cap. */
    public float lampDistance(BlockState state) {
        return isMushroom() && !state.getValue(OPEN) ? 11 : 6;
    }

    /** Which lanterns hang here, and how much snow lies on top, is kept beside the block: all the ways to combine them would be far too many kinds of block. */
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isTop(state) ? new StandBlockEntity(pos, state) : null;
    }

    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation kind) {
        SnowLoad.precipitation(state, level, pos, kind);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return SnowLoad.isOpen(state);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        SnowLoad.randomTick(state, level, pos);
    }

    public static boolean hasLamp(BlockState state) {
        return isTop(state) && state.getValue(LAMP) != Lamp.NONE;
    }

    /** The parasol comes from its loot table, and the lanterns from here. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> out = new ArrayList<>(super.getDrops(state, params));
        if (!hasLamp(state)) return out;
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof StandBlockEntityBase stored) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (stored.lamp(side) != Lamp.NONE) out.add(new ItemStack(stored.lamp(side).item()));
            }
        } else out.add(new ItemStack(state.getValue(LAMP).item()));
        return out;
    }

    protected static InteractionResult toggle(Level level, BlockPos pos, Player player) {
        BlockPos base = end(level, pos, false);
        BlockPos top = end(level, pos, true);
        if (base == null || top == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockState old = level.getBlockState(top);
            boolean open = !old.getValue(OPEN);
            changeAll(level, base, top, s -> s.setValue(OPEN, open));
            flap(level, top, open);
            if (!open) SnowLoad.slideOff(level, List.of(top), List.of(old), player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void flap(Level level, BlockPos top, boolean open) {
        level.playSound(null, top, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, open ? 1.2F : 0.8F);
    }

    /** Works like a trapdoor: opens when the power comes on, closes when it goes off. */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        BlockPos base = end(level, pos, false);
        BlockPos top = end(level, pos, true);
        if (base == null || top == null) return;
        boolean powered = false;
        for (BlockPos p = base; p.getY() <= top.getY(); p = p.above()) powered |= level.hasNeighborSignal(p);
        BlockState old = level.getBlockState(top);
        if (powered == old.getValue(POWERED)) return;
        boolean on = powered;
        changeAll(level, base, top, s -> s.setValue(POWERED, on).setValue(OPEN, on));
        if (old.getValue(OPEN) != on) flap(level, top, on);
        if (!on) SnowLoad.slideOff(level, List.of(top), List.of(old), null);
    }

    /** Raises the canopy by one block for one stick. */
    private static InteractionResult extend(Level level, BlockPos base, BlockPos top, Player player, ItemStack held) {
        BlockPos above = top.above();
        if (above.getY() - base.getY() >= MAX_HEIGHT || above.getY() >= level.getMaxBuildHeight()
                || !level.getBlockState(above).isAir()) {
            tell(player, above.getY() - base.getY() >= MAX_HEIGHT ? "message.brollies.tallest" : "message.brollies.no_height");
            return InteractionResult.CONSUME;
        }
        // One that is in the way already may still get out of it.
        if (overlaps(level, above, top) && !overlaps(level, top, top)) {
            tell(player, "message.brollies.parasol_overlaps");
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            BlockState canopy = level.getBlockState(top);
            level.setBlock(above, canopy, Block.UPDATE_ALL);
            if (level.getBlockEntity(above) instanceof StandBlockEntityBase higher && level.getBlockEntity(top) instanceof StandBlockEntityBase lower) {
                higher.copyTop(lower);
            }
            level.removeBlockEntity(top);
            level.setBlock(top, canopy.setValue(HALF, DoubleBlockHalf.LOWER).setValue(MIDDLE, true).setValue(LAMP, Lamp.NONE), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, top, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.1F);
            KNOW_STICKS.add(player.getUUID());
            int height = above.getY() - base.getY() + 1;
            tell(player, height < MAX_HEIGHT ? "message.brollies.taller" : "message.brollies.tallest_now", height, MAX_HEIGHT);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A creative player gets no drops, whichever part is broken, so the other parts are taken away quietly first. */
    protected static void removeQuietly(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || !player.isCreative()) return;
        int flags = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState part = state;
        for (BlockPos p = pos.below(); !isBase(part) && (part = level.getBlockState(p)).is(state.getBlock()); p = p.below()) level.setBlock(p, air, flags);
        part = state;
        for (BlockPos p = pos.above(); !isTop(part) && (part = level.getBlockState(p)).is(state.getBlock()); p = p.above()) level.setBlock(p, air, flags);
    }
}

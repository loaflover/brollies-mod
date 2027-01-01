package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Striped cloth on a wall, sloping down over its own block and the one in front.
 * Awnings side by side on the same wall open and close as one. Past the end of a row, one becomes a corner
 * that leads to the next wall of the building. Where two walls meet and both have awnings, the one in the corner slopes
 * down from both walls, and its neighbours end at the valley between them.
 */
public class AwningBlock extends UsableBlock implements Canopy, EntityBlock {
    /** Away from the wall. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** A corner slopes down in two directions: the one it faces, and the next one clockwise. It holds on to its neighbours. */
    public static final BooleanProperty CORNER = BooleanProperty.create("corner");
    /** What the corners of a room or courtyard do to this piece. It follows from the neighbours, as the shape of stairs does. */
    public static final EnumProperty<Bend> BEND = EnumProperty.create("bend", Bend.class);
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final EnumProperty<DyeColor> COLOR = ParasolBlockBase.COLOR;
    /** What hangs below the cloth. */
    private static final EnumProperty<Lamp> LAMP = ParasolBlockBase.LAMP;
    /** The most pieces that work together. Enough to go all the way round a house. */
    private static final int ROW = 128;

    // Steps from the wall outwards: near, far, bottom and top. The first two are inside the block itself.
    private static final double[][] STEPS = {{0, 8, 11, 15.5}, {8, 16, 8, 12.5}, {16, 24, 4.5, 9}, {24, 30, 1.5, 6}};

    /** From one of these steps to the next one up, and a bit. */
    private static final double STEP_UP = 3.6;

    /** How far out the cloth ends, measured in blocks from the wall. */
    private static final double END = 1.86;
    /** How far the middle of a rolled up one is from the middle of the block, and how high the cloth is there when it is open and when it is rolled up. */
    private static final double AT_WALL = 4.6;
    private static final double CLOTH = 11.7;
    private static final double ROLL = 11.2;
    private static final Map<Integer, VoxelShape> SHAPES = new ConcurrentHashMap<>();

    /** Left and right as seen from the wall. LEFT, RIGHT and BOTH stand beside a corner that goes in, CORNER_... are such a corner, with the second wall on that side. */
    public enum Bend implements StringRepresentable {
        NONE, LEFT, RIGHT, BOTH, CORNER_LEFT, CORNER_RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Whether the cloth ends at a valley on this side. */
        boolean cutLeft() {
            return this == LEFT || this == BOTH;
        }

        boolean cutRight() {
            return this == RIGHT || this == BOTH;
        }

        public boolean isCorner() {
            return this == CORNER_LEFT || this == CORNER_RIGHT;
        }

        static Bend cut(boolean left, boolean right) {
            return left ? right ? BOTH : LEFT : right ? RIGHT : NONE;
        }
    }

    public AwningBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.8F).sound(SoundType.WOOL)
                .noOcclusion().pushReaction(PushReaction.DESTROY).ignitedByLava().lightLevel(s -> s.getValue(LAMP).brightness));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(OPEN, true).setValue(CORNER, false).setValue(BEND, Bend.NONE)
                .setValue(POWERED, false).setValue(COLOR, DyeColor.RED).setValue(LAMP, Lamp.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, CORNER, BEND, POWERED, COLOR, LAMP);
    }

    private static Direction second(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    /** Away from the second wall, for a corner that goes in. */
    public static Direction fromSecondWall(BlockState state) {
        Direction out = state.getValue(FACING);
        return state.getValue(BEND) == Bend.CORNER_RIGHT ? out.getCounterClockWise() : out.getClockWise();
    }

    public static boolean goesIn(BlockState state) {
        return state.getBlock() instanceof AwningBlock && state.getValue(BEND).isCorner();
    }

    @Override
    public boolean covers(BlockState state, int dx, int dz) {
        if (!state.getValue(OPEN)) return false;
        if (goesIn(state)) return dx == 0 && dz == 0; // what is in front belongs to the neighbours
        Direction out = state.getValue(FACING);
        if (!state.getValue(CORNER)) return dx == 0 && dz == 0 || dx == out.getStepX() && dz == out.getStepZ();
        Direction other = second(state);
        int east = out.getStepX() + other.getStepX();
        int south = out.getStepZ() + other.getStepZ();
        return (dx == 0 || dx == east) && (dz == 0 || dz == south);
    }

    @Override
    public Vec3 edge(BlockState state, RandomSource random) {
        if (!state.getValue(OPEN)) return null;
        Direction out = state.getValue(FACING);
        Direction side = second(state);
        Bend bend = state.getValue(BEND);
        // In a valley all the water runs to its end, where the two fringes meet.
        if (bend.isCorner()) return at(out, END, fromSecondWall(state), END);
        boolean corner = state.getValue(CORNER);
        if (!corner && bend == Bend.BOTH) return at(out, 1.5, side, 0.5);
        double from = bend.cutLeft() ? END - 1 : 0;
        double to = corner ? END : bend.cutRight() ? 2 - END : 1;
        if (corner && random.nextBoolean()) {
            side = out;
            out = second(state);
            from = bend.cutRight() ? END - 1 : 0;
        }
        return at(out, END, side, from + (to - from) * random.nextDouble());
    }

    /** A spot at the height of the fringe, so far from the back of the block and so far along the side. */
    private static Vec3 at(Direction out, double far, Direction side, double along) {
        return new Vec3(0.5, 0.12, 0.5).add(Vec3.atLowerCornerOf(out.getNormal()).scale(far - 0.5)).add(Vec3.atLowerCornerOf(side.getNormal()).scale(along - 0.5));
    }

    /** Whether water runs off between these two columns, of which it covers one: only at the ends that point away from the wall. */
    static boolean dripsBetween(BlockState state, int dx, int dz, int otherX, int otherZ) {
        if (goesIn(state)) return false;
        int way = Shelter.covers(state, dx, dz) && Math.abs(dx) <= 1 && Math.abs(dz) <= 1 ? 1 : -1;
        int x = (otherX - dx) * way;
        int z = (otherZ - dz) * way;
        Direction out = state.getValue(FACING);
        Direction other = second(state);
        return x == out.getStepX() && z == out.getStepZ() || state.getValue(CORNER) && x == other.getStepX() && z == other.getStepZ();
    }

    /** A box measured from the wall outwards (near to far) and sideways, in the direction of the second facing. */
    private static VoxelShape part(Direction out, double near, double far, double from, double to, double bottom, double top) {
        Direction side = out.getClockWise();
        boolean alongX = out.getAxis() == Direction.Axis.X;
        double o0 = flip(out, near, far), o1 = o0 + far - near, s0 = flip(side, from, to), s1 = s0 + to - from;
        return alongX ? Block.box(o0, bottom, s0, o1, top, s1) : Block.box(s0, bottom, o0, s1, top, o1);
    }

    private static double flip(Direction way, double low, double high) {
        return way.getAxisDirection() == Direction.AxisDirection.POSITIVE ? low : 16 - high;
    }

    private static VoxelShape shape(BlockState state, int first, int steps) {
        int key = state.getValue(FACING).get2DDataValue() + 4 * (state.getValue(BEND).ordinal() + 8 * (first + 8 * (steps + 8 * ((state.getValue(OPEN) ? 1 : 0) + (state.getValue(CORNER) ? 2 : 0)))));
        return SHAPES.computeIfAbsent(key, k -> makeShape(state, first, steps));
    }

    private static VoxelShape makeShape(BlockState state, int first, int steps) {
        Direction out = state.getValue(FACING);
        boolean corner = state.getValue(CORNER);
        Bend bend = state.getValue(BEND);
        boolean right = bend == Bend.CORNER_RIGHT;
        if (!state.getValue(OPEN)) {
            VoxelShape roll = part(out, 0, 5, 0, corner ? 5 : 16, 10.5, 15.5);
            return bend.isCorner() ? Shapes.or(roll, part(out, 5, 16, right ? 11 : 0, right ? 16 : 5, 10.5, 15.5)) : roll;
        }
        VoxelShape all = Shapes.empty();
        for (int i = first; i < steps; i++) {
            double near = STEPS[i][0], far = STEPS[i][1], bottom = STEPS[i][2], top = STEPS[i][3];
            if (bend.isCorner()) {
                if (i == 0) all = Shapes.or(all, part(out, 0, 8, 0, 16, bottom, top), part(out, 8, 16, right ? 8 : 0, right ? 16 : 8, bottom, top));
                if (i == 1) all = Shapes.or(all, part(out, 8, 16, right ? 0 : 8, right ? 8 : 16, bottom, top));
                continue;
            }
            double valley = Math.max(0, near - 16); // where the cloth of the other wall begins
            double from = bend.cutLeft() ? valley : 0;
            double to = corner ? far : bend.cutRight() ? 16 - valley : 16;
            if (from < to) all = Shapes.or(all, part(out, near, far, from, to, bottom, top));
            if (corner && near > 0) all = Shapes.or(all, part(out, bend.cutRight() ? valley : 0, near, near, far, bottom, top));
        }
        return all;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state, 0, 2);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Animals, villagers and monsters below it push the cloth aside. The game thinks of the space it hangs over as free, so
        // they would walk into its low edge and stay there for good. From above it holds them, as it does everybody.
        if (context instanceof EntityCollisionContext who && who.getEntity() instanceof Mob mob) {
            double feet = 16 * (mob.getY() - pos.getY()) + STEP_UP;
            int first = 0;
            while (first < STEPS.length && STEPS[first][3] > feet) first++;
            return first == 0 ? shape(state, 0, STEPS.length) : state.getValue(OPEN) ? shape(state, first, STEPS.length) : Shapes.empty();
        }
        return shape(state, 0, STEPS.length);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        List<Direction> tries = new ArrayList<>(List.of(context.getClickedFace()));
        for (Direction looking : context.getNearestLookingDirections()) tries.add(looking.getOpposite());
        for (Direction out : tries) {
            if (out.getAxis().isVertical()) continue;
            BlockState state = defaultBlockState().setValue(FACING, out);
            if (!canSurvive(state, level, pos)) continue;
            state = bent(state, level::getBlockState, pos);
            BlockState next = neighbour(state, level, pos);
            if (next != null) return state.setValue(OPEN, next.getValue(OPEN)).setValue(POWERED, next.getValue(POWERED));
            return state.setValue(POWERED, level.hasNeighborSignal(pos));
        }
        for (Direction out : Direction.Plane.HORIZONTAL) { // no wall here, but maybe the end of a row
            BlockState corner = defaultBlockState().setValue(FACING, out).setValue(CORNER, true);
            BlockState next = neighbour(corner, level, pos);
            if (next != null) return bent(corner, level::getBlockState, pos).setValue(OPEN, next.getValue(OPEN)).setValue(POWERED, next.getValue(POWERED));
        }
        return null;
    }

    /** One of the awnings that this one continues, or null. */
    private static BlockState neighbour(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState next = level.getBlockState(pos.relative(side));
            if (joins(state, side, next)) return next;
        }
        // Where corners of both kinds follow each other, the one beside this may only bend once this one is here.
        if (state.getValue(CORNER)) for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos at = pos.relative(side);
            BlockState next = level.getBlockState(at);
            if (next.is(state.getBlock()) && joins(state, side, bent(next, p -> p.equals(pos) ? state : level.getBlockState(p), at))) return next;
        }
        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(CORNER)) return neighbour(state, level, pos) != null;
        Direction out = state.getValue(FACING);
        BlockPos wall = pos.relative(out.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, out);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if ((state.getValue(CORNER) || side == state.getValue(FACING).getOpposite()) && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return side.getAxis().isHorizontal() ? bent(state, level::getBlockState, pos) : state;
    }

    /** With the bend that its neighbours ask for. */
    private static BlockState bent(BlockState state, Function<BlockPos, BlockState> level, BlockPos pos) {
        Direction out = state.getValue(FACING);
        if (!state.getValue(CORNER)) {
            for (Bend corner : List.of(Bend.CORNER_LEFT, Bend.CORNER_RIGHT)) {
                BlockState bent = state.setValue(BEND, corner);
                Direction away = fromSecondWall(bent);
                // One in front that hangs on the second wall, one beside it on this wall, and the row ends here.
                if (slopeOf(level, pos.relative(out), out.getOpposite()) == away && slopeOf(level, pos.relative(away), away.getOpposite()) == out
                        && slopeOf(level, pos.relative(away.getOpposite()), away) != out) return bent;
            }
        }
        state = state.setValue(BEND, Bend.NONE);
        Direction right = state.getValue(CORNER) ? out.getOpposite() : out.getClockWise();
        return state.setValue(BEND, Bend.cut(endsAtValley(state, level, pos, out.getCounterClockWise()), endsAtValley(state, level, pos, right)));
    }

    private static boolean endsAtValley(BlockState state, Function<BlockPos, BlockState> level, BlockPos pos, Direction side) {
        BlockState next = level.apply(pos.relative(side));
        return goesIn(next) && joins(state, side, next);
    }

    private static Direction slopeOf(Function<BlockPos, BlockState> level, BlockPos pos, Direction side) {
        BlockState state = level.apply(pos);
        return state.getBlock() instanceof AwningBlock ? slopeAt(state, side) : null;
    }

    /** A new corner that goes in makes one row of two. When one of them is open, both are. */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState before, boolean moving) {
        super.onPlace(state, level, pos, before, moving);
        if (level.isClientSide || !goesIn(state) || goesIn(before)) return;
        List<BlockPos> row = row(level, pos, state);
        if (row.stream().anyMatch(p -> level.getBlockState(p).getValue(OPEN))) changeRow(level, row, s -> s.setValue(OPEN, true));
    }

    /** Which way the cloth slopes at this side of the piece, or null when it does not go on there. */
    private static Direction slopeAt(BlockState state, Direction side) {
        Direction out = state.getValue(FACING);
        if (state.getValue(BEND).isCorner()) {
            Direction away = fromSecondWall(state);
            return side == away ? out : side == out ? away : null;
        }
        if (!state.getValue(CORNER)) return side.getAxis() == out.getClockWise().getAxis() ? out : null;
        return side == out.getOpposite() ? second(state) : side == second(state).getOpposite() ? out : null;
    }

    private static boolean joins(BlockState one, Direction side, BlockState other) {
        if (!other.is(one.getBlock())) return false;
        Direction slope = slopeAt(one, side);
        return slope != null && slope == slopeAt(other, side.getOpposite());
    }

    /** This awning and all that hang beside it without a gap, also round corners. */
    private static List<BlockPos> row(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> out = new ArrayList<>(List.of(pos));
        Set<BlockPos> seen = new HashSet<>(out);
        for (int i = 0; i < out.size() && out.size() < ROW; i++) {
            BlockPos here = out.get(i);
            BlockState piece = level.getBlockState(here);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos next = here.relative(side);
                if (joins(piece, side, level.getBlockState(next)) && seen.add(next)) out.add(next);
            }
        }
        return out;
    }

    /** Only sent to players, not to neighbours, or every awning in the row would answer the others. */
    private static void changeRow(Level level, List<BlockPos> row, UnaryOperator<BlockState> change) {
        for (BlockPos p : row) level.setBlock(p, change.apply(level.getBlockState(p)), Block.UPDATE_CLIENTS);
    }

    private static void flap(Level level, BlockPos pos, boolean open) {
        level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, open ? 1.1F : 0.7F);
    }

    /** A dye paints one piece, so a row can have several colours. Anything else opens or closes the row. */
    @Override
    protected InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof DyeItem dye) {
            if (state.getValue(COLOR) == dye.getDyeColor()) return InteractionResult.PASS;
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(COLOR, dye.getDyeColor()), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (Lamp.of(held) != Lamp.NONE) return hangLamp(state, level, pos, player, held);
        if (held.isEmpty() && player.isSecondaryUseActive() && state.getValue(LAMP) != Lamp.NONE) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LAMP, Lamp.NONE), Block.UPDATE_ALL);
                player.setItemInHand(hand, new ItemStack(state.getValue(LAMP).item()));
                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        // Someone is building a row, or hanging something below it.
        if (held.is(asItem()) || held.is(Content.chimesItem) || held.getItem() instanceof LineItem || held.getItem() instanceof UmbrellaItemBase) return InteractionResult.PASS;
        if (!level.isClientSide) {
            boolean open = !state.getValue(OPEN);
            List<BlockPos> row = row(level, pos, state);
            List<BlockState> before = row.stream().map(level::getBlockState).toList();
            changeRow(level, row, s -> s.setValue(OPEN, open));
            flap(level, pos, open);
            if (!open) SnowLoad.slideOff(level, row, before, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** There is room for one below each piece, unless something hangs there already. */
    private static InteractionResult hangLamp(BlockState state, Level level, BlockPos pos, Player player, ItemStack held) {
        Block below = level.getBlockState(pos.below()).getBlock();
        boolean used = state.getValue(LAMP) != Lamp.NONE;
        if (used || below instanceof WindChimesBlock || below instanceof HangingUmbrellaBlock) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(used ? "message.brollies.lantern_there" : "message.brollies.blocked"), true);
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(LAMP, Lamp.of(held)), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) held.shrink(1);
            level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static Lamp lamp(BlockState state) {
        return state.getValue(LAMP);
    }

    /** Where something light hangs, in pixels: from the middle of the block, and the height of the cloth there. Rolled up, that is close to the wall. */
    public static Vec3 hook(BlockState state) {
        if (state.getValue(OPEN)) return new Vec3(0, CLOTH, 0);
        Direction wall = state.getValue(FACING).getOpposite();
        double x = wall.getStepX();
        double z = wall.getStepZ();
        if (state.getValue(CORNER)) {
            x += wall.getClockWise().getStepX();
            z += wall.getClockWise().getStepZ();
        }
        return new Vec3(x * AT_WALL, ROLL, z * AT_WALL);
    }

    /** The awning comes from its loot table, and the lantern from here. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> out = new ArrayList<>(super.getDrops(state, params));
        if (state.getValue(LAMP) != Lamp.NONE) out.add(new ItemStack(state.getValue(LAMP).item()));
        return out;
    }

    /** Power anywhere in the row opens all of it. When the last power goes off, all of it closes. */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        if (level.isClientSide) return;
        BlockState now = level.getBlockState(pos);
        if (!now.is(this)) return;
        List<BlockPos> row = row(level, pos, now);
        boolean on = row.stream().anyMatch(level::hasNeighborSignal);
        if (on == now.getValue(POWERED)) return;
        List<BlockState> before = row.stream().map(level::getBlockState).toList();
        changeRow(level, row, s -> s.setValue(POWERED, on).setValue(OPEN, on));
        if (now.getValue(OPEN) != on) flap(level, pos, on);
        if (!on) SnowLoad.slideOff(level, row, before, null);
    }

    /** Keeps the snow that lies on it. */
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StandBlockEntity(pos, state);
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

    /** The awnings that go on where this one ends. */
    static List<BlockPos> beside(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> out = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (joins(state, side, level.getBlockState(pos.relative(side)))) out.add(pos.relative(side));
        }
        return out;
    }

    @Override
    protected ItemStack picked(BlockState state) {
        return Compat.coloured(asItem(), state.getValue(COLOR));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        // Seen in a mirror, left and right change places, and so do a corner's two directions.
        Bend bend = switch (state.getValue(BEND)) {
            case LEFT -> Bend.RIGHT;
            case RIGHT -> Bend.LEFT;
            case CORNER_LEFT -> Bend.CORNER_RIGHT;
            case CORNER_RIGHT -> Bend.CORNER_LEFT;
            default -> state.getValue(BEND);
        };
        return state.setValue(BEND, bend).setValue(FACING, mirror.mirror(state.getValue(CORNER) ? second(state) : state.getValue(FACING)));
    }
}

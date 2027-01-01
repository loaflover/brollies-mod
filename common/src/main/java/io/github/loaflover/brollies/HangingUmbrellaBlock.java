package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An open umbrella hung up by its tip, from a clothesline. It keeps the umbrella the same way the stand does.
 * There is no item for it: you hang up an umbrella and get that umbrella back.
 */
public class HangingUmbrellaBlock extends StandBlock implements Canopy {
    /** Hung from a clothesline, which is lower than the underside of a block. The line runs through the block above this one. */
    public static final BooleanProperty LINE = BooleanProperty.create("line");
    /** One of the glowing kinds from the Nether. */
    public static final BooleanProperty GLOWING = BooleanProperty.create("glowing");
    /** How much higher than its own block the tip is on a clothesline. */
    public static final double LINE_HEIGHT = 13 / 16.0;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 5, 0, 16, 11, 16), Block.box(4, 11, 4, 12, 14, 12), Block.box(7, 0, 7, 9, 16, 9));
    private static final VoxelShape SHAPE_ON_LINE = SHAPE.move(0, LINE_HEIGHT, 0);

    public HangingUmbrellaBlock() {
        // forceSolidOn makes it count for the height map, so rain visibly stops on it. People still walk through the handle.
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL)
                .noOcclusion().noCollission().forceSolidOn().noLootTable().pushReaction(PushReaction.DESTROY)
                .lightLevel(s -> s.getValue(GLOWING) ? 12 : 0));
        registerDefaultState(stateDefinition.any().setValue(LINE, false).setValue(GLOWING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LINE, GLOWING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(LINE) ? SHAPE_ON_LINE : SHAPE;
    }

    /** Its own column and the four beside it, like an umbrella in someone's hand. */
    @Override
    public boolean covers(BlockState state, int dx, int dz) {
        return dx == 0 || dz == 0;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(LINE)) return level.getBlockState(pos.above()).getBlock() instanceof ClotheslineBlock;
        // Before version 1.7.0 they could hang from ceilings and strings as well. Those stay up.
        return WindChimesBlock.canHangBelow(level, pos.above());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.UP && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** Someone clicked something with an umbrella. Hangs it up if that was a clothesline with nothing on it there. */
    static InteractionResult hang(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos line = context.getClickedPos();
        if (player == null) return InteractionResult.PASS;
        if (!(level.getBlockState(line).getBlock() instanceof ClotheslineBlock)) {
            boolean once = context.getClickedFace() == Direction.DOWN && WindChimesBlock.canHangBelow(level, line) || level.getBlockState(line).is(Blocks.TRIPWIRE);
            if (once && !level.isClientSide) player.displayClientMessage(Component.translatable("message.brollies.only_clothesline"), true);
            return InteractionResult.PASS;
        }
        BlockPos pos = line.below();
        ItemStack held = context.getItemInHand();
        if (!player.mayUseItemAt(pos, Direction.DOWN, held)) return InteractionResult.PASS;
        if (!level.isInWorldBounds(pos) || !level.getBlockState(pos).isAir() || level.getBlockState(line).getValue(ClotheslineBlock.USED)) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.brollies.blocked"), true);
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            boolean glowing = held.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind.isNether();
            level.setBlock(pos, Content.hanging.defaultBlockState().setValue(LINE, true).setValue(GLOWING, glowing), Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof StandBlockEntityBase stored) {
                ItemStack hung = player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1);
                UmbrellaItemBase.setOpen(hung, true); // here they always hang open
                stored.add(hung);
                Goals.hungUp(player);
            }
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
        return takeDown(level, pos, player, hand);
    }

    /** An empty hand takes down what hangs here, and the block that held it goes too. */
    static InteractionResult takeDown(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty() || !player.mayBuild()) return InteractionResult.PASS;
        if (!(level.getBlockEntity(pos) instanceof StandBlockEntityBase stored) || stored.umbrellas().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            player.setItemInHand(hand, stored.takeLast());
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemStack picked(BlockGetter level, BlockPos pos) {
        return stored(level, pos);
    }

    static ItemStack stored(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof StandBlockEntityBase stored && !stored.umbrellas().isEmpty()
                ? stored.umbrellas().get(0).copy() : ItemStack.EMPTY;
    }

    @Override
    public Vec3 edge(BlockState state, RandomSource random) {
        return Canopy.around(random, 0.85, state.getValue(LINE) ? 0.3 + LINE_HEIGHT : 0.3);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }
}

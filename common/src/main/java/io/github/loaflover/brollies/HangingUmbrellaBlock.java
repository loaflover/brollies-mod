package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An open umbrella hung up by its tip. It keeps the umbrella the same way the stand does.
 * There is no item for it: you hang up an umbrella and get that umbrella back.
 */
public class HangingUmbrellaBlock extends StandBlock implements Canopy {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 5, 0, 16, 11, 16), Block.box(4, 11, 4, 12, 14, 12), Block.box(7, 0, 7, 9, 16, 9));

    public HangingUmbrellaBlock() {
        // forceSolidOn makes it count for the height map, so rain visibly stops on it. People still walk through the handle.
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F).sound(SoundType.WOOL)
                .noOcclusion().noCollission().forceSolidOn().noLootTable().pushReaction(PushReaction.DESTROY));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Its own column and the four beside it, like an umbrella in someone's hand. */
    @Override
    public boolean covers(BlockState state, int dx, int dz) {
        return dx == 0 || dz == 0;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return WindChimesBlock.canHangBelow(level, pos.above());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.UP && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** Someone clicked something with an umbrella. Hangs it up if that was the underside of a block, or a string. */
    static InteractionResult hang(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos holder = context.getClickedPos();
        boolean underside = context.getClickedFace() == Direction.DOWN || level.getBlockState(holder).is(Blocks.TRIPWIRE);
        BlockPos pos = holder.below();
        BlockState state = Content.hanging.defaultBlockState();
        if (!underside || player == null || !level.isInWorldBounds(pos) || !level.getBlockState(pos).isAir()
                || !state.canSurvive(level, pos) || !player.mayUseItemAt(pos, Direction.DOWN, context.getItemInHand())) return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack held = context.getItemInHand();
            level.setBlock(pos, state, Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof StandBlockEntityBase stored) {
                stored.add(player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1));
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
        return Canopy.around(random, 0.85, 0.3);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }
}

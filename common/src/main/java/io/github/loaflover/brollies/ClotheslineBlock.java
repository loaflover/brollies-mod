package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One piece of armour per block hangs here, or an umbrella below it. The armour is kept the same way as an umbrella in the stand. */
public class ClotheslineBlock extends StandBlock {
    /** Whether something hangs here. Shows the pegs, and makes the space below the line clickable. */
    public static final BooleanProperty USED = BooleanProperty.create("used");
    /** Leather armour. The "any_armor" setting allows everything else that is armour. */
    public static final TagKey<Item> CLOTHES = TagKey.create(Registries.ITEM, Brollies.id("clothes"));
    private static final VoxelShape EMPTY_X = Block.box(0, 11, 6, 16, 15, 10);
    private static final VoxelShape EMPTY_Z = Block.box(6, 11, 0, 10, 15, 16);
    private static final VoxelShape USED_X = Block.box(0, 0, 5, 16, 15, 11);
    private static final VoxelShape USED_Z = Block.box(5, 0, 0, 11, 15, 16);

    public ClotheslineBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.2F).sound(SoundType.WOOL)
                .noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));
        registerDefaultState(Lines.defaults(stateDefinition.any()).setValue(USED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        Lines.properties(builder);
        builder.add(USED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean alongX = state.getValue(Lines.AXIS) == Direction.Axis.X;
        return state.getValue(USED) ? alongX ? USED_X : USED_Z : alongX ? EMPTY_X : EMPTY_Z;
    }

    public static boolean canHang(ItemStack stack) {
        return stack.is(CLOTHES) || Config.anyArmor && stack.getItem() instanceof ArmorItem;
    }

    /** Armour goes on the line, and changes places with what hangs there. An empty hand takes it off. */
    @Override
    protected InteractionResult interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!(level.getBlockEntity(pos) instanceof StandBlockEntityBase line) || !player.mayBuild()) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        boolean used = !line.umbrellas().isEmpty();
        if (!held.isEmpty() && !canHang(held)) {
            if (!(held.getItem() instanceof ArmorItem)) return InteractionResult.PASS;
            // The player's own game does not know the server's setting, so it leaves the answer to the server.
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.brollies.only_leather"), true);
            return InteractionResult.CONSUME;
        }
        boolean umbrella = level.getBlockState(pos.below()).getBlock() instanceof HangingUmbrellaBlock;
        if (held.isEmpty() && !used) return umbrella ? HangingUmbrellaBlock.takeDown(level, pos.below(), player, hand) : InteractionResult.PASS;
        if (!used && umbrella) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.brollies.blocked"), true);
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            ItemStack out = used ? line.takeLast() : ItemStack.EMPTY;
            if (!held.isEmpty()) {
                line.add(held.copyWithCount(1));
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
            if (player.getItemInHand(hand).isEmpty()) player.setItemInHand(hand, out);
            else if (!out.isEmpty() && !player.getInventory().add(out)) player.drop(out, false);
            level.setBlock(pos, level.getBlockState(pos).setValue(USED, !line.umbrellas().isEmpty()), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, line.umbrellas().isEmpty() ? 0.9F : 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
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

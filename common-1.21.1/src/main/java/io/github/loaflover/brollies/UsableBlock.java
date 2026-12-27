package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** A plain block that reacts to a right click. The game asks this in a different way in each version. */
public abstract class UsableBlock extends Block {
    protected UsableBlock(Properties properties) {
        super(properties);
    }

    protected abstract InteractionResult clicked(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand);

    /** What the pick block key gives. */
    protected ItemStack picked(BlockState state) {
        return new ItemStack(this);
    }

    /** Just before a player breaks it. */
    protected void brokenBy(Level level, BlockPos pos, BlockState state, Player player) {}

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        brokenBy(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        return clicked(state, level, pos, player, hand).consumesAction()
                ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return picked(state);
    }

    /** Whether animals and monsters have to walk around it. If not, they may get stuck at anything higher than a step. */
    protected boolean isInTheWay() {
        return false;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return !isInTheWay() && super.isPathfindable(state, type);
    }
}

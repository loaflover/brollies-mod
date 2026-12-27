package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        brokenBy(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return clicked(state, level, pos, player, hand);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return picked(state);
    }

    /** Whether animals and monsters have to walk around it. If not, they may get stuck at anything higher than a step. */
    protected boolean isInTheWay() {
        return false;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return !isInTheWay() && super.isPathfindable(state, level, pos, type);
    }
}

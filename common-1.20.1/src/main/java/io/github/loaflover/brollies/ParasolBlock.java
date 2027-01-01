package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

public class ParasolBlock extends ParasolBlockBase {
    public ParasolBlock() {
        this(MapColor.WOOL, SoundType.WOOL, 0);
    }

    protected ParasolBlock(MapColor onMaps, SoundType sound, int glow) {
        super(onMaps, sound, glow);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useOn(level, pos, player, hand);
        return result.consumesAction() || isTool(player.getItemInHand(hand)) ? result : toggle(level, pos, player);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return picked(state);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        removeQuietly(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    /** The game takes everything that is not a full block for a free way, and then animals and monsters get stuck at the pole. */
    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
}

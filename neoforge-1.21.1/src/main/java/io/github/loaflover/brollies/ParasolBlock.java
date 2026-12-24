package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ParasolBlock extends ParasolBlockBase {
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        removeBottomQuietly(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }
}

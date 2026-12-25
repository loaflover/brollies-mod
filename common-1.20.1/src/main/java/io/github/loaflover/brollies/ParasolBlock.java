package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class ParasolBlock extends ParasolBlockBase {
    public ParasolBlock() {
        this(MapColor.WOOL, SoundType.WOOL);
    }

    protected ParasolBlock(MapColor onMaps, SoundType sound) {
        super(onMaps, sound);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = useOn(level, pos, player, hand);
        // A stick or a dye that changes nothing should not close it by surprise.
        ItemStack held = player.getItemInHand(hand);
        return result.consumesAction() || held.is(Items.STICK) || held.getItem() instanceof DyeItem ? result : toggle(level, pos);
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
}

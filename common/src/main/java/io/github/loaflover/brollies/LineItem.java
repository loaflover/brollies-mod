package io.github.loaflover.brollies;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/** Placed as a whole line at once. */
public class LineItem extends DescribedBlockItem {
    public LineItem(Block block, String description) {
        super(block, description);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return Lines.hang(context, getBlock());
    }
}

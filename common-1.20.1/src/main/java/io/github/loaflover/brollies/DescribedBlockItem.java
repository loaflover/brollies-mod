package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class DescribedBlockItem extends BlockItem {
    private final String description;

    public DescribedBlockItem(Block block, String description) {
        super(block, new Item.Properties());
        this.description = description;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Patina.name(stack, super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(Component.translatable(description).withStyle(ChatFormatting.GRAY));
        if (getBlock() instanceof ParasolBlockBase || getBlock() instanceof AwningBlock || this instanceof LineItem) {
            lines.add(Component.translatable(description + ".more").withStyle(ChatFormatting.GRAY));
        }
    }
}

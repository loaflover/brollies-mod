package io.github.loaflover.brollies;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class DescribedBlockItem extends BlockItem {
    private final String description;

    public DescribedBlockItem(Block block, String description) {
        super(block, Ids.item().useBlockDescriptionPrefix());
        this.description = description;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Patina.name(stack, super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        lines.accept(Component.translatable(description).withStyle(ChatFormatting.GRAY));
        if (getBlock() instanceof ParasolBlockBase || getBlock() instanceof AwningBlock || this instanceof LineItem) {
            lines.accept(Component.translatable(description + ".more").withStyle(ChatFormatting.GRAY));
        }
    }
}

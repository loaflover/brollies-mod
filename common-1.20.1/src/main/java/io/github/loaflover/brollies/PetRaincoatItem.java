package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Dyed and washed like leather, only yellow to begin with. What it does is in PetCoat. */
public class PetRaincoatItem extends Item implements DyeableLeatherItem {
    public PetRaincoatItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public int getColor(ItemStack stack) {
        return hasCustomColor(stack) ? DyeableLeatherItem.super.getColor(stack) : RainOutfit.YELLOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(Component.translatable("tooltip.brollies.pet_raincoat").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.brollies.pet_raincoat.more").withStyle(ChatFormatting.GRAY));
    }
}

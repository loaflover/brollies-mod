package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Dyed and washed like leather, only yellow to begin with (see DyedItemColorMixin). What it does is in PetCoat. */
public class PetRaincoatItem extends Item {
    public PetRaincoatItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.brollies.pet_raincoat").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.brollies.pet_raincoat.more").withStyle(ChatFormatting.GRAY));
    }
}

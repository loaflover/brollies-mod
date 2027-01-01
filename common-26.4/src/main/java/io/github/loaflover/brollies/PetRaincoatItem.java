package io.github.loaflover.brollies;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Dyed and washed like leather, only yellow to begin with (see Compat). What it does is in PetCoat. */
public class PetRaincoatItem extends Item {
    public PetRaincoatItem() {
        super(Ids.item("pet_raincoat").stacksTo(1).dispensed(DispenserUse.FILE));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        lines.accept(Component.translatable("tooltip.brollies.pet_raincoat").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("tooltip.brollies.pet_raincoat.more").withStyle(ChatFormatting.GRAY));
    }
}

package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class UmbrellaItem extends UmbrellaItemBase {
    public UmbrellaItem(UmbrellaKind kind) {
        super(kind);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines::add);
    }
}

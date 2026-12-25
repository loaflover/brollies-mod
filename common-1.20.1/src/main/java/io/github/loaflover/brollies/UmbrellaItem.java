package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class UmbrellaItem extends UmbrellaItemBase {
    public UmbrellaItem(UmbrellaKind kind) {
        super(kind);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines::add);
    }
}

package io.github.loaflover.brollies;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class UmbrellaItem extends UmbrellaItemBase {
    public UmbrellaItem(UmbrellaKind kind) {
        super(kind);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return switch (used(level, player, hand)) {
            case DONE -> InteractionResult.SUCCESS;
            case AGAIN -> InteractionResult.CONSUME;
            case NOTHING -> super.use(level, player, hand);
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines);
    }

    /** Fabric's hook against the dipping hand has another name here than in 1.20.1. */
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack before, ItemStack after) {
        return false;
    }
}

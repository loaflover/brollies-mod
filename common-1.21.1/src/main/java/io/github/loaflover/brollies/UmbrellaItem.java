package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class UmbrellaItem extends UmbrellaItemBase {
    public UmbrellaItem(UmbrellaKind kind) {
        super(kind);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return switch (used(level, player, hand)) {
            case DONE -> InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
            case AGAIN -> InteractionResultHolder.consume(player.getItemInHand(hand));
            case NOTHING -> super.use(level, player, hand);
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        addTooltip(stack, lines::add);
    }

    /** Fabric's hook against the dipping hand has another name here than in 1.20.1. */
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack before, ItemStack after) {
        return false;
    }
}

package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Use it, and it is lit and flies away. */
public class SkyLanternItem extends Item {
    private static final int PAUSE = 8;

    public SkyLanternItem() {
        super(new Item.Properties());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) {
            SkyLanternBase.release(level, player, Compat.stripes(held));
            if (!player.getAbilities().instabuild) held.shrink(1);
        }
        player.getCooldowns().addCooldown(this, PAUSE);
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.brollies.sky_lantern").withStyle(ChatFormatting.GRAY));
    }
}

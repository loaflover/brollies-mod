package io.github.loaflover.brollies;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public abstract class UmbrellaItemBase extends Item {
    public final UmbrellaKind kind;

    protected UmbrellaItemBase(UmbrellaKind kind) {
        //#if old
        super(new Item.Properties().durability(kind.durability));
        //#else
        //$ super(kind.repairable(Ids.item(kind.id)).durability(kind.durability));
        //#endif
        this.kind = kind;
    }

    protected void addTooltip(ItemStack stack, Consumer<Component> lines) {
        Component pattern = UmbrellaPattern.describe(stack);
        if (pattern != null) lines.accept(pattern.copy().withStyle(ChatFormatting.GRAY));
        if (UmbrellaPattern.glows(stack)) lines.accept(Component.translatable("pattern.brollies.glows").withStyle(ChatFormatting.AQUA));
        lines.accept(Component.translatable("tooltip.brollies.shelter").withStyle(ChatFormatting.GRAY));
        switch (kind) {
            case WOOL -> lines.accept(Component.translatable("tooltip.brollies.umbrella").withStyle(ChatFormatting.GRAY));
            case PAPER -> lines.accept(Component.translatable("tooltip.brollies.paper_umbrella").withStyle(ChatFormatting.GRAY));
            case PHANTOM -> lines.accept(Component.translatable("tooltip.brollies.phantom_umbrella").withStyle(ChatFormatting.GRAY));
            case COPPER -> lines.accept(Component.translatable("tooltip.brollies.copper_umbrella").withStyle(ChatFormatting.RED));
            case RED_MUSHROOM, BROWN_MUSHROOM -> { }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return HangingUmbrellaBlock.hang(context);
    }

    //#if old
    @Override
    public boolean isValidRepairItem(ItemStack umbrella, ItemStack material) {
        return kind.repairedBy(material) || super.isValidRepairItem(umbrella, material);
    }
    //#endif

    // The next two are loader hooks (Forge/NeoForge and Fabric). They stop the hand
    // from dipping each time the umbrella loses a point of durability in the rain.
    // There is no @Override because each hook exists on only some of the loaders.

    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !before.is(after.getItem());
    }

    public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack before, ItemStack after) {
        return false;
    }
}

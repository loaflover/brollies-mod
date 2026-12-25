package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.DyedItemColor;

/** The few calls that differ between game versions. This is the 1.21.1 copy. */
public final class Compat {
    /** Undyed cloth: a soft off-white. */
    private static final int UNDYED = 0xF2EEE2;

    private Compat() {}

    public static Item umbrella(UmbrellaKind kind) {
        return new UmbrellaItem(kind); // the minecraft:dyeable item tag makes the wool one dyeable
    }

    public static ItemStack dyed(DyeColor colour) {
        return dyed(List.of(colour));
    }

    public static ItemStack dyed(List<DyeColor> colours) {
        return DyedItemColor.applyDyes(Content.stackOf(UmbrellaKind.WOOL), colours.stream().map(DyeItem::byColor).toList());
    }

    /** Red is what a parasol item is when nothing is written on it. */
    public static ItemStack parasol(DyeColor colour) {
        ItemStack stack = new ItemStack(Content.parasolItem);
        if (colour != DyeColor.RED) stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(ParasolBlockBase.COLOR, colour));
        return stack;
    }

    public static DyeColor parasolColour(ItemStack stack) {
        DyeColor colour = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(ParasolBlockBase.COLOR);
        return colour == null ? DyeColor.RED : colour;
    }

    public static int colour(ItemStack stack) {
        boolean wool = stack.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind == UmbrellaKind.WOOL;
        return DyedItemColor.getOrDefault(stack, wool ? UNDYED : 0xFFFFFF);
    }

    public static void damageHeld(LivingEntity holder, InteractionHand hand) {
        holder.getItemInHand(hand).hurtAndBreak(1, holder, LivingEntity.getSlotForHand(hand));
    }

    public static void washable(Item item, CauldronInteraction wash) {
        CauldronInteraction.WATER.map().put(item, wash);
    }
}

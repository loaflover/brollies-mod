package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The few calls that differ between game versions. This is the 1.20.1 copy. */
public final class Compat {
    /** Undyed cloth: a soft off-white. */
    private static final int UNDYED = 0xF2EEE2;

    private Compat() {}

    public static Item umbrella(UmbrellaKind kind) {
        return kind == UmbrellaKind.WOOL ? new Dyeable(kind) : new UmbrellaItem(kind);
    }

    public static ItemStack dyed(DyeColor colour) {
        return dyed(List.of(colour));
    }

    public static ItemStack dyed(List<DyeColor> colours) {
        return DyeableLeatherItem.dyeArmor(Content.stackOf(UmbrellaKind.WOOL), colours.stream().map(DyeItem::byColor).toList());
    }

    /** Red is what a parasol item is when nothing is written on it. */
    public static ItemStack parasol(DyeColor colour) {
        ItemStack stack = new ItemStack(Content.parasolItem);
        if (colour != DyeColor.RED) stack.getOrCreateTagElement(BlockItem.BLOCK_STATE_TAG).putString("color", colour.getName());
        return stack;
    }

    public static DyeColor parasolColour(ItemStack stack) {
        CompoundTag state = stack.getTagElement(BlockItem.BLOCK_STATE_TAG);
        return state == null ? DyeColor.RED : DyeColor.byName(state.getString("color"), DyeColor.RED);
    }

    public static int colour(ItemStack stack) {
        return stack.getItem() instanceof DyeableLeatherItem dyeable ? dyeable.getColor(stack) : 0xFFFFFF;
    }

    public static void damageHeld(LivingEntity holder, InteractionHand hand) {
        holder.getItemInHand(hand).hurtAndBreak(1, holder, e -> e.broadcastBreakEvent(hand));
    }

    public static void washable(Item item, CauldronInteraction wash) {
        CauldronInteraction.WATER.put(item, wash);
    }

    private static final class Dyeable extends UmbrellaItem implements DyeableLeatherItem {
        Dyeable(UmbrellaKind kind) {
            super(kind);
        }

        @Override
        public int getColor(ItemStack stack) {
            return hasCustomColor(stack) ? DyeableLeatherItem.super.getColor(stack) : UNDYED;
        }
    }
}

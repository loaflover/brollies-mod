package io.github.loaflover.brollies;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;

public enum UmbrellaKind {
    WOOL("umbrella", 360),
    PAPER("paper_umbrella", 48),
    COPPER("copper_umbrella", 720),
    PHANTOM("phantom_umbrella", 360),
    RED_MUSHROOM("red_shroombrella", 360),
    BROWN_MUSHROOM("brown_shroombrella", 360);

    /** Item id, and the stem of its model and texture names. */
    public final String id;
    /** Total wear. In steady rain an umbrella loses about one point every five seconds. */
    public final int durability;

    UmbrellaKind(String id, int durability) {
        this.id = id;
        this.durability = durability;
    }

    public boolean repairedBy(ItemStack stack) {
        return switch (this) {
            case WOOL -> stack.is(ItemTags.WOOL);
            case PAPER -> stack.is(Items.PAPER);
            case COPPER -> stack.is(Items.COPPER_INGOT);
            case PHANTOM -> stack.is(Items.PHANTOM_MEMBRANE);
            case RED_MUSHROOM -> stack.is(Items.RED_MUSHROOM);
            case BROWN_MUSHROOM -> stack.is(Items.BROWN_MUSHROOM);
        };
    }
}

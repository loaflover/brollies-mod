package io.github.loaflover.brollies;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;

public enum UmbrellaKind {
    WOOL("umbrella", 360),
    PAPER("paper_umbrella", 48),
    COPPER("copper_umbrella", 720),
    PHANTOM("phantom_umbrella", 360);

    /** Item id, and the stem of its model and texture names. */
    public final String id;
    /** Total wear. In steady rain an umbrella loses about one point every five seconds. */
    public final int durability;

    UmbrellaKind(String id, int durability) {
        this.id = id;
        this.durability = durability;
    }

    public boolean repairedBy(ItemStack stack) {
        if (this == WOOL) return stack.is(ItemTags.WOOL);
        Item material = this == PAPER ? Items.PAPER : this == COPPER ? Items.COPPER_INGOT : Items.PHANTOM_MEMBRANE;
        return stack.is(material);
    }
}

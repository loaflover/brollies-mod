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
    BROWN_MUSHROOM("brown_shroombrella", 360),
    CRIMSON_FUNGUS("crimson_shroombrella", 360),
    WARPED_FUNGUS("warped_shroombrella", 360);

    /** Item id, and the stem of its model and texture names. */
    public final String id;
    /** Total wear. In steady rain an umbrella loses about one point every five seconds. */
    public final int durability;

    UmbrellaKind(String id, int durability) {
        this.id = id;
        this.durability = durability;
    }

    /** The two from the Nether glow, and neither fire nor lava harms them. */
    public boolean isNether() {
        return this == CRIMSON_FUNGUS || this == WARPED_FUNGUS;
    }

    //#if old
    public boolean repairedBy(ItemStack stack) {
        return switch (this) {
            case WOOL -> stack.is(ItemTags.WOOL);
            case PAPER -> stack.is(Items.PAPER);
            case COPPER -> stack.is(Items.COPPER_INGOT);
            case PHANTOM -> stack.is(Items.PHANTOM_MEMBRANE);
            case RED_MUSHROOM -> stack.is(Items.RED_MUSHROOM);
            case BROWN_MUSHROOM -> stack.is(Items.BROWN_MUSHROOM);
            case CRIMSON_FUNGUS -> stack.is(Items.CRIMSON_FUNGUS);
            case WARPED_FUNGUS -> stack.is(Items.WARPED_FUNGUS);
        };
    }
    //#else
    //$ net.minecraft.world.item.Item.Properties repairable(net.minecraft.world.item.Item.Properties item) {
    //$     return switch (this) {
    //$         case WOOL -> item.repairable(ItemTags.WOOL);
    //$         case PAPER -> item.repairable(Items.PAPER);
    //$         case COPPER -> item.repairable(Items.COPPER_INGOT);
    //$         case PHANTOM -> item.repairable(Items.PHANTOM_MEMBRANE);
    //$         case RED_MUSHROOM -> item.repairable(Items.RED_MUSHROOM);
    //$         case BROWN_MUSHROOM -> item.repairable(Items.BROWN_MUSHROOM);
    //$         case CRIMSON_FUNGUS -> item.repairable(Items.CRIMSON_FUNGUS);
    //$         case WARPED_FUNGUS -> item.repairable(Items.WARPED_FUNGUS);
    //$     };
    //$ }
    //#endif
}

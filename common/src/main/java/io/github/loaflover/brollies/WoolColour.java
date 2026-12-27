package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

/** Coloured wool makes coloured umbrellas, parasols, awnings, towels and deck chairs, and a dye coloured lanterns. On umbrellas, mixed wool blends like dyes do. */
public final class WoolColour {
    private static final String SUFFIX = "_wool";

    private WoolColour() {}

    public static ItemStack apply(ItemStack result, Iterable<ItemStack> grid) {
        boolean striped = Content.isStriped(result);
        if (!striped && !result.is(Content.UMBRELLAS.get(UmbrellaKind.WOOL))) return result;
        List<DyeColor> colours = new ArrayList<>();
        for (ItemStack stack : grid) {
            DyeColor colour = result.is(Content.lanternItem) ? stack.getItem() instanceof DyeItem dye ? dye.getDyeColor() : null : of(stack);
            if (colour != null) colours.add(colour);
        }
        // Stripes cannot blend, so the wool in the middle decides.
        if (striped && !colours.isEmpty()) {
            ItemStack out = Compat.coloured(result.getItem(), colours.get(colours.size() / 2));
            out.setCount(result.getCount());
            return out;
        }
        if (striped) return result;
        // White wool is the plain umbrella, so the first one a player makes needs no dye.
        boolean plain = colours.stream().allMatch(c -> c == DyeColor.WHITE);
        return plain ? result : Compat.dyed(colours);
    }

    private static DyeColor of(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals("minecraft") || !id.getPath().endsWith(SUFFIX)) return null;
        return DyeColor.byName(id.getPath().substring(0, id.getPath().length() - SUFFIX.length()), null);
    }
}

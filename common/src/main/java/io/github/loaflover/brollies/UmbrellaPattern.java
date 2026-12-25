package io.github.loaflover.brollies;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A picture on a wool umbrella. An umbrella, a dye and the right thing make one; a new one replaces the old. */
public enum UmbrellaPattern {
    STRIPES, DOTS, RIM, CREEPER, FLOWERS, STARS;

    private static final String KEY = "brollies_pattern";
    private static final String COLOUR_KEY = "brollies_pattern_color";

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** The same things are listed in tools/make_data.py, for the recipes. */
    private boolean madeWith(ItemStack stack) {
        return switch (this) {
            case STRIPES -> stack.is(Items.STRING);
            case DOTS -> stack.is(Items.SLIME_BALL);
            case RIM -> stack.is(Items.LEATHER);
            case CREEPER -> stack.is(Items.GUNPOWDER);
            case FLOWERS -> stack.is(ItemTags.SMALL_FLOWERS);
            case STARS -> stack.is(Items.GLOWSTONE_DUST);
        };
    }

    public static UmbrellaPattern of(ItemStack umbrella) {
        String id = Compat.extra(umbrella).getString(KEY);
        if (id.isEmpty()) return null;
        for (UmbrellaPattern pattern : values()) if (pattern.id().equals(id)) return pattern;
        return null;
    }

    public static DyeColor colourOf(ItemStack umbrella) {
        return DyeColor.byName(Compat.extra(umbrella).getString(COLOUR_KEY), DyeColor.WHITE);
    }

    public ItemStack on(ItemStack umbrella, DyeColor colour) {
        ItemStack out = umbrella.copyWithCount(1);
        CompoundTag extra = Compat.extra(out).copy();
        extra.putString(KEY, id());
        extra.putString(COLOUR_KEY, colour.getName());
        Compat.setExtra(out, extra);
        return out;
    }

    public static void wash(ItemStack umbrella) {
        CompoundTag extra = Compat.extra(umbrella).copy();
        extra.remove(KEY);
        extra.remove(COLOUR_KEY);
        Compat.setExtra(umbrella, extra);
    }

    /** For example "Light Blue dots". */
    public static Component describe(ItemStack umbrella) {
        UmbrellaPattern pattern = of(umbrella);
        return pattern == null ? null : Component.translatable("pattern.brollies." + pattern.id(),
                Component.translatable("color.minecraft." + colourOf(umbrella).getName()));
    }

    /** The recipes are ordinary ones that give a plain umbrella. This turns that into the player's own, with the picture on it. */
    public static ItemStack craft(ItemStack result, Iterable<ItemStack> grid) {
        if (!result.is(Content.UMBRELLAS.get(UmbrellaKind.WOOL))) return result;
        ItemStack umbrella = null;
        DyeColor colour = null;
        UmbrellaPattern made = null;
        for (ItemStack stack : grid) {
            if (stack.is(result.getItem())) umbrella = stack;
            else if (stack.getItem() instanceof DyeItem dye) colour = dye.getDyeColor();
            else for (UmbrellaPattern pattern : values()) if (pattern.madeWith(stack)) made = pattern;
        }
        return umbrella == null || colour == null || made == null ? result : made.on(umbrella, colour);
    }
}

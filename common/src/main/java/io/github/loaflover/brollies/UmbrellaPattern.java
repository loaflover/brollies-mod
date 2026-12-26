package io.github.loaflover.brollies;

import java.util.List;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A picture on a wool umbrella. An umbrella, a dye and the right thing make one; a new one replaces the old.
 * The last four cannot be made: the wandering trader sometimes has one. A glow ink sac makes any of them glow.
 */
public enum UmbrellaPattern {
    STRIPES, DOTS, RIM, CREEPER, FLOWERS, STARS, HEARTS, MOON, FISH, LIGHTNING;

    public static final List<UmbrellaPattern> RARE = List.of(HEARTS, MOON, FISH, LIGHTNING);
    public static final List<UmbrellaPattern> CRAFTABLE = List.of(STRIPES, DOTS, RIM, CREEPER, FLOWERS, STARS);

    private static final String KEY = "brollies_pattern";
    private static final String COLOUR_KEY = "brollies_pattern_color";
    private static final String GLOW_KEY = "brollies_pattern_glow";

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
            case HEARTS, MOON, FISH, LIGHTNING -> false;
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

    public static boolean glows(ItemStack umbrella) {
        return Compat.extra(umbrella).getBoolean(GLOW_KEY);
    }

    public static ItemStack glowing(ItemStack umbrella) {
        ItemStack out = umbrella.copyWithCount(1);
        CompoundTag extra = Compat.extra(out).copy();
        extra.putBoolean(GLOW_KEY, true);
        Compat.setExtra(out, extra);
        return out;
    }

    /** What the wandering trader sells: one of the rare patterns in two different colours. */
    static ItemStack rare(RandomSource random) {
        DyeColor cloth = DyeColor.byId(random.nextInt(16));
        DyeColor picture = DyeColor.byId((cloth.getId() + 1 + random.nextInt(15)) % 16);
        ItemStack out = RARE.get(random.nextInt(RARE.size())).on(Compat.dyed(cloth), picture);
        return random.nextInt(4) == 0 ? glowing(out) : out;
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
        extra.remove(GLOW_KEY);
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
        boolean ink = false;
        for (ItemStack stack : grid) {
            if (stack.is(result.getItem())) umbrella = stack;
            else if (stack.getItem() instanceof DyeItem dye) colour = dye.getDyeColor();
            else if (stack.is(Items.GLOW_INK_SAC)) ink = true;
            else for (UmbrellaPattern pattern : values()) if (pattern.madeWith(stack)) made = pattern;
        }
        // Without a pattern there is nothing to glow, and then the recipe gives nothing.
        if (umbrella != null && ink) return of(umbrella) == null || glows(umbrella) ? ItemStack.EMPTY : glowing(umbrella);
        return umbrella == null || colour == null || made == null ? result : made.on(umbrella, colour);
    }
}

package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.ParasolBlockBase;
import io.github.loaflover.brollies.ParasolColours;
import io.github.loaflover.brollies.Patina;
import io.github.loaflover.brollies.RainOutfit;
import io.github.loaflover.brollies.StringLightsBlock;
import io.github.loaflover.brollies.UmbrellaItemBase;
import io.github.loaflover.brollies.UmbrellaKind;
import io.github.loaflover.brollies.UmbrellaPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Each umbrella has three looks: a flat icon of an open one, an open 3D model and a closed 3D model, which is its own icon.
 * The item's JSON lists the last two as overrides on the "brollies:pose" number, and this
 * class sets that number while it asks for one of them. Render thread only.
 */
public final class UmbrellaModels {
    public static final ResourceLocation PROPERTY = Brollies.id("pose");
    /** Which pattern: 0 for none, then a tenth more for each. */
    public static final ResourceLocation PATTERN = Brollies.id("pattern");
    /** How green copper is: 0 for new, then a tenth more for each step. */
    public static final ResourceLocation COPPER = Brollies.id("weathering");
    public static final float OPEN = 0.5F;
    public static final float CLOSED = 1.0F;
    /** Closed in a slot or an item frame, where some are drawn in another way. */
    private static final float CLOSED_ICON = 0.75F;

    private static final int[] PATTERN_COLOURS = new int[DyeColor.values().length];

    static {
        for (DyeColor colour : DyeColor.values()) PATTERN_COLOURS[colour.getId()] = 0xFF000000 | Compat.dyeColour(colour);
    }

    /** The tint index of everything that belongs to a pattern. */
    public static final int PATTERN_TINT = 2;
    /** From this tint index on: the light and the shadow on the icon of a shroombrella, as in tools/make_models.py. */
    private static final int FIRST_SHADE = 3;
    private static final int[] SHADES = {0xFFFFFFFF, 0xFFE0E0E0, 0xFFB8B8B8, 0xFF949494};

    private static float pose;

    private UmbrellaModels() {}

    /** The value of the "brollies:pose" item property. Closed ones look closed in menus too. */
    public static float pose(ItemStack stack) {
        return pose == 0 && stack.getItem() instanceof UmbrellaItemBase && !UmbrellaItemBase.isOpen(stack) ? CLOSED_ICON : pose;
    }

    public static boolean glows(ItemStack stack) {
        return stack.is(Content.UMBRELLAS.get(UmbrellaKind.WOOL)) && UmbrellaPattern.glows(stack);
    }

    /** The bulbs of string lights: warm unless dyed, and dark when they are off. */
    public static int bulbTint(BlockState state, int bulb) {
        if (bulb < 0 || bulb >= StringLightsBlock.BULBS) return -1;
        DyeColor colour = StringLightsBlock.colourOf(state, bulb);
        int rgb = colour == DyeColor.WHITE ? state.is(Content.lights) ? 0xFFDF9A : 0xFFF0D2
                : colour == DyeColor.GREEN ? 0x3F9F38 : Compat.dyeColour(colour); // green dye is olive, and no lamp is
        return state.getValue(StringLightsBlock.LIT) ? shining(rgb) : 0xFF000000 | (rgb >> 2 & 0x3F3F3F) + 0x101010;
    }

    /** As bright as the colour gets, and a little to white. */
    private static int shining(int rgb) {
        int most = Math.max(rgb & 0xFF, Math.max(rgb >> 8 & 0xFF, rgb >> 16 & 0xFF));
        float more = Math.min(2, 245F / most);
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int part = Math.min(255, (int) ((rgb >> shift & 0xFF) * more));
            out |= part + (255 - part) / 8 << shift;
        }
        return out;
    }

    /** Part of the way to white, because light looks paler than paint. */
    private static int paler(int rgb) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int part = rgb >> shift & 0xFF;
            out |= part + (255 - part) * 2 / 5 << shift;
        }
        return out;
    }

    /** The value of the "brollies:pattern" item property. */
    public static float pattern(ItemStack stack) {
        UmbrellaPattern pattern = UmbrellaPattern.of(stack);
        return pattern == null ? 0 : (pattern.ordinal() + 1) / 10F;
    }

    /** The value of the "brollies:weathering" item property. */
    public static float weathering(ItemStack stack) {
        return Patina.stage(stack).ordinal() / 10F;
    }

    public static BakedModel posed(BakedModel icon, ItemStack stack, float wanted) {
        pose = wanted;
        try {
            BakedModel model = icon.getOverrides().resolve(icon, stack, (ClientLevel) null, null, 0);
            return model == null ? icon : model;
        } finally {
            pose = 0;
        }
    }

    public static BakedModel forContext(BakedModel model, ItemStack stack, ItemDisplayContext context) {
        boolean hat = stack.is(RainOutfit.Piece.HAT.item());
        if (!(stack.getItem() instanceof UmbrellaItemBase) && !(hat && context == ItemDisplayContext.HEAD)) return model;
        return switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, HEAD, GROUND ->
                    // Not the given model: that can be the icon of one pattern already, which knows no poses.
                    posed(Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack), stack,
                            context == ItemDisplayContext.HEAD || UmbrellaItemBase.isOpen(stack) ? OPEN : CLOSED);
            default -> model;
        };
    }

    public static int parasolTint(ItemStack stack, int index) {
        return index == 1 ? ParasolColours.of(Compat.stripes(stack)) : -1;
    }

    public static int parasolTint(BlockState state) {
        return ParasolColours.of(state.getValue(ParasolBlockBase.COLOR));
    }

    /** The cloth (tint 0) takes the dye colour, and the pattern on it (tint 2) its own. */
    public static int tint(ItemStack stack, int index) {
        if (index == PATTERN_TINT) {
            int colour = PATTERN_COLOURS[UmbrellaPattern.colourOf(stack).getId()];
            return UmbrellaPattern.glows(stack) ? paler(colour) : colour;
        }
        if (index >= FIRST_SHADE && index < FIRST_SHADE + SHADES.length) return SHADES[index - FIRST_SHADE];
        return index == 0 ? 0xFF000000 | Compat.colour(stack) : -1;
    }
}

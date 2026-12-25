package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.ParasolBlockBase;
import io.github.loaflover.brollies.ParasolColours;
import io.github.loaflover.brollies.UmbrellaItemBase;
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
 * Each umbrella has three looks: a flat icon, an open 3D model and a closed 3D model.
 * The item's JSON lists the last two as overrides on the "brollies:pose" number, and this
 * class sets that number while it asks for one of them. Render thread only.
 */
public final class UmbrellaModels {
    public static final ResourceLocation PROPERTY = Brollies.id("pose");
    /** Which pattern: 0 for none, then a tenth more for each. */
    public static final ResourceLocation PATTERN = Brollies.id("pattern");
    public static final float OPEN = 0.5F;
    public static final float CLOSED = 1.0F;

    private static final int[] PATTERN_COLOURS = new int[DyeColor.values().length];

    static {
        for (DyeColor colour : DyeColor.values()) PATTERN_COLOURS[colour.getId()] = 0xFF000000 | Compat.dyeColour(colour);
    }

    private static float pose;

    private UmbrellaModels() {}

    /** The value of the "brollies:pose" item property. */
    public static float currentPose() {
        return pose;
    }

    /** The value of the "brollies:pattern" item property. */
    public static float pattern(ItemStack stack) {
        UmbrellaPattern pattern = UmbrellaPattern.of(stack);
        return pattern == null ? 0 : (pattern.ordinal() + 1) / 10F;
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
        if (!(stack.getItem() instanceof UmbrellaItemBase)) return model;
        return switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, HEAD ->
                    // Not the given model: that can be the icon of one pattern already, which knows no poses.
                    posed(Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack), stack, OPEN);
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
        if (index == 2) return PATTERN_COLOURS[UmbrellaPattern.colourOf(stack).getId()];
        return index == 0 ? 0xFF000000 | Compat.colour(stack) : -1;
    }
}

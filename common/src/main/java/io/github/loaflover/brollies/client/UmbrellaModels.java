package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.ParasolBlockBase;
import io.github.loaflover.brollies.ParasolColours;
import io.github.loaflover.brollies.UmbrellaItemBase;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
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
    public static final float OPEN = 0.5F;
    public static final float CLOSED = 1.0F;

    private static float pose;

    private UmbrellaModels() {}

    /** The value of the "brollies:pose" item property. */
    public static float currentPose() {
        return pose;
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
                    posed(model, stack, OPEN);
            default -> model;
        };
    }

    public static int parasolTint(ItemStack stack, int index) {
        return index == 1 ? ParasolColours.of(Compat.parasolColour(stack)) : -1;
    }

    public static int parasolTint(BlockState state) {
        return ParasolColours.of(state.getValue(ParasolBlockBase.COLOR));
    }

    /** Only the cloth (tint 0) takes the dye colour. */
    public static int tint(ItemStack stack, int index) {
        return index == 0 ? 0xFF000000 | Compat.colour(stack) : -1;
    }
}

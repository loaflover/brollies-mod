package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.PetCoat;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;

/** Draws the raincoat on a cat or wolf: the cloth in its colour, and then what is never dyed. */
public class PetCoatLayer<T extends TamableAnimal, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private final M coat;
    private final ResourceLocation cloth;
    private final ResourceLocation trim;

    private PetCoatLayer(RenderLayerParent<T, M> parent, M coat, ResourceLocation cloth, ResourceLocation trim) {
        super(parent);
        this.coat = coat;
        this.cloth = cloth;
        this.trim = trim;
    }

    public static PetCoatLayer<Wolf, WolfModel<Wolf>> wolf(RenderLayerParent<Wolf, WolfModel<Wolf>> parent) {
        return new PetCoatLayer<>(parent, new WolfModel<>(PetCoatModel.wolf()), PetCoatModel.WOLF, PetCoatModel.WOLF_TRIM);
    }

    public static PetCoatLayer<Cat, CatModel<Cat>> cat(RenderLayerParent<Cat, CatModel<Cat>> parent) {
        return new PetCoatLayer<>(parent, new CatModel<>(PetCoatModel.cat()), PetCoatModel.CAT, PetCoatModel.CAT_TRIM);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T pet, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        ItemStack worn = PetCoat.of(pet);
        if (worn.isEmpty() || pet.isInvisible()) return;
        getParentModel().copyPropertiesTo(coat);
        coat.prepareMobModel(pet, limbSwing, limbSwingAmount, partialTick);
        coat.setupAnim(pet, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        int overlay = LivingEntityRenderer.getOverlayCoords(pet, 0);
        Tinted.draw(coat, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(cloth)), light, overlay, 0xFF000000 | Compat.colour(worn));
        Tinted.draw(coat, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(trim)), light, overlay, -1);
    }
}

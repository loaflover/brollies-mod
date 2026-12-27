package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.WolfModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Draws the raincoat on a cat or wolf: the cloth in its colour, and then what is never dyed. */
public class PetCoatLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final EntityModel<S> coat;
    private final Identifier cloth;
    private final Identifier trim;

    private PetCoatLayer(RenderLayerParent<S, M> parent, EntityModel<S> coat, Identifier cloth, Identifier trim) {
        super(parent);
        this.coat = coat;
        this.cloth = cloth;
        this.trim = trim;
    }

    public static PetCoatLayer<WolfRenderState, WolfModel> wolf(RenderLayerParent<WolfRenderState, WolfModel> parent) {
        return new PetCoatLayer<>(parent, new AdultWolfModel(PetCoatModel.wolf()), PetCoatModel.WOLF, PetCoatModel.WOLF_TRIM);
    }

    public static PetCoatLayer<CatRenderState, AbstractFelineModel<CatRenderState>> cat(RenderLayerParent<CatRenderState, AbstractFelineModel<CatRenderState>> parent) {
        return new PetCoatLayer<>(parent, new AdultCatModel(PetCoatModel.cat()), PetCoatModel.CAT, PetCoatModel.CAT_TRIM);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, S pet, float headYaw, float headPitch) {
        int colour = ((Dressed) pet).brollies$coat();
        if (colour == 0 || pet.isInvisible || pet.isBaby) return;
        int overlay = LivingEntityRenderer.getOverlayCoords(pet, 0);
        // After the animal, its collar and its armour
        out.order(3).submitModel(coat, pet, pose, RenderTypes.entityCutout(cloth), light, overlay, colour, null, pet.outlineColor);
        out.order(4).submitModel(coat, pet, pose, RenderTypes.entityCutout(trim), light, overlay, -1, null, pet.outlineColor);
    }
}

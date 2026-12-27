package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.monster.illager.AbstractIllager;

/** Witches and illagers cross their arms, and then the game shows nothing that they hold. This shows their umbrella. */
public class HeldUmbrellaLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    public HeldUmbrellaLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, S mob, float headYaw, float headPitch) {
        ItemStackRenderState umbrella = ((Dressed) mob).brollies$held();
        if (umbrella == null || umbrella.isEmpty() || mob.isInvisible) return;
        if (mob instanceof IllagerRenderState illager && illager.armPose != AbstractIllager.IllagerArmPose.CROSSED) return;
        VillagerUmbrellaLayer.draw(umbrella, pose, out, light, mob.outlineColor);
    }
}

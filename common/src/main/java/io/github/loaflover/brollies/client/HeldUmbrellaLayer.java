package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractIllager;

/** Witches and illagers cross their arms, and then the game shows nothing that they hold. This shows their umbrella. */
public class HeldUmbrellaLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public HeldUmbrellaLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T mob, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (mob.isInvisible() || !Shelter.isUmbrella(mob, InteractionHand.OFF_HAND)) return;
        if (mob instanceof AbstractIllager illager && illager.getArmPose() != AbstractIllager.IllagerArmPose.CROSSED) return;
        VillagerUmbrellaLayer.draw(mob.getOffhandItem(), pose, buffers, light);
    }
}

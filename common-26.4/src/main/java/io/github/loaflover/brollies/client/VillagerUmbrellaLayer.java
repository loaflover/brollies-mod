package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Draws an umbrella on villagers and wandering traders while rain falls on them.
 * It is a picture only. No item ever exists, so there is nothing to lose, copy, drop or trade.
 */
public class VillagerUmbrellaLayer<M extends EntityModel<VillagerRenderState>> extends RenderLayer<VillagerRenderState, M> {
    public VillagerUmbrellaLayer(RenderLayerParent<VillagerRenderState, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, VillagerRenderState villager, float headYaw, float headPitch) {
        ItemStackRenderState umbrella = ((RainyVillager) villager).brollies$umbrella();
        if (umbrella.isEmpty()) return;
        pose.pushPose();
        if (villager.isBaby) { // half as big, measured from the feet, and kept out of its big face
            pose.translate(-0.1F, 1.501F, -0.1F);
            pose.scale(0.5F, 0.5F, 0.5F);
            pose.translate(0, -1.501F, 0);
        }
        draw(umbrella, pose, out, light, villager.outlineColor);
        pose.popPose();
    }

    /** Gripped by the crossed arms, off to one side so the pole misses the nose, and leaning back over the head. */
    static void draw(ItemStackRenderState umbrella, PoseStack pose, SubmitNodeCollector out, int light, int outline) {
        pose.pushPose();
        pose.translate(-0.2F, -0.2F, -0.44F);
        pose.rotateDegrees(Axis.XP, 188); // model space here is upside down, hence the half turn
        pose.rotateDegrees(Axis.ZP, -8);
        umbrella.submit(pose, out, light, OverlayTexture.NO_OVERLAY, outline);
        pose.popPose();
    }
}

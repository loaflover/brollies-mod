package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.SkyLantern;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SkyLanternRenderer extends EntityRenderer<SkyLantern> {
    public SkyLanternRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SkyLantern lantern, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float strength = lantern.strength(partialTick);
        if (strength <= 0) return;
        int tint = SkyLanternModel.tint(lantern, strength);
        pose.pushPose();
        SkyLanternModel.place(pose, lantern.tickCount + partialTick, lantern.own(), strength);
        Tinted.draw(SkyLanternModel.ROOT, pose, buffers.getBuffer(RenderType.entityTranslucent(SkyLanternModel.PAPER)), SkyLanternModel.FULL_LIGHT, OverlayTexture.NO_OVERLAY, tint);
        Tinted.draw(SkyLanternModel.ROOT, pose, buffers.getBuffer(RenderType.entityTranslucent(SkyLanternModel.FLAME)), SkyLanternModel.FULL_LIGHT, OverlayTexture.NO_OVERLAY, tint | 0xFFFFFF);
        pose.popPose();
        super.render(lantern, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SkyLantern lantern) {
        return SkyLanternModel.PAPER;
    }
}

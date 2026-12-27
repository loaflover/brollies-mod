package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.SkyLantern;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class SkyLanternRenderer extends EntityRenderer<SkyLantern, SkyLanternRenderer.State> {
    public static class State extends EntityRenderState {
        private float strength;
        private int own;
        private int tint;
    }

    public SkyLanternRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SkyLantern lantern, State state, float partialTick) {
        super.extractRenderState(lantern, state, partialTick);
        state.strength = lantern.strength(partialTick);
        state.own = lantern.own();
        state.tint = SkyLanternModel.tint(lantern, state.strength);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        if (state.strength <= 0) return;
        pose.pushPose();
        SkyLanternModel.place(pose, state.ageInTicks, state.own, state.strength);
        out.submitModelPart(SkyLanternModel.ROOT, pose, RenderTypes.entityTranslucent(SkyLanternModel.PAPER), SkyLanternModel.FULL_LIGHT, OverlayTexture.NO_OVERLAY, null, state.tint);
        out.order(1).submitModelPart(SkyLanternModel.ROOT, pose, RenderTypes.entityTranslucent(SkyLanternModel.FLAME), SkyLanternModel.FULL_LIGHT, OverlayTexture.NO_OVERLAY, null, state.tint | 0xFFFFFF);
        pose.popPose();
        super.submit(state, pose, out, camera);
    }
}

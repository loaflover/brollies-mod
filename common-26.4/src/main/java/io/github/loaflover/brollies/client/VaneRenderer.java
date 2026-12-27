package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Patina;
import io.github.loaflover.brollies.VaneBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The part of a weather vane that turns. */
public class VaneRenderer implements BlockEntityRenderer<VaneBlockEntity, VaneRenderer.State> {
    public static class State extends BlockEntityRenderState {
        private float yaw;
        private Identifier texture;
    }

    public VaneRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VaneBlockEntity vane, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
        BlockEntityRenderer.super.extractRenderState(vane, state, partialTick, camera, cracks);
        state.yaw = vane.yaw(partialTick);
        state.texture = VaneModel.texture(vane.getBlockState().getValue(Patina.STAGE));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        VaneModel.place(pose, state.yaw);
        out.submitModelPart(VaneModel.ROOT, pose, RenderTypes.entityCutout(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    /** NeoForge asks this to know when it is out of view. The rooster is above its block. */
    public AABB getRenderBoundingBox(VaneBlockEntity vane) {
        return new AABB(vane.getBlockPos()).inflate(0.5).expandTowards(0, 0.5, 0);
    }
}

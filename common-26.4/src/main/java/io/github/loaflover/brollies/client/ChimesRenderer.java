package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.ChimesBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Wind chimes that sway and swing. */
public class ChimesRenderer implements BlockEntityRenderer<ChimesBlockEntity, ChimesRenderer.State> {
    public static class State extends BlockEntityRenderState {
        private final SmallParts.Look look = new SmallParts.Look();
    }

    public ChimesRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ChimesBlockEntity chimes, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
        BlockEntityRenderer.super.extractRenderState(chimes, state, partialTick, camera, cracks);
        state.look.update(chimes, partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        SmallParts.chimes(state.look, pose, part -> out.submitModelPart(part, pose, RenderTypes.entityCutout(state.look.texture()), state.lightCoords, OverlayTexture.NO_OVERLAY, null));
    }

    /** NeoForge asks this to know when it is out of view. The string and the arm stick out. */
    public AABB getRenderBoundingBox(ChimesBlockEntity chimes) {
        return new AABB(chimes.getBlockPos()).inflate(1);
    }
}

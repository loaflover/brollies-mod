package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.loaflover.brollies.Patina;
import io.github.loaflover.brollies.VaneBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** The part of a weather vane that turns. */
public class VaneRenderer implements BlockEntityRenderer<VaneBlockEntity> {
    public VaneRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(VaneBlockEntity vane, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        VaneModel.place(pose, vane.yaw(partialTick));
        VaneModel.ROOT.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(VaneModel.texture(vane.getBlockState().getValue(Patina.STAGE)))), light, overlay);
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

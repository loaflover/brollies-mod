package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.loaflover.brollies.ChimesBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** Wind chimes that sway and swing. */
public class ChimesRenderer implements BlockEntityRenderer<ChimesBlockEntity> {
    private final SmallParts.Look look = new SmallParts.Look();

    public ChimesRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ChimesBlockEntity chimes, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(SmallParts.TEXTURE));
        look.update(chimes, partialTick);
        SmallParts.chimes(look, pose, part -> part.render(pose, out, light, overlay));
    }

    /** NeoForge asks this to know when it is out of view. The string and the arm stick out. */
    public AABB getRenderBoundingBox(ChimesBlockEntity chimes) {
        return new AABB(chimes.getBlockPos()).inflate(1);
    }
}

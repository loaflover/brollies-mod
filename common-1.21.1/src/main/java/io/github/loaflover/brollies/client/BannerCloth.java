package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/** The game keeps the picture on a banner in a different way in each version. */
final class BannerCloth {
    private BannerCloth() {}

    static void draw(ModelPart flag, ItemStack banner, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(banner.getItem() instanceof BannerItem item)) return;
        BannerRenderer.renderPatterns(pose, buffers, light, overlay, flag, ModelBakery.BANNER_BASE, true, item.getColor(),
                banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
    }
}

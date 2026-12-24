package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.StandBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the stored umbrellas, closed and leaning slightly, inside the stand. */
public class StandRenderer implements BlockEntityRenderer<StandBlockEntity> {
    private final ItemRenderer items;

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(StandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int count = stand.umbrellas().size();
        for (int i = 0; i < count; i++) {
            ItemStack umbrella = stand.umbrellas().get(i);
            pose.pushPose();
            // The closed model stands on y = 0, and items are drawn around their middle.
            pose.translate(0.5, 0.14, 0.5);
            // One leans on its own. More of them lean outwards, turned so that none hides straight behind another.
            pose.mulPose(Axis.YP.rotationDegrees(count == 1 ? 30 : 20 + 90 * i));
            if (count > 1) pose.translate(0.1, 0, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(count == 1 ? -7 : -11));
            pose.translate(0, 0.5, 0);
            items.render(umbrella, ItemDisplayContext.NONE, false, pose, buffers, light, overlay,
                    UmbrellaModels.posed(items.getItemModelShaper().getItemModel(umbrella), umbrella, UmbrellaModels.CLOSED));
            pose.popPose();
        }
    }
}

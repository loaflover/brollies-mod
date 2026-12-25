package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.StandBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Draws the stored umbrellas: closed and leaning slightly inside the stand, open and swaying when hung up. */
public class StandRenderer implements BlockEntityRenderer<StandBlockEntity> {
    /** Once in 100 ticks. That and twice that fit a day exactly and nothing jumps at midnight. */
    private static final float SWAY_SPEED = Mth.TWO_PI / 100;
    /** Height of the umbrella's tip above the middle of its model. */
    private static final double TIP = 24.5 / 16 - 0.5;

    private final ItemRenderer items;

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
    }

    @Override
    public void render(StandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (stand.getBlockState().is(Content.hanging)) {
            hanging(stand, partialTick, pose, buffers, light, overlay);
            return;
        }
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

    private void hanging(StandBlockEntity hook, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = hook.getLevel();
        if (level == null || hook.umbrellas().isEmpty()) return;
        ItemStack umbrella = hook.umbrellas().get(0);
        // Each one is turned a little differently and sways at its own moment, more in the rain.
        int own = Math.floorMod((int) Mth.getSeed(hook.getBlockPos()), 360);
        float time = level.getGameTime() % 24000 + partialTick;
        float sway = 1.5F + 3.5F * level.getRainLevel(partialTick);
        pose.pushPose();
        pose.translate(0.5, 1, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(sway * Mth.sin(time * SWAY_SPEED + own)));
        pose.mulPose(Axis.ZP.rotationDegrees(sway * Mth.sin(time * SWAY_SPEED * 2 + own * 3)));
        pose.mulPose(Axis.YP.rotationDegrees(own % 31 - 15));
        pose.translate(0, -TIP, 0);
        items.render(umbrella, ItemDisplayContext.NONE, false, pose, buffers, light, overlay,
                UmbrellaModels.posed(items.getItemModelShaper().getItemModel(umbrella), umbrella, UmbrellaModels.OPEN));
        pose.popPose();
    }

    /** NeoForge asks this to know when it is out of view. A hanging umbrella is bigger than its block. */
    public AABB getRenderBoundingBox(StandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(1);
    }
}

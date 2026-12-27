package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.Config;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws an umbrella on villagers and wandering traders while rain falls on them.
 * It is a picture only. No item ever exists, so there is nothing to lose, copy, drop or trade.
 */
public class VillagerUmbrellaLayer<T extends AbstractVillager, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ItemStack[] STACKS = new ItemStack[DyeColor.values().length];

    public VillagerUmbrellaLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T villager, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!Config.villagers || villager.isInvisible() || villager.isSleeping()) return;
        if (!villager.getMainHandItem().isEmpty()) return; // both crossed arms are busy with that item
        if (!Shelter.rainReaches(villager) || Shelter.isUnderParasol(villager)) return;

        // Each villager keeps the same colour, picked from its unique id.
        draw(stack(Math.floorMod(villager.getUUID().hashCode(), STACKS.length)), pose, buffers, light);
    }

    /** An open umbrella in crossed arms. */
    static void draw(ItemStack umbrella, PoseStack pose, MultiBufferSource buffers, int light) {
        ItemRenderer items = Minecraft.getInstance().getItemRenderer();
        pose.pushPose();
        // Gripped by the crossed arms, off to one side so the pole misses the nose, and leaning
        // back over the head. Model space here is upside down, hence the half turn.
        pose.translate(-0.2F, -0.2F, -0.44F);
        pose.mulPose(Axis.XP.rotationDegrees(188));
        pose.mulPose(Axis.ZP.rotationDegrees(-8));
        items.render(umbrella, ItemDisplayContext.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY,
                UmbrellaModels.posed(items.getItemModelShaper().getItemModel(umbrella), umbrella, UmbrellaModels.OPEN));
        pose.popPose();
    }

    private static ItemStack stack(int colour) {
        if (STACKS[colour] == null) STACKS[colour] = Compat.dyed(DyeColor.byId(colour));
        return STACKS[colour];
    }
}

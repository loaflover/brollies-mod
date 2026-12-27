package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ParasolColours;
import io.github.loaflover.brollies.SkyLanternBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A bag of paper over a hoop, with a small flame below. The pictures are made by tools/draw_textures.py. */
public final class SkyLanternModel {
    public static final ResourceLocation PAPER = Brollies.id("textures/entity/sky_lantern.png");
    public static final ResourceLocation FLAME = Brollies.id("textures/entity/sky_lantern_flame.png");
    /** It gives light, so it is as bright at night as by day. */
    public static final int FULL_LIGHT = 0xF000F0;

    static final ModelPart ROOT = build();

    private SkyLanternModel() {}

    private static ModelPart build() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        // Up is negative y, as in every model of the game. The hoop is at 0.
        root.addOrReplaceChild("bag", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -2, -4, 8, 2, 8)
                .texOffs(0, 10).addBox(-5, -5, -5, 10, 3, 10)
                .texOffs(0, 23).addBox(-6, -13, -6, 12, 8, 12)
                .texOffs(0, 43).addBox(-4.5F, -14.5F, -4.5F, 9, 1.5F, 9), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** What a lantern of this strength looks like: alpha, red, green, blue. Paper with a flame in it is paler than its dye. */
    static int tint(SkyLanternBase lantern, float strength) {
        int rgb = ParasolColours.of(lantern.colour());
        int out = (int) (255 * Math.min(1, strength * 1.4F)) << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            int part = rgb >> shift & 0xFF;
            out |= part + (255 - part) / 6 << shift;
        }
        return out;
    }

    /** The pose is at the feet of the lantern. */
    static void place(PoseStack pose, float time, int own, float strength) {
        float size = 0.55F + 0.45F * Mth.sqrt(strength);
        pose.scale(-size, -size, size);
        pose.translate(0, -0.1F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(own + time * 0.4F));
        pose.mulPose(Axis.ZP.rotationDegrees(4 * Mth.sin(time * 0.05F + own)));
    }
}

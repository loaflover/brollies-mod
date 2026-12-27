package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * The raincoat of a wolf and of a cat, as it sits on them. It has the parts of the animal's own model, so the game moves it along.
 * What the coat leaves free is there too, but empty. The pictures are made by tools/draw_textures.py, which knows the same places.
 */
public final class PetCoatModel {
    public static final ResourceLocation WOLF = Brollies.id("textures/entity/raincoat_wolf.png");
    public static final ResourceLocation WOLF_TRIM = Brollies.id("textures/entity/raincoat_wolf_trim.png");
    public static final ResourceLocation CAT = Brollies.id("textures/entity/raincoat_cat.png");
    public static final ResourceLocation CAT_TRIM = Brollies.id("textures/entity/raincoat_cat_trim.png");
    private static final float LIE = (float) Math.PI / 2;

    private PetCoatModel() {}

    private static PartDefinition empty(PartDefinition parent, String name) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
    }

    private static CubeDeformation wider(float by) {
        return new CubeDeformation(by);
    }

    /** Wide enough to go over wolf armour. */
    static ModelPart wolf() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        empty(empty(root, "head"), "real_head");
        empty(empty(root, "tail"), "real_tail");
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(18, 14).addBox(-3, -2, -3, 6, 9, 6, wider(0.45F)), PartPose.offsetAndRotation(0, 14, 2, LIE, 0, 0));
        root.addOrReplaceChild("upper_body", CubeListBuilder.create().texOffs(21, 0).addBox(-3, -3, -3, 8, 6, 7, wider(0.5F))
                .texOffs(0, 32).addBox(-3, -3.4F, -3, 8, 1, 7, wider(0.8F)), PartPose.offsetAndRotation(-1, 14, -3, LIE, 0, 0));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 18).addBox(0, -0.4F, -1, 2, 4, 2, wider(0.4F));
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.5F, 16, 7));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(0.5F, 16, 7));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.5F, 16, -4));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(0.5F, 16, -4));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    static ModelPart cat() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (String name : new String[]{"head", "tail1", "tail2"}) empty(root, name);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(20, 0).addBox(-2, 3, -8, 4, 16, 6, wider(0.4F))
                .texOffs(0, 32).addBox(-2, 3.2F, -8, 4, 1, 6, wider(0.7F)), PartPose.offsetAndRotation(0, 12, -10, LIE, 0, 0));
        CubeListBuilder hind = CubeListBuilder.create().texOffs(8, 13).addBox(-1, 0, 1, 2, 2, 2, wider(0.35F));
        root.addOrReplaceChild("left_hind_leg", hind, PartPose.offset(1.1F, 18, 5));
        root.addOrReplaceChild("right_hind_leg", hind, PartPose.offset(-1.1F, 18, 5));
        CubeListBuilder front = CubeListBuilder.create().texOffs(40, 0).addBox(-1, 0.5F, 0, 2, 5, 2, wider(0.35F));
        root.addOrReplaceChild("left_front_leg", front, PartPose.offset(1.2F, 14.1F, -5));
        root.addOrReplaceChild("right_front_leg", front, PartPose.offset(-1.2F, 14.1F, -5));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }
}

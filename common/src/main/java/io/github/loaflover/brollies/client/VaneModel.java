package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Patina;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;

/** The rooster of a weather vane with the arrow below it, cut out of a copper plate. */
public final class VaneModel {
    /** Its outline from the side, with the head to the right. Each letter is a tone, see tools/draw_textures.py, which has the same list. */
    private static final String[] SHAPE = {
            "..........cc....",
            "..t......ccc....",
            ".tut.....hhh....",
            ".tuut...hhehk...",
            "tutut...hhhhkk..",
            "tuttut.bhhhhv...",
            ".tuttbbbbhhvv...",
            "..ttbbwwwbbh....",
            "...bbwwwwwbb....",
            "....bbwwwbb.....",
            ".....bbbbb......",
            "......sbs.......",
            "t......s.....k..",
            "ttssssssssssskk.",
            "t......s.....k.."};
    private static final String TONES = "tucheskbvw";
    /** Size of a step of the outline and how high the lowest is, in pixels of a block. */
    private static final float SCALE = 0.8F;
    private static final float BOTTOM = 11.4F;

    private static final Map<Patina.Stage, ResourceLocation> TEXTURES = new EnumMap<>(Patina.Stage.class);
    static final ModelPart ROOT = build();

    static {
        for (Patina.Stage stage : Patina.Stage.values()) TEXTURES.put(stage, Brollies.id("textures/entity/weather_vane_" + stage.getSerializedName() + ".png"));
    }

    private VaneModel() {}

    static ResourceLocation texture(Patina.Stage stage) {
        return TEXTURES.get(stage);
    }

    private static ModelPart build() {
        CubeListBuilder parts = CubeListBuilder.create();
        for (int row = 0; row < SHAPE.length; row++) {
            String line = SHAPE[row];
            for (int from = 0, to; from < line.length(); from = to) {
                char tone = line.charAt(from);
                to = from + 1;
                while (to < line.length() && line.charAt(to) == tone) to++;
                if (tone != '.') parts.texOffs(0, 2 * TONES.indexOf(tone)).addBox(from - 7.5F, row - SHAPE.length, -0.5F, to - from, 1, 1);
            }
        }
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("rooster", parts, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32).bakeRoot();
    }

    /** The pose is at the low corner of the block. */
    static void place(PoseStack pose, float yaw) {
        pose.translate(0.5, BOTTOM / 16, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-90 - yaw));
        pose.scale(SCALE, -SCALE, -SCALE);
    }
}

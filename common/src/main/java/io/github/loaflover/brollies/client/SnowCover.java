package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.AwningBlock;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.MushroomParasolBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Snow on parasols and awnings, in three depths. Its picture is textures/entity/snow_cover.png, made by tools/draw_textures.py,
 * which knows the same places. The see-through corners in it give the pieces on a slope their shape.
 */
public final class SnowCover {
    public static final ResourceLocation TEXTURE = Brollies.id("textures/entity/snow_cover.png");
    private static final int WIDTH = 256, HEIGHT = 512;
    /** How thick each depth is, on cloth, in pixels. */
    private static final float[] THICK = {0.7F, 1.8F, 3.2F};
    /** The part of the picture that is snow all over, for the flat steps of a mushroom. */
    private static final int FIELD = 0;
    private static final int AWNING_V = 56, CORNER_U = 100, PARASOL_V = 168, VALLEY_V = 256, LOWER_V = 367, BOTH_U = 130;
    /** Where the cloth of an awning starts at the wall, and its two halves together. All cloth slopes down at this angle. */
    private static final float SLOPE = 22.5F;
    private static final float WALL_TOP = 15;
    private static final float LENGTH = 32;
    /** A little more than the cloth, because high snow reaches further out where two slopes meet. */
    private static final float CORNER_WIDTH = 31;
    /** How long a slope is that ends within its own block. */
    private static final float VALLEY = 18;
    private static final float PARASOL_TOP = 16 + 24 * Mth.sin(SLOPE * Mth.DEG_TO_RAD) / Mth.cos(SLOPE * Mth.DEG_TO_RAD);

    /** The steps of each mushroom cap, as in tools/make_models.py: how far it reaches, how much is cut off its corners, and its top. */
    private static final float[][] RED = {{24, 8, 16}, {20, 6, 19}, {14, 5, 22}, {7, 2, 23}};
    private static final float[][] BROWN = {{24, 8, 16}, {16, 6, 18}, {7, 2, 19}};
    private static final float[][] CRIMSON = {{24, 8, 16}, {20, 6, 19}, {13, 4, 21}};
    private static final float[][] WARPED = {{24, 8, 16}, {17, 6, 18}, {11, 4, 20}, {6, 2, 22}, {3, 1, 24}};

    private static final ModelPart ROOT = build();

    private SnowCover() {}

    private static ModelPart build() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        for (int i = 0; i < THICK.length; i++) {
            float thick = THICK[i];
            // On cloth: from the high end to the low end is z, and up is negative y as in every model of the game.
            root.addOrReplaceChild("awning" + i, CubeListBuilder.create().texOffs(0, AWNING_V + 37 * i).addBox(-8, -thick, 0, 16, thick, LENGTH), PartPose.ZERO);
            root.addOrReplaceChild("corner" + i, CubeListBuilder.create().texOffs(CORNER_U, AWNING_V + 37 * i).addBox(0, -thick, 0, CORNER_WIDTH, thick, LENGTH), PartPose.ZERO);
            root.addOrReplaceChild("other_corner" + i, CubeListBuilder.create().texOffs(CORNER_U, AWNING_V + 37 * i).mirror().addBox(-CORNER_WIDTH, -thick, 0, CORNER_WIDTH, thick, LENGTH), PartPose.ZERO);
            // Beside a corner that goes in, with the second wall to the left, and in that corner itself.
            pair(root, "cut" + i, 0, VALLEY_V + 37 * i, -8, thick, 16, LENGTH);
            pair(root, "valley" + i, CORNER_U, VALLEY_V + 37 * i, -8, thick, 16, VALLEY);
            pair(root, "cut_corner" + i, 0, LOWER_V + 37 * i, 0, thick, CORNER_WIDTH, LENGTH);
            pair(root, "cut_both" + i, BOTH_U, LOWER_V + 37 * i, -8, thick, 16, LENGTH);
            root.addOrReplaceChild("parasol" + i, CubeListBuilder.create().texOffs(0, PARASOL_V + 29 * i).addBox(-25, -thick, 0, 50, thick, 26), PartPose.ZERO);
            int kind = 0;
            for (float[][] cap : List.of(RED, BROWN, CRIMSON, WARPED)) root.addOrReplaceChild("cap" + kind++ + i, cap(cap, i), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, WIDTH, HEIGHT).bakeRoot();
    }

    /** A piece and its mirror image. */
    private static void pair(PartDefinition root, String name, int u, int v, float x, float thick, float width, float length) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(x, -thick, 0, width, thick, length), PartPose.ZERO);
        root.addOrReplaceChild("other_" + name, CubeListBuilder.create().texOffs(u, v).mirror().addBox(-x - width, -thick, 0, width, thick, length), PartPose.ZERO);
    }

    /** Snow on each step. A little stays free along the edge at first, and in the end it hangs over. */
    private static CubeListBuilder cap(float[][] steps, int depth) {
        float in = new float[]{1.6F, 0.6F, -0.5F}[depth];
        CubeListBuilder out = CubeListBuilder.create().texOffs(0, FIELD);
        for (int i = 0; i < steps.length; i++) {
            float far = steps[i][0] - in, side = steps[i][0] - steps[i][1] - in, top = steps[i][2];
            float thick = THICK[depth] * (i == steps.length - 1 && depth > 0 ? 0.8F : 1);
            // Two boxes that cross. A hair apart, or their tops would flicker.
            out.addBox(-far, -top - thick, -side, 2 * far, thick, 2 * side);
            out.addBox(-side, -top - thick + 0.02F, -far, 2 * side, thick - 0.02F, 2 * far);
        }
        return out;
    }

    private static int kind(BlockState state) {
        List<Object> all = new ArrayList<>(Content.MUSHROOM_PARASOLS.values());
        return all.indexOf(state.getBlock());
    }

    /** The pose is at the low corner of the block. */
    public static void draw(BlockState state, int snow, PoseStack pose, SmallParts.Brush brush) {
        int depth = Math.min(snow, THICK.length) - 1;
        if (depth < 0) return;
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.scale(1, -1, -1);
        if (state.getBlock() instanceof AwningBlock) awning(state, depth, pose, brush);
        else if (state.getBlock() instanceof MushroomParasolBlock) brush.draw(ROOT.getChild("cap" + kind(state) + depth));
        else {
            pose.translate(0, -PARASOL_TOP / 16, 0);
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(90 * i));
                pose.mulPose(Axis.XP.rotationDegrees(-SLOPE));
                brush.draw(ROOT.getChild("parasol" + depth));
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void awning(BlockState state, int depth, PoseStack pose, SmallParts.Brush brush) {
        Direction out = state.getValue(AwningBlock.FACING);
        AwningBlock.Bend bend = state.getValue(AwningBlock.BEND);
        boolean left = bend == AwningBlock.Bend.LEFT || bend == AwningBlock.Bend.BOTH, right = bend == AwningBlock.Bend.RIGHT || bend == AwningBlock.Bend.BOTH;
        if (bend.isCorner()) {
            boolean wallLeft = bend == AwningBlock.Bend.CORNER_LEFT;
            sheet(out, 0, (wallLeft ? "valley" : "other_valley") + depth, pose, brush);
            sheet(AwningBlock.fromSecondWall(state), 0, (wallLeft ? "other_valley" : "valley") + depth, pose, brush);
        } else if (!state.getValue(AwningBlock.CORNER)) {
            sheet(out, 0, (left && right ? "cut_both" : left ? "cut" : right ? "other_cut" : "awning") + depth, pose, brush);
        } else {
            sheet(out, -0.5F, (left ? "cut_corner" : "corner") + depth, pose, brush);
            sheet(out.getClockWise(), 0.5F, (right ? "other_cut_corner" : "other_corner") + depth, pose, brush);
        }
    }

    /** Lays a piece on cloth that slopes down in this direction, from the wall. */
    private static void sheet(Direction out, float aside, String part, PoseStack pose, SmallParts.Brush brush) {
        pose.pushPose();
        // z is upside down here. After this turn the wall is at -8, and the cloth goes on towards positive z.
        pose.mulPose(Axis.YP.rotationDegrees(out.toYRot() + 180));
        pose.translate(aside, -WALL_TOP / 16, -0.5);
        pose.mulPose(Axis.XP.rotationDegrees(-SLOPE));
        brush.draw(ROOT.getChild(part));
        pose.popPose();
    }
}

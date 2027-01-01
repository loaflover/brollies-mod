package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ChimesBlockEntity;
import io.github.loaflover.brollies.Patina;
import io.github.loaflover.brollies.WindChimesBlock;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * The parts of wind chimes, and the arm for a lantern on a parasol. Their picture is textures/entity/small_parts.png.
 * Every part hangs down from its own zero point, and is turned by turning the pose, because the newer versions draw it later.
 */
public final class SmallParts {
    public static final ResourceLocation TEXTURE = Brollies.id("textures/entity/small_parts.png");
    /** The same picture, only the tubes are greener. */
    private static final Map<Patina.Stage, ResourceLocation> AGED = new EnumMap<>(Patina.Stage.class);

    static {
        for (Patina.Stage stage : Patina.Stage.values()) {
            AGED.put(stage, stage == Patina.Stage.UNAFFECTED ? TEXTURE : Brollies.id("textures/entity/small_parts_" + stage.getSerializedName() + ".png"));
        }
    }

    /** Where the tubes hang, in pixels from the middle, and how long they are. */
    private static final float[][] TUBES = {{-2.2F, -2.2F, 6.5F}, {2.2F, -2.2F, 8}, {2.2F, 2.2F, 9}, {-2.2F, 2.2F, 7.3F}};
    private static final float TUBE = 9;
    private static final float DISC = 1.5F;
    /** The middle of a block to the bottom of the disc, when nothing is moved. */
    private static final float DISC_TOP = 12.5F;
    /** The game's own waves, see StandRenderer. */
    private static final float SWAY_SPEED = Mth.TWO_PI / 100;
    /** Everything that is as long as it has to be is made this long and then pulled. */
    private static final float UNIT = 16;

    private static final ModelPart ROOT = build();
    private static final ModelPart STRING = ROOT.getChild("string");
    private static final ModelPart PLATE = ROOT.getChild("disc");
    private static final ModelPart PIPE = ROOT.getChild("tube");
    private static final ModelPart CLAPPER = ROOT.getChild("clapper");
    private static final ModelPart CHIME_ARM = ROOT.getChild("chime_arm");
    private static final ModelPart LAMP_ARM = ROOT.getChild("lamp_arm");

    private SmallParts() {}

    /** Draws one part, now or later. */
    public interface Brush {
        void draw(ModelPart part);
    }

    private static ModelPart build() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("disc", CubeListBuilder.create().texOffs(0, 0).addBox(-3, 0, -3, 6, DISC, 6), PartPose.ZERO);
        root.addOrReplaceChild("tube", CubeListBuilder.create().texOffs(0, 9).addBox(-0.7F, 0, -0.7F, 1.4F, TUBE, 1.4F), PartPose.ZERO);
        root.addOrReplaceChild("string", CubeListBuilder.create().texOffs(8, 9).addBox(-0.15F, 0, -0.15F, 0.3F, UNIT, 0.3F), PartPose.ZERO);
        root.addOrReplaceChild("clapper", CubeListBuilder.create().texOffs(12, 9).addBox(-1, 4, -1, 2, 1.5F, 2)
                .texOffs(12, 15).addBox(-1, 8, 0, 2, 2.5F, 0.01F), PartPose.ZERO);
        // These two reach from the middle to the north.
        root.addOrReplaceChild("chime_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-0.75F, 0, -UNIT, 1.5F, 1.5F, UNIT), PartPose.ZERO);
        root.addOrReplaceChild("lamp_arm", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5F, 0, -UNIT, 1, 1, UNIT), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** Everything about chimes at one moment. */
    public static class Look {
        private Direction held = Direction.UP;
        private WindChimesBlock.Hang hang;
        private float bodyX;
        private float bodyZ;
        private final float[] tubes = new float[ChimesBlockEntity.TUBES];
        private float clapper;
        private int clapperTo;
        private float lag;
        private ResourceLocation texture = TEXTURE;

        public ResourceLocation texture() {
            return texture;
        }

        public void update(ChimesBlockEntity chimes, float partialTick) {
            Level level = chimes.getLevel();
            hang = null;
            if (level == null) return;
            texture = AGED.get(chimes.getBlockState().getValue(Patina.STAGE));
            held = chimes.getBlockState().getValue(WindChimesBlock.HELD);
            hang = WindChimesBlock.hang(chimes.getBlockState(), level, chimes.getBlockPos());
            float time = level.getGameTime() % 24000 + partialTick;
            int own = chimes.own();
            // A gentle breeze, more in the rain, and a real wind in a thunderstorm.
            float wind = (1.2F + 2.8F * level.getRainLevel(partialTick) + 4 * level.getThunderLevel(partialTick)) * (0.6F + chimes.gust(time));
            if (WindChimesBlock.isSilent(chimes.getBlockState())) wind *= 0.12F; // stuck
            bodyX = wind * Mth.sin(time * SWAY_SPEED + own);
            bodyZ = wind * 0.7F * Mth.sin(time * SWAY_SPEED * 2 + own * 3);
            lag = wind * 0.6F * Mth.sin(time * SWAY_SPEED * 3 + own * 2);
            for (int i = 0; i < tubes.length; i++) tubes[i] = 15 * chimes.swing(i, level.getGameTime(), partialTick);
            clapper = 12 * chimes.swing(ChimesBlockEntity.TUBES, level.getGameTime(), partialTick);
            clapperTo = chimes.lastTube();
        }
    }

    public static void chimes(Look look, PoseStack pose, Brush brush) {
        if (look.hang == null) return;
        float string = look.held == Direction.UP ? (float) look.hang.length() : 1;
        pose.pushPose();
        pose.translate(0.5 + look.hang.x() / 16, (DISC_TOP + look.hang.y() + string) / 16, 0.5 + look.hang.z() / 16);
        pose.scale(1, -1, -1); // from here on down is up, as in every model of the game
        if (look.held != Direction.UP) {
            pose.pushPose();
            pose.translate(0, -2 / 16F, 0);
            arm(look.held, (float) look.hang.length() + 1, 1, CHIME_ARM, pose, brush);
            pose.popPose();
        }
        turn(pose, look.bodyX, look.bodyZ);
        pulled(string, STRING, pose, brush);
        pose.translate(0, string / 16, 0);
        brush.draw(PLATE);
        pose.translate(0, DISC / 16, 0);
        for (int i = 0; i < TUBES.length; i++) {
            float[] tube = TUBES[i];
            pose.pushPose();
            pose.translate(tube[0] / 16, 0, tube[1] / 16);
            // A tube that was hit swings away from the middle and comes back.
            float out = look.tubes[i] / 1.4F;
            turn(pose, look.lag * 0.5F + out * Math.signum(tube[1]), -out * Math.signum(tube[0]));
            pulled(1.5F, STRING, pose, brush);
            pose.translate(0, 1.5F / 16, 0);
            pose.scale(1, tube[2] / TUBE, 1);
            brush.draw(PIPE);
            pose.popPose();
        }
        float[] to = TUBES[look.clapperTo];
        turn(pose, look.lag + look.clapper * Math.signum(to[1]), -look.clapper * Math.signum(to[0]));
        pulled(8, STRING, pose, brush);
        brush.draw(CLAPPER);
        pose.popPose();
    }

    /** The arm between the pole of a parasol and a lantern. The pose is at the middle of the pole. */
    public static void lampArm(Direction side, float length, PoseStack pose, Brush brush) {
        pose.pushPose();
        pose.scale(1, -1, -1);
        arm(side, length, 0, LAMP_ARM, pose, brush);
        pose.popPose();
    }

    /** back: how far it starts on the other side of the middle. */
    private static void arm(Direction side, float length, float back, ModelPart part, PoseStack pose, Brush brush) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(side.toYRot())); // z is upside down here, so north and south have changed places
        pose.translate(0, 0, back / 16);
        pose.scale(1, 1, length / UNIT);
        brush.draw(part);
        pose.popPose();
    }

    private static void pulled(float length, ModelPart part, PoseStack pose, Brush brush) {
        pose.pushPose();
        pose.scale(1, length / UNIT, 1);
        brush.draw(part);
        pose.popPose();
    }

    private static void turn(PoseStack pose, float x, float z) {
        pose.mulPose(Axis.XP.rotationDegrees(x));
        pose.mulPose(Axis.ZP.rotationDegrees(z));
    }
}

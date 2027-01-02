package io.github.loaflover.brollies.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.loaflover.brollies.AwningBlock;
import io.github.loaflover.brollies.Canopy;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.HangingUmbrellaBlock;
import io.github.loaflover.brollies.Lamp;
import io.github.loaflover.brollies.Lines;
import io.github.loaflover.brollies.ParasolBannerBlock;
import io.github.loaflover.brollies.ParasolBlockBase;
import io.github.loaflover.brollies.StandBlockEntity;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the stored umbrellas: closed and leaning slightly inside the stand, open and swaying when hung up. Also armour, banners, and what is on parasols and awnings: lanterns and snow. */
public class StandRenderer implements BlockEntityRenderer<StandBlockEntity, StandRenderer.State> {
    /** Once in 100 ticks. That and twice that fit a day exactly and nothing jumps at midnight. */
    private static final float SWAY_SPEED = Mth.TWO_PI / 100;
    /** Height of the umbrella's tip above the middle of its model. */
    private static final double TIP = 24.5 / 16 - 0.5;

    /** For each kind of armour: how high above its wearer's feet the top of it is, in blocks. */
    private static final Map<EquipmentSlot, Float> TOPS = Map.of(EquipmentSlot.FEET, 7 / 16F, EquipmentSlot.LEGS, 14 / 16F,
            EquipmentSlot.CHEST, 25 / 16F, EquipmentSlot.HEAD, 33 / 16F);
    private static final float LINE_HEIGHT = 13 / 16F;
    private static final float CLOTHES_SCALE = 0.85F;
    /** Top of the arm that a lantern on a parasol hangs from, in pixels. */
    private static final double LAMP_ARM = 14.5;
    private static final BlockDisplayContext LAMPS = BlockDisplayContext.create();
    /** How far above its own middle the game hangs the cloth of a banner. */
    private static final float FLAG_HEIGHT = 44 / 16F;

    private final EntityRenderDispatcher entities;
    private final SpriteGetter sprites;
    private final BlockModelResolver blocks;
    private final BannerFlagModel flag;
    /** Nobody sees it. It only wears the armour that is drawn. */
    private ArmorStand dummy;

    /** Everything needed to draw one block, noted down before the drawing starts. */
    public static class State extends BlockEntityRenderState {
        private BlockState block;
        private final List<ItemStackRenderState> umbrellas = new ArrayList<>();
        private EntityRenderState clothes;
        private EquipmentSlot slot;
        private DyeColor banner;
        private BannerPatternLayers patterns;
        private final Map<Direction, BlockModelRenderState> lamps = new EnumMap<>(Direction.class);
        private float lampDistance;
        /** The lantern below an awning, or null. */
        private BlockModelRenderState lantern;
        private int snow;
        private float time;
        private float rain;
        /** Makes each one turn and sway a little differently. */
        private int own;
    }

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        entities = context.entityRenderer();
        sprites = context.sprites();
        blocks = context.blockModelResolver();
        flag = new BannerFlagModel(context.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StandBlockEntity stand, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay cracks) {
        BlockEntityRenderer.super.extractRenderState(stand, state, partialTick, camera, cracks);
        Level level = stand.getLevel();
        state.block = stand.getBlockState();
        state.umbrellas.clear();
        state.clothes = null;
        state.banner = null;
        state.lamps.clear();
        state.lantern = null;
        state.snow = 0;
        if (isCanopy(state.block)) {
            state.snow = stand.snow();
            if (state.block.getBlock() instanceof AwningBlock && AwningBlock.lamp(state.block) != Lamp.NONE) {
                state.lantern = new BlockModelRenderState();
                blocks.update(state.lantern, AwningBlock.lamp(state.block).hanging(), LAMPS);
            }
            if (!(state.block.getBlock() instanceof ParasolBlockBase parasol) || !ParasolBlockBase.hasLamp(state.block)) return;
            state.lampDistance = parasol.lampDistance(state.block);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                Lamp lamp = stand.lamp(side);
                if (lamp == Lamp.NONE) continue;
                BlockModelRenderState model = new BlockModelRenderState();
                blocks.update(model, lamp.hanging(), LAMPS);
                state.lamps.put(side, model);
            }
            return;
        }
        if (level == null || stand.umbrellas().isEmpty()) return;
        state.time = level.getGameTime() % 24000 + partialTick;
        state.rain = level.getRainLevel(partialTick);
        state.own = Math.floorMod((int) Mth.getSeed(stand.getBlockPos()), 360);
        ItemStack first = stand.umbrellas().get(0);
        if (state.block.is(Content.clothesline)) {
            wear(first, level, state, partialTick);
        } else if (state.block.is(Content.parasolBanner)) {
            state.banner = first.getItem() instanceof BannerItem item ? item.getColor() : null;
            state.patterns = first.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        } else {
            for (ItemStack umbrella : stand.umbrellas()) {
                ItemStackRenderState item = new ItemStackRenderState();
                UmbrellaModels.pose(item, umbrella, state.block.is(Content.hanging), level);
                state.umbrellas.add(item);
            }
        }
    }

    private void wear(ItemStack armour, Level level, State state, float partialTick) {
        Equippable worn = armour.get(DataComponents.EQUIPPABLE);
        if (worn == null || !TOPS.containsKey(worn.slot())) return;
        if (dummy == null || dummy.level() != level) {
            dummy = new ArmorStand(level, 0, 0, 0);
            dummy.setId(-1); // the game asks for one, and only gives it to what is in the world
            dummy.setInvisible(true); // leaves the wooden body out, and draws only what it wears
            dummy.setRightArmPose(new Rotations(0, 0, 9));
            dummy.setLeftArmPose(new Rotations(0, 0, -9));
            dummy.setRightLegPose(new Rotations(0, 0, 2));
            dummy.setLeftLegPose(new Rotations(0, 0, -2));
            dummy.setBodyPose(new Rotations(0, 0, 0));
            dummy.setHeadPose(new Rotations(0, 0, 0));
        }
        state.slot = worn.slot();
        for (EquipmentSlot each : TOPS.keySet()) dummy.setItemSlot(each, each == worn.slot() ? armour : ItemStack.EMPTY);
        state.clothes = entities.extractEntity(dummy, partialTick);
        state.clothes.lightCoords = state.lightCoords;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        if (state.snow > 0) SnowCover.draw(state.block, state.snow, pose, part -> out.submitModelPart(part, pose, RenderTypes.entityCutout(SnowCover.TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, null));
        if (isCanopy(state.block)) lamps(state, pose, out);
        else if (state.clothes != null) clothes(state, pose, out, camera);
        else if (state.banner != null) banner(state, pose, out);
        else if (!state.block.is(Content.hanging)) standing(state, pose, out);
        else if (!state.umbrellas.isEmpty()) hanging(state, pose, out);
        pose.popPose();
    }

    /** An umbrella on a line keeps rain off as well, but what is drawn there is the umbrella. */
    private static boolean isCanopy(BlockState block) {
        return block.getBlock() instanceof Canopy && !block.is(Content.hanging);
    }

    private static void standing(State state, PoseStack pose, SubmitNodeCollector out) {
        int count = state.umbrellas.size();
        for (int i = 0; i < count; i++) {
            pose.pushPose();
            // The closed model stands on y = 0, and items are drawn around their middle.
            pose.translate(0.5, 0.14, 0.5);
            // One leans on its own. More of them lean outwards, turned so that none hides straight behind another.
            pose.rotateDegrees(Axis.YP, count == 1 ? 30 : 20 + 90 * i);
            if (count > 1) pose.translate(0.1, 0, 0);
            pose.rotateDegrees(Axis.ZP, count == 1 ? -7 : -11);
            pose.translate(0, 0.5, 0);
            state.umbrellas.get(i).submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    /** The game's own hanging lanterns, each on a short arm. */
    private static void lamps(State state, PoseStack pose, SubmitNodeCollector out) {
        if (state.lantern != null) {
            Vec3 hook = AwningBlock.hook(state.block);
            pose.pushPose();
            pose.translate(hook.x / 16, hook.y / 16 - 1, hook.z / 16);
            state.lantern.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        state.lamps.forEach((side, lamp) -> {
            pose.pushPose();
            pose.translate(0.5, LAMP_ARM / 16, 0.5);
            SmallParts.lampArm(side, state.lampDistance + 1, pose, part -> out.submitModelPart(part, pose, RenderTypes.entityCutout(SmallParts.TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, null));
            pose.translate(side.getStepX() * state.lampDistance / 16 - 0.5, -1, side.getStepZ() * state.lampDistance / 16 - 0.5);
            lamp.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        });
    }

    private void clothes(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        float sway = 2.5F + 7F * state.rain;
        pose.translate(0.5, LINE_HEIGHT, 0.5);
        if (state.block.getValue(Lines.AXIS) == Direction.Axis.Z) pose.rotateDegrees(Axis.YP, 90);
        pose.rotateDegrees(Axis.XP, sway * Mth.sin(state.time * SWAY_SPEED * 2 + state.own));
        pose.scale(CLOTHES_SCALE, CLOTHES_SCALE, CLOTHES_SCALE);
        pose.translate(0, -TOPS.get(state.slot), 0);
        EntityRenderer<?, ? super EntityRenderState> renderer = entities.getRenderer(state.clothes);
        renderer.submit(state.clothes, pose, out, camera);
    }

    private void banner(State state, PoseStack pose, SubmitNodeCollector out) {
        pose.translate(0.5, 12 / 16.0, 0.5);
        pose.rotateDegrees(Axis.YP, -state.block.getValue(ParasolBannerBlock.FACING).toYRot());
        pose.translate(0, 0, -0.5);
        pose.scale(2 / 3F, -2 / 3F, -2 / 3F); // the size of every banner in the game
        pose.translate(0, FLAG_HEIGHT, 0);
        float phase = (state.time / 100 + state.own / 100F) % 1;
        out.submitModel(flag, phase, pose, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, Sheets.BANNER_BASE, sprites, 0);
        BannerRenderer.submitPatterns(sprites, pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, flag, phase, true, state.banner, state.patterns);
    }

    private static void hanging(State state, PoseStack pose, SubmitNodeCollector out) {
        // Each one is turned a little differently and sways at its own moment, more in the rain.
        float sway = 1.5F + 3.5F * state.rain;
        pose.translate(0.5, state.block.getValue(HangingUmbrellaBlock.LINE) ? 1 + HangingUmbrellaBlock.LINE_HEIGHT : 1, 0.5);
        pose.rotateDegrees(Axis.XP, sway * Mth.sin(state.time * SWAY_SPEED + state.own));
        pose.rotateDegrees(Axis.ZP, sway * Mth.sin(state.time * SWAY_SPEED * 2 + state.own * 3));
        pose.rotateDegrees(Axis.YP, state.own % 31 - 15);
        pose.translate(0, -TIP, 0);
        state.umbrellas.get(0).submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }

    /** Snow should not vanish from an awning that is still in plain view. */
    @Override
    public int getViewDistance() {
        return 128;
    }

    /** NeoForge asks this to know when it is out of view. A hanging umbrella is bigger than its block. */
    public AABB getRenderBoundingBox(StandBlockEntity stand) {
        return new AABB(stand.getBlockPos()).inflate(1);
    }
}

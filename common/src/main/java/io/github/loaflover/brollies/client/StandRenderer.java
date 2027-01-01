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
import java.util.Map;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws the stored umbrellas: closed and leaning slightly inside the stand, open and swaying when hung up. Also armour, banners, and what is on parasols and awnings: lanterns and snow. */
public class StandRenderer implements BlockEntityRenderer<StandBlockEntity> {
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

    private final ItemRenderer items;
    private final BlockRenderDispatcher blocks;
    private final EntityRenderDispatcher entities;
    private final ModelPart flag;
    /** Nobody sees it. It only wears the armour that is drawn. */
    private ArmorStand dummy;

    public StandRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        blocks = context.getBlockRenderDispatcher();
        entities = context.getEntityRenderer();
        flag = context.bakeLayer(ModelLayers.BANNER).getChild("flag");
    }

    @Override
    public void render(StandBlockEntity stand, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (stand.getBlockState().is(Content.hanging)) {
            hanging(stand, partialTick, pose, buffers, light, overlay);
            return;
        }
        if (stand.getBlockState().is(Content.clothesline)) {
            clothes(stand, partialTick, pose, buffers, light);
            return;
        }
        if (stand.getBlockState().is(Content.parasolBanner)) {
            banner(stand, partialTick, pose, buffers, light, overlay);
            return;
        }
        if (stand.getBlockState().getBlock() instanceof Canopy) {
            if (stand.snow() > 0) SnowCover.draw(stand.getBlockState(), stand.snow(), pose, part -> part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(SnowCover.TEXTURE)), light, overlay));
            if (stand.getBlockState().getBlock() instanceof ParasolBlockBase parasol) lamps(stand, parasol, pose, buffers, light, overlay);
            else if (stand.getBlockState().getBlock() instanceof AwningBlock && AwningBlock.lamp(stand.getBlockState()) != Lamp.NONE) {
                Vec3 hook = AwningBlock.hook(stand.getBlockState());
                pose.pushPose();
                pose.translate(hook.x / 16, hook.y / 16 - 1, hook.z / 16);
                blocks.renderSingleBlock(AwningBlock.lamp(stand.getBlockState()).hanging(), pose, buffers, light, overlay);
                pose.popPose();
            }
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

    /** The game's own hanging lanterns, each on a short arm. */
    private void lamps(StandBlockEntity stand, ParasolBlockBase parasol, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!ParasolBlockBase.hasLamp(stand.getBlockState())) return;
        float distance = parasol.lampDistance(stand.getBlockState());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Lamp lamp = stand.lamp(side);
            if (lamp == Lamp.NONE) continue;
            pose.pushPose();
            pose.translate(0.5, LAMP_ARM / 16, 0.5);
            SmallParts.lampArm(side, distance + 1, pose, part -> part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(SmallParts.TEXTURE)), light, overlay));
            pose.translate(side.getStepX() * distance / 16 - 0.5, -1, side.getStepZ() * distance / 16 - 0.5);
            blocks.renderSingleBlock(lamp.hanging(), pose, buffers, light, overlay);
            pose.popPose();
        }
    }

    private void clothes(StandBlockEntity line, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Level level = line.getLevel();
        if (level == null || line.umbrellas().isEmpty() || !(line.umbrellas().get(0).getItem() instanceof ArmorItem armour)) return;
        if (dummy == null || dummy.level() != level) {
            dummy = new ArmorStand(level, 0, 0, 0);
            dummy.setInvisible(true); // leaves the wooden body out, and draws only what it wears
            dummy.setRightArmPose(new Rotations(0, 0, 9));
            dummy.setLeftArmPose(new Rotations(0, 0, -9));
            dummy.setRightLegPose(new Rotations(0, 0, 2));
            dummy.setLeftLegPose(new Rotations(0, 0, -2));
            dummy.setBodyPose(new Rotations(0, 0, 0));
            dummy.setHeadPose(new Rotations(0, 0, 0));
        }
        EquipmentSlot slot = armour.getEquipmentSlot();
        for (EquipmentSlot each : TOPS.keySet()) dummy.setItemSlot(each, each == slot ? line.umbrellas().get(0) : ItemStack.EMPTY);
        int own = Math.floorMod((int) Mth.getSeed(line.getBlockPos()), 360);
        float time = level.getGameTime() % 24000 + partialTick;
        float sway = 2.5F + 7F * level.getRainLevel(partialTick);
        pose.pushPose();
        pose.translate(0.5, LINE_HEIGHT, 0.5);
        if (line.getBlockState().getValue(Lines.AXIS) == Direction.Axis.Z) pose.mulPose(Axis.YP.rotationDegrees(90));
        pose.mulPose(Axis.XP.rotationDegrees(sway * Mth.sin(time * SWAY_SPEED * 2 + own)));
        pose.scale(CLOTHES_SCALE, CLOTHES_SCALE, CLOTHES_SCALE);
        pose.translate(0, -TOPS.getOrDefault(slot, 1F), 0);
        entities.getRenderer(dummy).render(dummy, 0, 0, pose, buffers, light);
        pose.popPose();
    }

    private void banner(StandBlockEntity arm, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = arm.getLevel();
        if (level == null || arm.umbrellas().isEmpty()) return;
        int own = Math.floorMod((int) Mth.getSeed(arm.getBlockPos()), 100);
        float time = level.getGameTime() % 24000 + partialTick;
        pose.pushPose();
        pose.translate(0.5, 12 / 16.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-arm.getBlockState().getValue(ParasolBannerBlock.FACING).toYRot()));
        pose.translate(0, 0, -0.5);
        pose.scale(2 / 3F, -2 / 3F, -2 / 3F); // the size of every banner in the game
        flag.xRot = (-0.0125F + 0.01F * Mth.cos(time * SWAY_SPEED + own)) * Mth.PI;
        flag.y = 0;
        BannerCloth.draw(flag, arm.umbrellas().get(0), pose, buffers, light, overlay);
        pose.popPose();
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
        pose.translate(0.5, hook.getBlockState().getValue(HangingUmbrellaBlock.LINE) ? 1 + HangingUmbrellaBlock.LINE_HEIGHT : 1, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(sway * Mth.sin(time * SWAY_SPEED + own)));
        pose.mulPose(Axis.ZP.rotationDegrees(sway * Mth.sin(time * SWAY_SPEED * 2 + own * 3)));
        pose.mulPose(Axis.YP.rotationDegrees(own % 31 - 15));
        pose.translate(0, -TIP, 0);
        items.render(umbrella, ItemDisplayContext.NONE, false, pose, buffers, light, overlay,
                UmbrellaModels.posed(items.getItemModelShaper().getItemModel(umbrella), umbrella, UmbrellaModels.OPEN));
        pose.popPose();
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

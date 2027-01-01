package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.RainOutfit;
import io.github.loaflover.brollies.UmbrellaKind;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Loaded by Forge on the client only. */
@Mod.EventBusSubscriber(modid = Brollies.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BrolliesForgeClient {
    private BrolliesForgeClient() {}

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        ItemPropertyFunction pose = (stack, level, entity, seed) -> UmbrellaModels.pose(stack);
        event.enqueueWork(() -> {
            for (Item item : Content.UMBRELLAS.values()) ItemProperties.register(item, UmbrellaModels.PROPERTY, pose);
            ItemProperties.register(RainOutfit.Piece.HAT.item(), UmbrellaModels.PROPERTY, pose);
            ItemProperties.register(Content.UMBRELLAS.get(UmbrellaKind.WOOL), UmbrellaModels.PATTERN, (stack, level, entity, seed) -> UmbrellaModels.pattern(stack));
            for (Item copper : List.of(Content.UMBRELLAS.get(UmbrellaKind.COPPER), Content.vaneItem, Content.chimesItem, Content.lightningParasolItem)) {
                ItemProperties.register(copper, UmbrellaModels.COPPER, (stack, level, entity, seed) -> UmbrellaModels.weathering(stack));
            }
        });
    }

    @SubscribeEvent
    static void colours(RegisterColorHandlersEvent.Item event) {
        for (Item item : Content.UMBRELLAS.values()) event.register(UmbrellaModels::tint, item);
        for (Item item : Content.OUTFIT.values()) event.register(UmbrellaModels::tint, item);
        event.register(UmbrellaModels::tint, Content.petCoatItem);
        event.register(UmbrellaModels::parasolTint, Content.parasolItem, Content.awningItem, Content.towelItem, Content.chairItem, Content.lanternItem);
    }

    @SubscribeEvent
    static void blockColours(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> UmbrellaModels.parasolTint(state), Content.parasol, Content.awning, Content.towel, Content.chair);
        event.register((state, level, pos, index) -> UmbrellaModels.bulbTint(state, index), Content.lights, Content.christmasLights, Content.colorfulLights);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Content.seatEntity, NoopRenderer::new);
        event.registerEntityRenderer(Content.lanternEntity, SkyLanternRenderer::new);
        event.registerBlockEntityRenderer(Content.standEntity, StandRenderer::new);
        event.registerBlockEntityRenderer(Content.chimesEntity, ChimesRenderer::new);
        event.registerBlockEntityRenderer(Content.vaneEntity, VaneRenderer::new);
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        addUmbrella(event.getRenderer(EntityType.VILLAGER));
        addUmbrella(event.getRenderer(EntityType.WANDERING_TRADER));
        addHeld(event.getRenderer(EntityType.WITCH));
        addHeld(event.getRenderer(EntityType.PILLAGER));
        addHeld(event.getRenderer(EntityType.VINDICATOR));
        addHeld(event.getRenderer(EntityType.EVOKER));
        addHeld(event.getRenderer(EntityType.ILLUSIONER));
        WolfRenderer wolf = event.getRenderer(EntityType.WOLF);
        if (wolf != null) wolf.addLayer(PetCoatLayer.wolf(wolf));
        CatRenderer cat = event.getRenderer(EntityType.CAT);
        if (cat != null) cat.addLayer(PetCoatLayer.cat(cat));
    }

    private static <T extends AbstractVillager, M extends EntityModel<T>> void addUmbrella(LivingEntityRenderer<T, M> renderer) {
        if (renderer != null) renderer.addLayer(new VillagerUmbrellaLayer<>(renderer));
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void addHeld(LivingEntityRenderer<T, M> renderer) {
        if (renderer != null) renderer.addLayer(new HeldUmbrellaLayer<>(renderer));
    }
}

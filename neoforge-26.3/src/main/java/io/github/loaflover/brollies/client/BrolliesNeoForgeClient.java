package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Content;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;

/** Loaded by NeoForge on the client only. */
@EventBusSubscriber(modid = Brollies.ID, value = Dist.CLIENT)
public final class BrolliesNeoForgeClient {
    private BrolliesNeoForgeClient() {}

    @SubscribeEvent
    static void itemColours(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Brollies.id("cloth"), UmbrellaModels.ClothTint.CODEC);
        event.register(Brollies.id("pattern"), UmbrellaModels.PatternTint.CODEC);
        event.register(Brollies.id("stripes"), UmbrellaModels.StripesTint.CODEC);
    }

    @SubscribeEvent
    static void itemChoices(RegisterSelectItemModelPropertyEvent event) {
        event.register(Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE);
        event.register(Brollies.id("weathering"), UmbrellaModels.Weathering.TYPE);
        event.register(Brollies.id("closed"), UmbrellaModels.Closed.TYPE);
    }

    @SubscribeEvent
    static void itemModels(RegisterItemModelsEvent event) {
        event.register(Brollies.id("glow_model"), GlowModel.Unbaked.CODEC);
    }

    @SubscribeEvent
    static void blockEntities(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Content.seatEntity, NoopRenderer::new);
        event.registerEntityRenderer(Content.lanternEntity, SkyLanternRenderer::new);
        event.registerBlockEntityRenderer(Content.standEntity, StandRenderer::new);
        event.registerBlockEntityRenderer(Content.chimesEntity, ChimesRenderer::new);
        event.registerBlockEntityRenderer(Content.vaneEntity, VaneRenderer::new);
    }

    @SubscribeEvent
    static void blockColours(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(UmbrellaModels.CLOTH, Content.parasol, Content.awning, Content.towel, Content.chair);
        for (Block lights : List.of(Content.lights, Content.christmasLights, Content.colorfulLights)) event.register(UmbrellaModels.bulbs(lights), lights);
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        VillagerRenderer villager = event.getRenderer(EntityTypes.VILLAGER);
        if (villager != null) villager.addLayer(new VillagerUmbrellaLayer<>(villager));
        WanderingTraderRenderer trader = event.getRenderer(EntityTypes.WANDERING_TRADER);
        if (trader != null) trader.addLayer(new VillagerUmbrellaLayer<>(trader));
        addHeld(event.getRenderer(EntityTypes.WITCH));
        addHeld(event.getRenderer(EntityTypes.PILLAGER));
        addHeld(event.getRenderer(EntityTypes.VINDICATOR));
        addHeld(event.getRenderer(EntityTypes.EVOKER));
        addHeld(event.getRenderer(EntityTypes.ILLUSIONER));
        WolfRenderer wolf = event.getRenderer(EntityTypes.WOLF);
        if (wolf != null) wolf.addLayer(PetCoatLayer.wolf(wolf));
        CatRenderer cat = event.getRenderer(EntityTypes.CAT);
        if (cat != null) cat.addLayer(PetCoatLayer.cat(cat));
    }

    private static <T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<S>> void addHeld(LivingEntityRenderer<T, S, M> renderer) {
        if (renderer != null) renderer.addLayer(new HeldUmbrellaLayer<>(renderer));
    }
}

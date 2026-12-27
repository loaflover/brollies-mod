package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Content;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.world.entity.EntityTypes;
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
    }

    @SubscribeEvent
    static void itemModels(RegisterItemModelsEvent event) {
        event.register(Brollies.id("glow_model"), GlowModel.Unbaked.CODEC);
    }

    @SubscribeEvent
    static void blockEntities(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Content.seatEntity, NoopRenderer::new);
        event.registerBlockEntityRenderer(Content.standEntity, StandRenderer::new);
        event.registerBlockEntityRenderer(Content.chimesEntity, ChimesRenderer::new);
    }

    @SubscribeEvent
    static void blockColours(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(UmbrellaModels.CLOTH, Content.parasol, Content.awning, Content.towel, Content.chair);
        event.register(UmbrellaModels.BULBS, Content.lights);
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        VillagerRenderer villager = event.getRenderer(EntityTypes.VILLAGER);
        if (villager != null) villager.addLayer(new VillagerUmbrellaLayer<>(villager));
        WanderingTraderRenderer trader = event.getRenderer(EntityTypes.WANDERING_TRADER);
        if (trader != null) trader.addLayer(new VillagerUmbrellaLayer<>(trader));
    }
}

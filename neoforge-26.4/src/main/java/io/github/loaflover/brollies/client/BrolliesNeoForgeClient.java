package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ChimesBlockEntity;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.SeatEntity;
import io.github.loaflover.brollies.StandBlockEntity;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Loaded by NeoForge on the client only. */
@EventBusSubscriber(modid = Brollies.ID, value = Dist.CLIENT)
public final class BrolliesNeoForgeClient {
    private BrolliesNeoForgeClient() {}

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, helper -> {
            helper.register(Brollies.id("cloth"), UmbrellaModels.ClothTint.CODEC);
            helper.register(Brollies.id("pattern"), UmbrellaModels.PatternTint.CODEC);
            helper.register(Brollies.id("stripes"), UmbrellaModels.StripesTint.CODEC);
        });
        event.register(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, helper -> helper.register(Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE));
        event.register(ClientRegistries.ITEM_MODEL_TYPE, helper -> helper.register(Brollies.id("glow_model"), GlowModel.Unbaked.CODEC));
        BlockEntityRendererProvider<StandBlockEntity, StandRenderer.State> stand = StandRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> helper.register(Brollies.id("umbrella_stand"), stand));
        BlockEntityRendererProvider<ChimesBlockEntity, ChimesRenderer.State> chimes = ChimesRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> helper.register(Brollies.id("wind_chimes"), chimes));
        EntityRendererProvider<SeatEntity> seat = NoopRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> helper.register(Brollies.id("seat"), seat));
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

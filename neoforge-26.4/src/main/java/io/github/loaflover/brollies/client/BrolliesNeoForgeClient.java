package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ChimesBlockEntity;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.SeatEntity;
import io.github.loaflover.brollies.SkyLantern;
import io.github.loaflover.brollies.StandBlockEntity;
import io.github.loaflover.brollies.VaneBlockEntity;
import java.util.List;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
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
        event.register(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, helper -> {
            helper.register(Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE);
            helper.register(Brollies.id("weathering"), UmbrellaModels.Weathering.TYPE);
            helper.register(Brollies.id("closed"), UmbrellaModels.Closed.TYPE);
        });
        event.register(ClientRegistries.ITEM_MODEL_TYPE, helper -> helper.register(Brollies.id("glow_model"), GlowModel.Unbaked.CODEC));
        BlockEntityRendererProvider<StandBlockEntity, StandRenderer.State> stand = StandRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> helper.register(Brollies.id("umbrella_stand"), stand));
        BlockEntityRendererProvider<ChimesBlockEntity, ChimesRenderer.State> chimes = ChimesRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> helper.register(Brollies.id("wind_chimes"), chimes));
        BlockEntityRendererProvider<VaneBlockEntity, VaneRenderer.State> vane = VaneRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> helper.register(Brollies.id("weather_vane"), vane));
        EntityRendererProvider<SeatEntity> seat = NoopRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> helper.register(Brollies.id("seat"), seat));
        EntityRendererProvider<SkyLantern> lantern = SkyLanternRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> helper.register(Brollies.id("sky_lantern"), lantern));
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

package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ChimesBlockEntity;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.SeatEntity;
import io.github.loaflover.brollies.SkyLantern;
import io.github.loaflover.brollies.StandBlockEntity;
import io.github.loaflover.brollies.VaneBlockEntity;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;

public class BrolliesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("cloth"), UmbrellaModels.ClothTint.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("pattern"), UmbrellaModels.PatternTint.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("stripes"), UmbrellaModels.StripesTint.CODEC);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Brollies.id("weathering"), UmbrellaModels.Weathering.TYPE);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Brollies.id("closed"), UmbrellaModels.Closed.TYPE);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, Brollies.id("glow_model"), GlowModel.Unbaked.CODEC);
        BlockColorRegistry.register(UmbrellaModels.CLOTH, Content.parasol, Content.awning, Content.towel, Content.chair);
        for (Block lights : List.of(Content.lights, Content.christmasLights, Content.colorfulLights)) BlockColorRegistry.register(UmbrellaModels.bulbs(lights), lights);
        BlockEntityRendererProvider<StandBlockEntity, StandRenderer.State> stand = StandRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Brollies.id("umbrella_stand"), stand);
        BlockEntityRendererProvider<ChimesBlockEntity, ChimesRenderer.State> chimes = ChimesRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Brollies.id("wind_chimes"), chimes);
        BlockEntityRendererProvider<VaneBlockEntity, VaneRenderer.State> vane = VaneRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Brollies.id("weather_vane"), vane);
        EntityRendererProvider<SeatEntity> seat = NoopRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Brollies.id("seat"), seat);
        EntityRendererProvider<SkyLantern> lantern = SkyLanternRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Brollies.id("sky_lantern"), lantern);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof VillagerRenderer villager) helper.register(new VillagerUmbrellaLayer<>(villager));
            else if (renderer instanceof WanderingTraderRenderer trader) helper.register(new VillagerUmbrellaLayer<>(trader));
            else if (renderer instanceof WitchRenderer witch) helper.register(new HeldUmbrellaLayer<>(witch));
            else if (renderer instanceof IllagerRenderer<?, ?> illager) helper.register(new HeldUmbrellaLayer<>(illager));
            else if (renderer instanceof WolfRenderer wolf) helper.register(PetCoatLayer.wolf(wolf));
            else if (renderer instanceof CatRenderer cat) helper.register(PetCoatLayer.cat(cat));
        });
    }
}

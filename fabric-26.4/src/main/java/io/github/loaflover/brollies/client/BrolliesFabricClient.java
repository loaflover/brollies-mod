package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.ChimesBlockEntity;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.SeatEntity;
import io.github.loaflover.brollies.StandBlockEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.core.Registry;

public class BrolliesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("cloth"), UmbrellaModels.ClothTint.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("pattern"), UmbrellaModels.PatternTint.CODEC);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Brollies.id("stripes"), UmbrellaModels.StripesTint.CODEC);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE);
        Registry.register(BuiltInClientRegistries.ITEM_MODEL_TYPE, Brollies.id("glow_model"), GlowModel.Unbaked.CODEC);
        BlockColorRegistry.register(UmbrellaModels.CLOTH, Content.parasol, Content.awning, Content.towel, Content.chair);
        BlockColorRegistry.register(UmbrellaModels.BULBS, Content.lights);
        BlockEntityRendererProvider<StandBlockEntity, StandRenderer.State> stand = StandRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Brollies.id("umbrella_stand"), stand);
        BlockEntityRendererProvider<ChimesBlockEntity, ChimesRenderer.State> chimes = ChimesRenderer::new;
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Brollies.id("wind_chimes"), chimes);
        EntityRendererProvider<SeatEntity> seat = NoopRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Brollies.id("seat"), seat);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof VillagerRenderer villager) helper.register(new VillagerUmbrellaLayer<>(villager));
            else if (renderer instanceof WanderingTraderRenderer trader) helper.register(new VillagerUmbrellaLayer<>(trader));
        });
    }
}

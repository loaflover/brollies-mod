package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Content;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.world.level.block.Block;

public class BrolliesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTintSources.ID_MAPPER.put(Brollies.id("cloth"), UmbrellaModels.ClothTint.CODEC);
        ItemTintSources.ID_MAPPER.put(Brollies.id("pattern"), UmbrellaModels.PatternTint.CODEC);
        ItemTintSources.ID_MAPPER.put(Brollies.id("stripes"), UmbrellaModels.StripesTint.CODEC);
        SelectItemModelProperties.ID_MAPPER.put(Brollies.id("pattern"), UmbrellaModels.Pattern.TYPE);
        SelectItemModelProperties.ID_MAPPER.put(Brollies.id("weathering"), UmbrellaModels.Weathering.TYPE);
        SelectItemModelProperties.ID_MAPPER.put(Brollies.id("closed"), UmbrellaModels.Closed.TYPE);
        ItemModels.ID_MAPPER.put(Brollies.id("glow_model"), GlowModel.Unbaked.CODEC);
        BlockColorRegistry.register(UmbrellaModels.CLOTH, Content.parasol, Content.awning, Content.towel, Content.chair);
        for (Block lights : List.of(Content.lights, Content.christmasLights, Content.colorfulLights)) BlockColorRegistry.register(UmbrellaModels.bulbs(lights), lights);
        EntityRenderers.register(Content.seatEntity, NoopRenderer::new);
        EntityRenderers.register(Content.lanternEntity, SkyLanternRenderer::new);
        BlockEntityRenderers.register(Content.standEntity, StandRenderer::new);
        BlockEntityRenderers.register(Content.chimesEntity, ChimesRenderer::new);
        BlockEntityRenderers.register(Content.vaneEntity, VaneRenderer::new);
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

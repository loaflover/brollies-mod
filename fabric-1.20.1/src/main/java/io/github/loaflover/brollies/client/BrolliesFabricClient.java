package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.RainOutfit;
import io.github.loaflover.brollies.UmbrellaKind;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class BrolliesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (Item item : Content.UMBRELLAS.values()) {
            ItemProperties.register(item, UmbrellaModels.PROPERTY, (stack, level, entity, seed) -> UmbrellaModels.pose(stack));
            ColorProviderRegistry.ITEM.register(UmbrellaModels::tint, item);
        }
        ItemProperties.register(RainOutfit.Piece.HAT.item(), UmbrellaModels.PROPERTY, (stack, level, entity, seed) -> UmbrellaModels.pose(stack));
        for (Item item : Content.OUTFIT.values()) ColorProviderRegistry.ITEM.register(UmbrellaModels::tint, item);
        ColorProviderRegistry.ITEM.register(UmbrellaModels::tint, Content.petCoatItem);
        ItemProperties.register(Content.UMBRELLAS.get(UmbrellaKind.WOOL), UmbrellaModels.PATTERN, (stack, level, entity, seed) -> UmbrellaModels.pattern(stack));
        for (Item copper : List.of(Content.UMBRELLAS.get(UmbrellaKind.COPPER), Content.vaneItem, Content.chimesItem, Content.lightningParasolItem)) {
            ItemProperties.register(copper, UmbrellaModels.COPPER, (stack, level, entity, seed) -> UmbrellaModels.weathering(stack));
        }
        ColorProviderRegistry.ITEM.register(UmbrellaModels::parasolTint, Content.parasolItem, Content.awningItem, Content.towelItem, Content.chairItem, Content.lanternItem);
        ColorProviderRegistry.BLOCK.register((state, level, pos, index) -> UmbrellaModels.parasolTint(state), Content.parasol, Content.awning, Content.towel, Content.chair);
        ColorProviderRegistry.BLOCK.register((state, level, pos, index) -> UmbrellaModels.bulbTint(state, index), Content.lights, Content.christmasLights, Content.colorfulLights);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), Content.parasol, Content.awning, Content.chimes, Content.lights, Content.christmasLights, Content.colorfulLights, Content.clothesline, Content.towel, Content.chair, Content.vane, Content.lightningParasol);
        for (Block mushroom : Content.MUSHROOM_PARASOLS.values()) BlockRenderLayerMap.INSTANCE.putBlock(mushroom, RenderType.cutout());
        EntityRendererRegistry.register(Content.seatEntity, NoopRenderer::new);
        EntityRendererRegistry.register(Content.lanternEntity, SkyLanternRenderer::new);
        BlockEntityRenderers.register(Content.standEntity, StandRenderer::new);
        BlockEntityRenderers.register(Content.chimesEntity, ChimesRenderer::new);
        BlockEntityRenderers.register(Content.vaneEntity, VaneRenderer::new);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof VillagerRenderer villager) helper.register(new VillagerUmbrellaLayer<>(villager));
            else if (renderer instanceof WanderingTraderRenderer trader) helper.register(new VillagerUmbrellaLayer<>(trader));
            else if (renderer instanceof WitchRenderer witch) helper.register(new HeldUmbrellaLayer<>(witch));
            else if (renderer instanceof IllagerRenderer<?> illager) helper.register(new HeldUmbrellaLayer<>(illager));
            else if (renderer instanceof WolfRenderer wolf) helper.register(PetCoatLayer.wolf(wolf));
            else if (renderer instanceof CatRenderer cat) helper.register(PetCoatLayer.cat(cat));
        });
    }
}

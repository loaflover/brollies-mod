package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Content;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;

public class BrolliesFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (Item item : Content.UMBRELLAS.values()) {
            ItemProperties.register(item, UmbrellaModels.PROPERTY, (stack, level, entity, seed) -> UmbrellaModels.currentPose());
            ColorProviderRegistry.ITEM.register(UmbrellaModels::tint, item);
        }
        ColorProviderRegistry.ITEM.register(UmbrellaModels::parasolTint, Content.parasolItem);
        ColorProviderRegistry.BLOCK.register((state, level, pos, index) -> UmbrellaModels.parasolTint(state), Content.parasol);
        BlockRenderLayerMap.INSTANCE.putBlock(Content.parasol, RenderType.cutout());
        BlockEntityRenderers.register(Content.standEntity, StandRenderer::new);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof VillagerRenderer villager) helper.register(new VillagerUmbrellaLayer<>(villager));
            else if (renderer instanceof WanderingTraderRenderer trader) helper.register(new VillagerUmbrellaLayer<>(trader));
        });
    }
}

package io.github.loaflover.brollies;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class BrolliesFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Config.load(FabricLoader.getInstance().getConfigDir());
        Content.sounds((id, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, sound));
        Content.blocks((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        Brellasmith.jobSites((id, site) -> Registry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, id, site));
        Brellasmith.professions((id, profession) -> Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id, profession));
        Content.items((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        Content.blockEntities((id, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type));
        Content.entities((id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, Brollies.id(DispenserUse.ID), DispenserUse.CODEC);
        Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Brollies.id(RareUmbrella.ID), RareUmbrella.CODEC);
        Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, Brollies.id(SmithFinish.ID), SmithFinish.CODEC);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Brollies.id("umbrellas"), Content.tab(FabricCreativeModeTab.builder()));
        Switch.register((id, rule) -> Registry.register(BuiltInRegistries.GAME_RULE, id, rule));
        Content.afterRegistration();
        ServerLifecycleEvents.SERVER_STARTING.register(Content::beforeWorlds);
    }
}

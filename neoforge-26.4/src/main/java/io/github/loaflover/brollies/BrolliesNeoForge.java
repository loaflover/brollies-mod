package io.github.loaflover.brollies;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Brollies.ID)
public class BrolliesNeoForge {
    public BrolliesNeoForge(IEventBus bus) {
        Config.load(FMLPaths.CONFIGDIR.get());
        bus.addListener(this::register);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Content::afterRegistration));
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> Content.beforeWorlds(event.getServer()));
    }

    private void register(RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, helper -> Content.sounds(helper::register));
        event.register(Registries.BLOCK, helper -> Content.blocks(helper::register));
        event.register(Registries.POINT_OF_INTEREST_TYPE, helper -> Brellasmith.jobSites(helper::register));
        event.register(Registries.VILLAGER_PROFESSION, helper -> Brellasmith.professions(helper::register));
        event.register(Registries.ITEM, helper -> Content.items(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Content.blockEntities(helper::register));
        event.register(Registries.ENTITY_TYPE, helper -> Content.entities(helper::register));
        event.register(Registries.DISPENSE_BEHAVIOR_TYPE, helper -> helper.register(Brollies.id(DispenserUse.ID), DispenserUse.CODEC));
        event.register(Registries.LOOT_FUNCTION_TYPE, helper -> {
            helper.register(Brollies.id(RareUmbrella.ID), RareUmbrella.CODEC);
            helper.register(Brollies.id(SmithFinish.ID), SmithFinish.CODEC);
        });
        event.register(Registries.GAME_RULE, helper -> Switch.register(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB,
                helper -> helper.register(Brollies.id("umbrellas"), Content.tab(CreativeModeTab.builder())));
    }
}

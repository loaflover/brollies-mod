package io.github.loaflover.brollies;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Brollies.ID)
public class BrolliesForge {
    public BrolliesForge() {
        Config.load(FMLPaths.CONFIGDIR.get());
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::register);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Content::afterRegistration));
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> Content.beforeWorlds(event.getServer()));
    }

    private void register(RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, helper -> Content.sounds(helper::register));
        event.register(Registries.BLOCK, helper -> Content.blocks(helper::register));
        event.register(Registries.POINT_OF_INTEREST_TYPE, helper -> Brellasmith.jobSites(helper::register));
        event.register(Registries.VILLAGER_PROFESSION, helper -> Brellasmith.professions(helper::register));
        event.register(Registries.ITEM, helper -> Content.items(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Content.blockEntities(helper::register));
        event.register(Registries.ENTITY_TYPE, helper -> Content.entities(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB,
                helper -> helper.register(Brollies.id("umbrellas"), Content.tab(CreativeModeTab.builder())));
    }
}

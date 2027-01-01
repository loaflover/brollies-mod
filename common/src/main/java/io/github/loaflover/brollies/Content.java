package io.github.loaflover.brollies;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
//#if old
import net.minecraft.world.entity.npc.VillagerTrades;
//#endif
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

/** Everything the mod adds. Each loader calls these when it is time to register. */
public final class Content {
    public static Block parasol;
    public static final Map<String, Block> MUSHROOM_PARASOLS = new LinkedHashMap<>();
    public static Block awning;
    public static Block chimes;
    public static Block hanging;
    public static Block lights;
    public static Block christmasLights;
    public static Block colorfulLights;
    public static Block clothesline;
    public static Block parasolBanner;
    public static Block stand;
    public static Block drum;
    public static Block sensor;
    public static Block towel;
    public static Block chair;
    public static Block vane;
    public static Block lightningParasol;
    public static Item parasolItem;
    public static Item awningItem;
    public static Item chimesItem;
    public static Item lightsItem;
    public static Item christmasLightsItem;
    public static Item colorfulLightsItem;
    public static Item clotheslineItem;
    public static Item sensorItem;
    public static Item standItem;
    public static Item drumItem;
    public static Item towelItem;
    public static Item chairItem;
    public static Item petCoatItem;
    public static Item lanternItem;
    public static Item vaneItem;
    public static Item lightningParasolItem;
    public static final Map<UmbrellaKind, Item> UMBRELLAS = new EnumMap<>(UmbrellaKind.class);
    public static final Map<RainOutfit.Piece, Item> OUTFIT = new EnumMap<>(RainOutfit.Piece.class);
    public static BlockEntityType<StandBlockEntity> standEntity;
    public static BlockEntityType<ChimesBlockEntity> chimesEntity;
    public static BlockEntityType<RainDrumBlockEntity> drumEntity;
    public static BlockEntityType<VaneBlockEntity> vaneEntity;
    public static EntityType<SeatEntity> seatEntity;
    public static EntityType<SkyLantern> lanternEntity;
    public static SoundEvent chimeSound;
    public static SoundEvent dullChimeSound;
    public static SoundEvent muffledChimeSound;
    public static SoundEvent drumSound;
    public static SoundEvent bounceSound;
    public static SoundEvent snowSound;
    public static SoundEvent splashSound;
    public static SoundEvent openSound;
    public static SoundEvent closeSound;
    public static SoundEvent lanternSound;
    public static SoundEvent vaneSound;

    private Content() {}

    public static void blocks(BiConsumer<ResourceLocation, Block> out) {
        out.accept(Brollies.id("patio_parasol"), parasol = new ParasolBlock());
        MUSHROOM_PARASOLS.put("red_mushroom_parasol", MushroomParasolBlock.bouncy(MapColor.COLOR_RED, 20, 19));
        MUSHROOM_PARASOLS.put("brown_mushroom_parasol", MushroomParasolBlock.bouncy(MapColor.DIRT, 16, 18));
        MUSHROOM_PARASOLS.put("crimson_mushroom_parasol", MushroomParasolBlock.glowing(MapColor.NETHER, 20, 19));
        MUSHROOM_PARASOLS.put("warped_mushroom_parasol", MushroomParasolBlock.glowing(MapColor.WARPED_WART_BLOCK, 17, 18));
        MUSHROOM_PARASOLS.forEach((id, block) -> out.accept(Brollies.id(id), block));
        out.accept(Brollies.id("awning"), awning = new AwningBlock());
        out.accept(Brollies.id("hanging_umbrella"), hanging = new HangingUmbrellaBlock());
        out.accept(Brollies.id("wind_chimes"), chimes = new WindChimesBlock());
        out.accept(Brollies.id("string_lights"), lights = new StringLightsBlock());
        out.accept(Brollies.id("christmas_lights"), christmasLights = new PatternLightsBlock(DyeColor.RED, DyeColor.GREEN, DyeColor.WHITE));
        out.accept(Brollies.id("colorful_lights"), colorfulLights = new PatternLightsBlock(DyeColor.RED, DyeColor.GREEN, DyeColor.BLUE, DyeColor.YELLOW));
        out.accept(Brollies.id("clothesline"), clothesline = new ClotheslineBlock());
        out.accept(Brollies.id("parasol_banner"), parasolBanner = new ParasolBannerBlock());
        out.accept(Brollies.id("umbrella_stand"), stand = new StandBlock());
        out.accept(Brollies.id("rain_sensor"), sensor = new RainSensorBlock());
        out.accept(Brollies.id("rain_drum"), drum = new RainDrumBlock());
        out.accept(Brollies.id("beach_towel"), towel = new BeachTowelBlock());
        out.accept(Brollies.id("deck_chair"), chair = new DeckChairBlock());
        out.accept(Brollies.id("weather_vane"), vane = new WeatherVaneBlock());
        out.accept(Brollies.id("lightning_parasol"), lightningParasol = new LightningParasolBlock());
    }

    /** Made by tools/make_sounds.py. */
    public static void sounds(BiConsumer<ResourceLocation, SoundEvent> out) {
        chimeSound = sound(out, "block.wind_chimes.ring");
        dullChimeSound = sound(out, "block.wind_chimes.ring_exposed");
        muffledChimeSound = sound(out, "block.wind_chimes.ring_weathered");
        drumSound = sound(out, "block.rain_drum.note");
        bounceSound = sound(out, "block.mushroom_parasol.bounce");
        snowSound = sound(out, "block.canopy.snow");
        splashSound = sound(out, "item.rubber_boots.splash");
        openSound = sound(out, "item.umbrella.open");
        closeSound = sound(out, "item.umbrella.close");
        lanternSound = sound(out, "entity.sky_lantern.release");
        vaneSound = sound(out, "block.weather_vane.creak");
    }

    private static SoundEvent sound(BiConsumer<ResourceLocation, SoundEvent> out, String name) {
        ResourceLocation id = Brollies.id(name);
        SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
        out.accept(id, sound);
        return sound;
    }

    public static void items(BiConsumer<ResourceLocation, Item> out) {
        for (UmbrellaKind kind : UmbrellaKind.values()) {
            Item item = Compat.umbrella(kind);
            UMBRELLAS.put(kind, item);
            out.accept(Brollies.id(kind.id), item);
        }
        for (RainOutfit.Piece piece : RainOutfit.Piece.values()) {
            Item item = new RainwearItem(piece);
            OUTFIT.put(piece, item);
            out.accept(Brollies.id(piece.id), item);
        }
        out.accept(Brollies.id("pet_raincoat"), petCoatItem = new PetRaincoatItem());
        out.accept(Brollies.id("patio_parasol"), parasolItem = new DescribedBlockItem(parasol, "tooltip.brollies.patio_parasol"));
        MUSHROOM_PARASOLS.forEach((id, block) -> out.accept(Brollies.id(id), new DescribedBlockItem(block, isBouncy(block) ? "tooltip.brollies.mushroom_parasol" : "tooltip.brollies.nether_parasol")));
        out.accept(Brollies.id("awning"), awningItem = new DescribedBlockItem(awning, "tooltip.brollies.awning"));
        out.accept(Brollies.id("wind_chimes"), chimesItem = new DescribedBlockItem(chimes, "tooltip.brollies.wind_chimes"));
        out.accept(Brollies.id("string_lights"), lightsItem = new LineItem(lights, "tooltip.brollies.string_lights"));
        out.accept(Brollies.id("christmas_lights"), christmasLightsItem = new LineItem(christmasLights, "tooltip.brollies.string_lights"));
        out.accept(Brollies.id("colorful_lights"), colorfulLightsItem = new LineItem(colorfulLights, "tooltip.brollies.string_lights"));
        out.accept(Brollies.id("clothesline"), clotheslineItem = new LineItem(clothesline, "tooltip.brollies.clothesline"));
        out.accept(Brollies.id("umbrella_stand"), standItem = new DescribedBlockItem(stand, "tooltip.brollies.umbrella_stand"));
        out.accept(Brollies.id("rain_sensor"), sensorItem = new DescribedBlockItem(sensor, "tooltip.brollies.rain_sensor"));
        out.accept(Brollies.id("rain_drum"), drumItem = new DescribedBlockItem(drum, "tooltip.brollies.rain_drum"));
        out.accept(Brollies.id("beach_towel"), towelItem = new DescribedBlockItem(towel, "tooltip.brollies.beach_towel"));
        out.accept(Brollies.id("deck_chair"), chairItem = new DescribedBlockItem(chair, "tooltip.brollies.deck_chair"));
        out.accept(Brollies.id("sky_lantern"), lanternItem = new SkyLanternItem());
        out.accept(Brollies.id("weather_vane"), vaneItem = new DescribedBlockItem(vane, "tooltip.brollies.weather_vane"));
        out.accept(Brollies.id("lightning_parasol"), lightningParasolItem = new DescribedBlockItem(lightningParasol, "tooltip.brollies.lightning_parasol"));
    }

    public static void blockEntities(BiConsumer<ResourceLocation, BlockEntityType<?>> out) {
        out.accept(Brollies.id("umbrella_stand"),
                //#if old
                standEntity = BlockEntityType.Builder.of(StandBlockEntity::new, stores()).build(null));
                //#else
                //$ standEntity = new BlockEntityType<>(StandBlockEntity::new, java.util.Set.of(stores())));
                //#endif
        out.accept(Brollies.id("wind_chimes"),
                //#if old
                chimesEntity = BlockEntityType.Builder.of(ChimesBlockEntity::new, chimes).build(null));
                //#else
                //$ chimesEntity = new BlockEntityType<>(ChimesBlockEntity::new, java.util.Set.of(chimes)));
                //#endif
        out.accept(Brollies.id("rain_drum"),
                //#if old
                drumEntity = BlockEntityType.Builder.of(RainDrumBlockEntity::new, drum).build(null));
                //#else
                //$ drumEntity = new BlockEntityType<>(RainDrumBlockEntity::new, java.util.Set.of(drum)));
                //#endif
        out.accept(Brollies.id("weather_vane"),
                //#if old
                vaneEntity = BlockEntityType.Builder.of(VaneBlockEntity::new, vane).build(null));
                //#else
                //$ vaneEntity = new BlockEntityType<>(VaneBlockEntity::new, java.util.Set.of(vane)));
                //#endif
    }

    public static void entities(BiConsumer<ResourceLocation, EntityType<?>> out) {
        out.accept(Brollies.id("seat"), seatEntity = Compat.build(EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                .sized(0, 0).fireImmune().noSummon().clientTrackingRange(10).updateInterval(20), "seat"));
        out.accept(Brollies.id("sky_lantern"), lanternEntity = Compat.build(EntityType.Builder.<SkyLantern>of(SkyLantern::new, MobCategory.MISC)
                .sized(0.7F, 0.9F).fireImmune().noSummon().noSave().clientTrackingRange(10).updateInterval(20), "sky_lantern"));
    }

    /** Everything whose stripes or paper come in 16 colours. Red is the one that has nothing written on it. */
    public static boolean isStriped(ItemStack stack) {
        return stack.is(parasolItem) || stack.is(awningItem) || stack.is(towelItem) || stack.is(chairItem) || stack.is(lanternItem);
    }

    /** Every block that keeps something, and so shares the block entity of the stand. */
    private static Block[] stores() {
        List<Block> out = new ArrayList<>(List.of(stand, hanging, clothesline, parasolBanner, parasol, awning, lightningParasol));
        out.addAll(MUSHROOM_PARASOLS.values());
        return out.toArray(Block[]::new);
    }

    public static CreativeModeTab tab(CreativeModeTab.Builder builder) {
        return builder.title(Component.translatable("itemGroup.brollies"))
                .icon(() -> Compat.dyed(DyeColor.RED))
                .displayItems((parameters, output) -> {
                    output.accept(UMBRELLAS.get(UmbrellaKind.WOOL));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.dyed(colour));
                    output.accept(UmbrellaPattern.STRIPES.on(Compat.dyed(DyeColor.WHITE), DyeColor.LIGHT_BLUE));
                    output.accept(UmbrellaPattern.DOTS.on(Compat.dyed(DyeColor.RED), DyeColor.WHITE));
                    output.accept(UmbrellaPattern.RIM.on(Compat.dyed(DyeColor.BLUE), DyeColor.YELLOW));
                    output.accept(UmbrellaPattern.CREEPER.on(Compat.dyed(DyeColor.LIME), DyeColor.BLACK));
                    output.accept(UmbrellaPattern.FLOWERS.on(Compat.dyed(DyeColor.GREEN), DyeColor.PINK));
                    output.accept(UmbrellaPattern.STARS.on(Compat.dyed(DyeColor.PURPLE), DyeColor.YELLOW));
                    output.accept(UmbrellaPattern.HEARTS.on(Compat.dyed(DyeColor.PINK), DyeColor.RED));
                    output.accept(UmbrellaPattern.MOON.on(Compat.dyed(DyeColor.BLACK), DyeColor.WHITE));
                    output.accept(UmbrellaPattern.FISH.on(Compat.dyed(DyeColor.CYAN), DyeColor.ORANGE));
                    output.accept(UmbrellaPattern.glowing(UmbrellaPattern.LIGHTNING.on(Compat.dyed(DyeColor.GRAY), DyeColor.YELLOW)));
                    output.accept(UMBRELLAS.get(UmbrellaKind.PAPER));
                    output.accept(UMBRELLAS.get(UmbrellaKind.COPPER));
                    output.accept(UMBRELLAS.get(UmbrellaKind.PHANTOM));
                    output.accept(UMBRELLAS.get(UmbrellaKind.RED_MUSHROOM));
                    output.accept(UMBRELLAS.get(UmbrellaKind.BROWN_MUSHROOM));
                    output.accept(UMBRELLAS.get(UmbrellaKind.CRIMSON_FUNGUS));
                    output.accept(UMBRELLAS.get(UmbrellaKind.WARPED_FUNGUS));
                    OUTFIT.values().forEach(output::accept);
                    output.accept(petCoatItem);
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.parasol(colour));
                    MUSHROOM_PARASOLS.values().forEach(output::accept);
                    output.accept(lightningParasolItem);
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.coloured(awningItem, colour));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.coloured(towelItem, colour));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.coloured(chairItem, colour));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.coloured(lanternItem, colour));
                    output.accept(chimesItem);
                    output.accept(lightsItem);
                    output.accept(christmasLightsItem);
                    output.accept(colorfulLightsItem);
                    output.accept(clotheslineItem);
                    output.accept(standItem);
                    output.accept(sensorItem);
                    output.accept(vaneItem);
                    output.accept(drumItem);
                }).build();
    }

    private static boolean isBouncy(Block block) {
        return block instanceof MushroomParasolBlock mushroom && mushroom.isBouncy();
    }

    /** Call once everything is registered. */
    public static void afterRegistration() {
        Compat.washableUmbrella(UMBRELLAS.get(UmbrellaKind.WOOL));
        OUTFIT.values().forEach(Compat::washable);
        Compat.washable(petCoatItem);
        Brellasmith.afterRegistration();
        Dispensers.register();
        //#if old
        Switch.register();
        // The wandering trader takes one thing from this list of eight, and two of them are ours.
        VillagerTrades.ItemListing rare = (trader, random) -> Compat.sold(UmbrellaPattern.rare(random), 8 + random.nextInt(7));
        VillagerTrades.WANDERING_TRADER_TRADES.computeIfPresent(2, (level, listings) -> {
            VillagerTrades.ItemListing[] more = Arrays.copyOf(listings, listings.length + 2);
            more[listings.length] = more[listings.length + 1] = rare;
            return more;
        });
        //#endif
    }

    /** Call when a server starts, before it loads its worlds. */
    public static void beforeWorlds(MinecraftServer server) {
        LightningParasolBlock.addToRods();
        VillageShops.add(server);
    }

    public static ItemStack stackOf(UmbrellaKind kind) {
        return new ItemStack(UMBRELLAS.get(kind));
    }
}

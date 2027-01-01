package io.github.loaflover.brollies;

import com.google.common.collect.ImmutableSet;
import io.github.loaflover.brollies.mixin.PoiTypesAccessor;
//#if old
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
//#endif
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
//#if old
import net.minecraft.world.entity.npc.VillagerTrades;
//#endif
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A villager who works at an umbrella stand and sells nearly everything in this mod. The mushroom and phantom things
 * have to be found, and the rare patterns stay with the wandering trader.
 */
public final class Brellasmith {
    public static final String ID = "brellasmith";
    private static final ResourceKey<PoiType> JOB_SITE = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Brollies.id(ID));

    private static PoiType jobSite;
    public static VillagerProfession profession;

    private Brellasmith() {}

    public static void jobSites(BiConsumer<ResourceLocation, PoiType> out) {
        out.accept(Brollies.id(ID), jobSite = new PoiType(ImmutableSet.copyOf(Content.stand.getStateDefinition().getPossibleStates()), 1, 1));
    }

    public static void professions(BiConsumer<ResourceLocation, VillagerProfession> out) {
        Predicate<Holder<PoiType>> stand = site -> site.is(JOB_SITE);
        //#if old
        profession = new VillagerProfession(ID, stand, stand, ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_SHEPHERD);
        //#else
        //$ it.unimi.dsi.fastutil.ints.Int2ObjectMap<ResourceKey<net.minecraft.world.item.trading.TradeSet>> trades = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
        //$ for (int level = 1; level <= 5; level++) trades.put(level, ResourceKey.create(Registries.TRADE_SET, Brollies.id(ID + "/level_" + level)));
        //$ profession = new VillagerProfession(net.minecraft.network.chat.Component.translatable("entity.brollies.villager.brellasmith"), stand, stand,
        //$         ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_SHEPHERD, trades);
        //#endif
        out.accept(Brollies.id(ID), profession);
    }

    /** Call once everything is registered. */
    static void afterRegistration() {
        // Fabric leaves it to the mod to say which blocks belong to a job. The other loaders have done it by now.
        Map<BlockState, Holder<PoiType>> known = PoiTypesAccessor.brollies$byState();
        for (BlockState state : jobSite.matchingStates()) {
            if (!PoiTypes.hasPoi(state)) known.put(state, BuiltInRegistries.POINT_OF_INTEREST_TYPE.wrapAsHolder(jobSite));
        }
        //#if old
        VillagerTrades.TRADES.put(profession, trades());
        //#endif
    }

    /** Stands from before version 1.7.0 are not in the game's list of places to work at. This adds one. */
    static void addJobSite(ServerLevel level, BlockPos pos) {
        PoiManager places = level.getPoiManager();
        if (places.getType(pos).isEmpty()) places.add(pos, BuiltInRegistries.POINT_OF_INTEREST_TYPE.wrapAsHolder(jobSite));
    }

    public static boolean is(Villager villager) {
        //#if old
        return villager.getVillagerData().getProfession() == profession;
        //#else
        //$ return villager.getVillagerData().profession().value() == profession;
        //#endif
    }

    /** How the Brellasmith finishes something: in a colour, and an umbrella with a pattern that players can make too. */
    public enum Finish {
        COLOURED, PATTERNED, GLOWING;

        public ItemStack apply(ItemStack plain, RandomSource random) {
            DyeColor colour = DyeColor.byId(random.nextInt(16));
            if (plain.is(Content.petCoatItem)) return Compat.dye(plain, java.util.List.of(colour));
            if (!plain.is(Content.UMBRELLAS.get(UmbrellaKind.WOOL))) {
                ItemStack out = Compat.coloured(plain.getItem(), colour);
                out.setCount(plain.getCount());
                return out;
            }
            ItemStack out = Compat.dyed(colour);
            if (this == COLOURED) return out;
            DyeColor picture = DyeColor.byId((colour.getId() + 1 + random.nextInt(15)) % 16);
            out = UmbrellaPattern.CRAFTABLE.get(random.nextInt(UmbrellaPattern.CRAFTABLE.size())).on(out, picture);
            return this == GLOWING ? UmbrellaPattern.glowing(out) : out;
        }
    }

    //#if old
    /** The newer versions have the same trades as data, made by tools/make_data.py. */
    private static Int2ObjectMap<VillagerTrades.ItemListing[]> trades() {
        Map<UmbrellaKind, Item> umbrellas = Content.UMBRELLAS;
        Map<RainOutfit.Piece, Item> outfit = Content.OUTFIT;
        Item umbrella = umbrellas.get(UmbrellaKind.WOOL);
        Int2ObjectMap<VillagerTrades.ItemListing[]> out = new Int2ObjectOpenHashMap<>();
        out.put(1, new VillagerTrades.ItemListing[]{
                buys(Items.WHITE_WOOL, 18, 16, 2), buys(Items.PAPER, 24, 16, 2),
                sells(umbrellas.get(UmbrellaKind.PAPER), 1, 2, 12, 1, null), sells(umbrella, 1, 4, 12, 2, Finish.COLOURED)});
        out.put(2, new VillagerTrades.ItemListing[]{
                buys(Items.BAMBOO, 32, 16, 10), buys(Items.RED_WOOL, 18, 16, 10), sells(Content.clotheslineItem, 8, 2, 12, 5, null),
                sells(Content.lightsItem, 8, 3, 12, 5, null), sells(Content.awningItem, 2, 3, 12, 5, Finish.COLOURED),
                sells(Content.towelItem, 1, 2, 12, 5, Finish.COLOURED), sells(Content.lanternItem, 4, 2, 12, 5, Finish.COLOURED)});
        out.put(3, new VillagerTrades.ItemListing[]{
                buys(Items.COPPER_INGOT, 12, 12, 20), sells(Content.chimesItem, 1, 4, 12, 10, null),
                sells(Content.parasolItem, 1, 5, 12, 10, Finish.COLOURED), sells(umbrella, 1, 6, 12, 10, Finish.PATTERNED),
                sells(outfit.get(RainOutfit.Piece.HAT), 1, 5, 12, 10, null), sells(outfit.get(RainOutfit.Piece.BOOTS), 1, 5, 12, 10, null),
                sells(Content.chairItem, 1, 3, 12, 10, Finish.COLOURED)});
        out.put(4, new VillagerTrades.ItemListing[]{
                buys(Items.BLUE_WOOL, 16, 12, 30), sells(umbrellas.get(UmbrellaKind.COPPER), 1, 9, 6, 15, null), sells(Content.sensorItem, 1, 6, 12, 15, null),
                sells(outfit.get(RainOutfit.Piece.COAT), 1, 9, 12, 15, null), sells(Content.petCoatItem, 1, 6, 12, 15, Finish.COLOURED)});
        out.put(5, new VillagerTrades.ItemListing[]{
                sells(Content.drumItem, 1, 10, 12, 30, null), sells(umbrella, 1, 12, 6, 30, Finish.GLOWING)});
        return out;
    }

    private static VillagerTrades.ItemListing buys(Item wanted, int count, int uses, int xp) {
        return (villager, random) -> Compat.trade(wanted, count, new ItemStack(Items.EMERALD), uses, xp);
    }

    private static VillagerTrades.ItemListing sells(Item goods, int count, int emeralds, int uses, int xp, Finish finish) {
        return (villager, random) -> {
            ItemStack plain = new ItemStack(goods, count);
            return Compat.trade(Items.EMERALD, emeralds, finish == null ? plain : finish.apply(plain, random), uses, xp);
        };
    }
    //#endif
}

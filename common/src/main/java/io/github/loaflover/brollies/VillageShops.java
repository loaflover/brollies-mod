package io.github.loaflover.brollies;

import com.mojang.datafixers.util.Pair;
import io.github.loaflover.brollies.mixin.TemplatePoolAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * Puts the shop of the Brellasmith on the list of houses that new villages choose from. It is added to the list as it is
 * when the server starts, so what data packs and other village mods have put there stays.
 */
public final class VillageShops {
    /**
     * How often it is on the list of each kind of village. Most job houses are there twice. Where streets are narrow it does
     * not fit into most gaps, so there it is tried more often. About one village in three ends up with a shop.
     */
    private static final Map<String, Integer> SHARES = Map.of("plains", 2, "desert", 6, "savanna", 3, "snowy", 3, "taiga", 4);

    private static List<StructurePoolElement> shops = List.of();
    /** The pieces of the village that this thread is laying out. */
    private static final ThreadLocal<List<?>> VILLAGE = new ThreadLocal<>();

    private VillageShops() {}

    /** Before the worlds are loaded. Every start reads the lists anew, so nothing is added twice. */
    public static void add(MinecraftServer server) {
        shops = List.of();
        if (!Config.shops) return;
        Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        List<StructurePoolElement> added = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : new TreeMap<>(SHARES).entrySet()) {
            String style = entry.getKey();
            int share = entry.getValue();
            StructureTemplatePool houses = pools.get(ResourceLocation.tryParse("minecraft:village/" + style + "/houses"));
            if (houses == null || houses.size() == 0) continue;
            StructurePoolElement shop = StructurePoolElement.legacy(Brollies.id("village/" + style + "_brellasmith").toString()).apply(StructureTemplatePool.Projection.RIGID);
            TemplatePoolAccessor list = (TemplatePoolAccessor) houses;
            for (int i = 0; i < share; i++) list.brollies$templates().add(shop);
            List<Pair<StructurePoolElement, Integer>> weights = new ArrayList<>(list.brollies$weights());
            weights.add(Pair.of(shop, share));
            list.brollies$setWeights(weights);
            added.add(shop);
        }
        shops = List.copyOf(added);
    }

    public static void layOut(List<?> pieces) {
        VILLAGE.set(pieces);
    }

    public static void done() {
        VILLAGE.remove();
    }

    /** One shop is enough for a village. Whoever asks for the houses to choose from gets the list without it. */
    public static void onlyOne(List<StructurePoolElement> choice) {
        List<?> pieces = VILLAGE.get();
        if (pieces == null || shops.isEmpty() || !has(choice)) return;
        for (Object piece : pieces) {
            if (piece instanceof PoolElementStructurePiece house && isShop(house.getElement())) {
                choice.removeIf(VillageShops::isShop);
                return;
            }
        }
    }

    private static boolean has(List<StructurePoolElement> choice) {
        for (StructurePoolElement element : choice) if (isShop(element)) return true;
        return false;
    }

    public static boolean isShop(StructurePoolElement element) {
        for (StructurePoolElement shop : shops) if (shop == element) return true;
        return false;
    }
}

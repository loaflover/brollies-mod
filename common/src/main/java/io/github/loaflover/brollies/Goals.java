package io.github.loaflover.brollies;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Our advancements. Each is given for doing something and never for having something, so nobody gets any for what they did before.
 * What they are called and where they stand in their tab is in data/brollies/advancement, made by tools/make_data.py.
 */
public final class Goals {
    /** The ones with more than one part have a part for each of these. */
    private static final Map<UmbrellaKind, String> SHROOMBRELLAS = Map.of(UmbrellaKind.RED_MUSHROOM, "red", UmbrellaKind.BROWN_MUSHROOM, "brown",
            UmbrellaKind.CRIMSON_FUNGUS, "crimson", UmbrellaKind.WARPED_FUNGUS, "warped");
    private static final String DONE = "done";
    /** How near somebody has to be to see lightning hit a parasol. */
    private static final double NEAR = 32;

    private Goals() {}

    private static void give(Player player, String goal) {
        if (player instanceof ServerPlayer there) Compat.award(there, goal, DONE);
    }

    /** About once a second for everybody who is kept dry by an umbrella. */
    static void dry(ServerPlayer player, ItemStack umbrella) {
        give(player, "root");
        if (umbrella.getItem() instanceof UmbrellaItemBase item && SHROOMBRELLAS.containsKey(item.kind)) Compat.award(player, "shroombrellas", SHROOMBRELLAS.get(item.kind));
    }

    static void crafted(Player player, ItemStack umbrella) {
        if (UmbrellaPattern.of(umbrella) != null) give(player, "pattern");
    }

    static void rodeSmoke(Player player) {
        give(player, "smoke");
    }

    static void hungUp(Player player) {
        give(player, "clothesline");
    }

    static void buried(Player closer) {
        give(closer, "snow");
    }

    static void dressedPet(Player owner) {
        give(owner, "raincoat");
    }

    static void letGo(Player player) {
        if (player.level().getSkyDarken() >= 4 && player.level().dimensionType().hasSkyLight()) give(player, "sky_lantern");
    }

    static void caught(ServerLevel level, BlockPos parasol) {
        for (ServerPlayer player : level.players()) if (parasol.closerToCenterThan(player.position(), NEAR)) give(player, "lightning");
    }

    public static void traded(Player player, boolean brellasmith) {
        if (brellasmith && player != null) give(player, "trade");
    }
}

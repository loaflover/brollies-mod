package io.github.loaflover.brollies;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Fifteen on/off switches in config/brollies.properties. Read once at start-up. */
public final class Config {
    public static boolean villagers = true;
    public static boolean lightning = true;
    public static boolean durability = true;
    public static boolean slowFalling = true;
    public static boolean campfireLift = true;
    public static boolean monsters = true;
    public static boolean chimes = true;
    public static boolean drips = true;
    public static boolean anyArmor = false;
    public static boolean christmas = true;
    public static boolean pets = true;
    public static boolean shops = true;
    public static boolean villagersRelax = true;
    public static boolean copperAgeing = true;
    public static boolean silentChimes = true;

    private Config() {}

    public static void load(Path configDir) {
        Path file = configDir.resolve("brollies.properties");
        Properties read = new Properties();
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                read.load(in);
            } catch (IOException | IllegalArgumentException e) {
                // Keep the owner's file as it is, so a typo does not wipe it.
                Brollies.LOG.warn("Could not read {}, using the defaults", file, e);
                return;
            }
        }
        villagers = flag(read, "villagers");
        lightning = flag(read, "lightning");
        durability = flag(read, "durability");
        slowFalling = flag(read, "slow_falling");
        campfireLift = flag(read, "campfire_lift");
        monsters = flag(read, "monsters");
        chimes = flag(read, "chimes");
        drips = flag(read, "drips");
        anyArmor = flag(read, "any_armor", false);
        christmas = flag(read, "christmas");
        pets = flag(read, "pets");
        shops = flag(read, "village_shops");
        villagersRelax = flag(read, "villagers_relax");
        copperAgeing = flag(read, "copper_ageing");
        silentChimes = flag(read, "silent_chimes");
        if (read.keySet().containsAll(List.of("villagers", "lightning", "durability", "slow_falling", "campfire_lift", "monsters", "chimes", "drips", "any_armor", "christmas",
                "pets", "village_shops", "villagers_relax", "copper_ageing", "silent_chimes"))) return;
        try {
            Files.createDirectories(configDir);
            Files.writeString(file, """
                    # Brollies settings. Use true or false, then restart the game or server.

                    # Villagers and wandering traders hold umbrellas in the rain.
                    # This one is only a visual effect, so each player sets it in their own game.
                    villagers=%s

                    # The copper umbrella pulls lightning towards its holder. Set on the server.
                    lightning=%s

                    # Umbrellas wear out. Set on the server.
                    durability=%s

                    # The phantom umbrella slows falls. Set on the server.
                    slow_falling=%s

                    # Campfire smoke lifts whoever holds a phantom umbrella. Set on the server.
                    campfire_lift=%s

                    # Some zombies and skeletons that spawn in the rain hold an umbrella. Each world has its own switch for this one,
                    # the game rule brollies:monster_umbrellas. What is here counts for worlds that do not have it yet.
                    monsters=%s

                    # Wind chimes ring by themselves. Each player sets this in their own game.
                    chimes=%s

                    # Rain drips from the edges of umbrellas, parasols and awnings. Each player sets this in their own game.
                    drips=%s

                    # Clotheslines take any armour, not just leather. Off unless you turn it on. Set on the server.
                    any_armor=%s

                    # In December the wind now and then plays a Christmas tune on wind chimes. Each player sets this in their own game.
                    christmas=%s

                    # Cats and wolves look for a dry place when it rains, also under their owner's umbrella. Each world has
                    # its own switch for this one, the game rule brollies:pets_shelter. What is here counts for worlds that do not have it yet.
                    pets=%s

                    # Some new villages have the shop of a Brellasmith. Set on the server.
                    village_shops=%s

                    # Villagers sit in deck chairs around midday, and go under parasols and awnings in the rain. Each world has
                    # its own switch for this one, the game rule brollies:villagers_relax. What is here counts for worlds that do not have it yet.
                    villagers_relax=%s

                    # Copper umbrellas, lightning parasols, weather vanes and wind chimes slowly turn green, and lightning cleans them. Set on the server.
                    copper_ageing=%s

                    # Wind chimes that are all green make no sound. Each world has its own switch for this one,
                    # the game rule brollies:silent_chimes. What is here counts for worlds that do not have it yet.
                    silent_chimes=%s
                    """.formatted(villagers, lightning, durability, slowFalling, campfireLift, monsters, chimes, drips, anyArmor, christmas, pets, shops, villagersRelax, copperAgeing, silentChimes));
        } catch (IOException e) {
            Brollies.LOG.warn("Could not write {}", file, e);
        }
    }

    private static boolean flag(Properties read, String key) {
        return flag(read, key, true);
    }

    private static boolean flag(Properties read, String key, boolean normal) {
        String value = read.getProperty(key, String.valueOf(normal)).trim();
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        Brollies.LOG.warn("Setting '{}' should be true or false, not '{}'. Using {}.", key, value, normal);
        return normal;
    }
}

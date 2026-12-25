package io.github.loaflover.brollies;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Seven on/off switches in config/brollies.properties. Read once at start-up. */
public final class Config {
    public static boolean villagers = true;
    public static boolean lightning = true;
    public static boolean durability = true;
    public static boolean slowFalling = true;
    public static boolean campfireLift = true;
    public static boolean monsters = true;
    public static boolean chimes = true;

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
        if (read.keySet().containsAll(List.of("villagers", "lightning", "durability", "slow_falling", "campfire_lift", "monsters", "chimes"))) return;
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

                    # Some zombies and skeletons that spawn in the rain hold an umbrella. Set on the server.
                    monsters=%s

                    # Wind chimes ring by themselves. Each player sets this in their own game.
                    chimes=%s
                    """.formatted(villagers, lightning, durability, slowFalling, campfireLift, monsters, chimes));
        } catch (IOException e) {
            Brollies.LOG.warn("Could not write {}", file, e);
        }
    }

    private static boolean flag(Properties read, String key) {
        String value = read.getProperty(key, "true").trim();
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        Brollies.LOG.warn("Setting '{}' should be true or false, not '{}'. Using true.", key, value);
        return true;
    }
}

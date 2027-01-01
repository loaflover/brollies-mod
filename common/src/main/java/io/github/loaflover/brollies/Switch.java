package io.github.loaflover.brollies;

import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
//#if old
import io.github.loaflover.brollies.mixin.BooleanValueInvoker;
import io.github.loaflover.brollies.mixin.GameRulesInvoker;
import net.minecraft.world.level.GameRules;
//#else
//$ import com.mojang.serialization.Codec;
//$ import java.util.function.BiConsumer;
//$ import net.minecraft.commands.arguments.BooleanArgument;
//$ import net.minecraft.resources.Identifier;
//$ import net.minecraft.world.flag.FeatureFlagSet;
//$ import net.minecraft.world.level.gamerules.GameRule;
//$ import net.minecraft.world.level.gamerules.GameRuleCategory;
//$ import net.minecraft.world.level.gamerules.GameRuleType;
//$ import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
//#endif

/** What mobs do with our things, and whether green chimes are silent. Each is a game rule, so every world has its own setting. A world that has none yet takes it from the settings file. */
public enum Switch {
    VILLAGERS_RELAX("villagers_relax", () -> Config.villagersRelax),
    PETS_SHELTER("pets_shelter", () -> Config.pets),
    MONSTER_UMBRELLAS("monster_umbrellas", () -> Config.monsters),
    SILENT_CHIMES("silent_chimes", () -> Config.silentChimes, false);

    private final String id;
    private final BooleanSupplier start;
    private final boolean mobs;
    //#if old
    private GameRules.Key<GameRules.BooleanValue> rule;
    //#else
    //$ private GameRule<Boolean> rule;
    //#endif

    Switch(String id, BooleanSupplier start) {
        this(id, start, true);
    }

    Switch(String id, BooleanSupplier start, boolean mobs) {
        this.id = id;
        this.start = start;
        this.mobs = mobs;
    }

    /** Only the server knows. */
    public boolean isOn(Level level) {
        //#if old
        return level instanceof ServerLevel world && world.getGameRules().getBoolean(rule);
        //#else
        //$ return level instanceof ServerLevel world && world.getGameRules().get(rule);
        //#endif
    }

    //#if old
    /** The name is written as the newer versions of the game write it. */
    static void register() {
        for (Switch each : values()) {
            each.rule = GameRulesInvoker.brollies$register(Brollies.ID + ":" + each.id, each.mobs ? GameRules.Category.MOBS : GameRules.Category.MISC, BooleanValueInvoker.brollies$create(each.start.getAsBoolean()));
        }
    }
    //#else
    //$ /** A world from before 26.1 has "true" or "false" in it as text. */
    //$ private static final Codec<Boolean> VALUE = Codec.withAlternative(Codec.BOOL, Codec.STRING, Boolean::parseBoolean);
    //$
    //$ public static void register(BiConsumer<Identifier, GameRule<Boolean>> out) {
    //$     for (Switch each : values()) {
    //$         each.rule = new GameRule<>(each.mobs ? GameRuleCategory.MOBS : GameRuleCategory.MISC, GameRuleType.BOOL, BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, VALUE,
    //$                 on -> on ? 1 : 0, each.start.getAsBoolean(), FeatureFlagSet.of());
    //$         out.accept(Brollies.id(each.id), each.rule);
    //$     }
    //$ }
    //#endif
}

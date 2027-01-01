//#if old: the new versions have no such class, and this file is left out there
package io.github.loaflover.brollies.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.class)
public interface GameRulesInvoker {
    @Invoker("register")
    static <T extends GameRules.Value<T>> GameRules.Key<T> brollies$register(String name, GameRules.Category category, GameRules.Type<T> type) {
        throw new AssertionError();
    }
}

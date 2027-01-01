//#if old: the new versions have no such class, and this file is left out there
package io.github.loaflover.brollies.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game keeps this to itself: a game rule that is on or off. */
@Mixin(GameRules.BooleanValue.class)
public interface BooleanValueInvoker {
    @Invoker("create")
    static GameRules.Type<GameRules.BooleanValue> brollies$create(boolean start) {
        throw new AssertionError();
    }
}

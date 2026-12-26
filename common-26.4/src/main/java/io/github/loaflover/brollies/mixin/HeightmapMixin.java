package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.AwningBlock;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Where rain stops is a list of blocks here, and an awning is on it. The list cannot say that a closed one is only a
 * roll of cloth at the wall, so that is said here.
 */
@Mixin(Heightmap.class)
abstract class HeightmapMixin {
    @Shadow @Final @Mutable private Predicate<BlockState> isOpaque;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void brollies$closedAwnings(CallbackInfo info) {
        Predicate<BlockState> listed = isOpaque;
        isOpaque = state -> listed.test(state) && !(state.getBlock() instanceof AwningBlock && !state.getValue(AwningBlock.OPEN));
    }
}

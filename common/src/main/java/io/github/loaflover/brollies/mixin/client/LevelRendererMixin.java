package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.RainCover;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Stops drawn rain at canopies. This is only for looks, so it steps aside (low priority,
 * require = 0) when a shader or performance mod wants to change the same calls.
 */
@Mixin(value = LevelRenderer.class, priority = 900)
abstract class LevelRendererMixin {
    @Redirect(method = "renderSnowAndRain", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private int brollies$rainStopsAtCanopy(Level level, Heightmap.Types type, int x, int z) {
        return RainCover.height(level, x, z, level.getHeight(type, x, z));
    }

    /** No splashes on the ground, or in mid-air, where a canopy catches the rain. */
    @Redirect(method = "tickRain", require = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/level/LevelReader;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos brollies$noSplash(LevelReader level, Heightmap.Types type, BlockPos pos) {
        BlockPos top = level.getHeightmapPos(type, pos);
        boolean covered = level instanceof Level real && RainCover.height(real, pos.getX(), pos.getZ(), top.getY()) > top.getY();
        return covered ? top.atY(level.getMinBuildHeight()) : top; // the game skips splashes at the bottom of the world
    }
}

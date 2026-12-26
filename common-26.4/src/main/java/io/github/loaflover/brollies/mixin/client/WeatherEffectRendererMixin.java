package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.RainCover;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Stops drawn rain at canopies. This is only for looks, so it steps aside (low priority,
 * require = 0) when a shader or performance mod wants to change the same calls.
 */
@Mixin(value = WeatherEffectRenderer.class, priority = 900)
abstract class WeatherEffectRendererMixin {
    @Redirect(method = "extractRenderState", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private int brollies$rainStopsAtCanopy(ClientLevel level, Heightmap.Types type, int x, int z) {
        return RainCover.height(level, x, z, level.getHeight(type, x, z));
    }
}

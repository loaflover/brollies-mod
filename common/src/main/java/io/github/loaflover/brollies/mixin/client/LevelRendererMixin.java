//#if old: the new versions have no such class, and this file is left out there
package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.Shelter;
import io.github.loaflover.brollies.client.Drips;
import io.github.loaflover.brollies.client.RainCover;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stops drawn rain at canopies. This is only for looks, so it steps aside (low priority,
 * require = 0) when a shader or performance mod wants to change the same calls.
 */
@Mixin(value = LevelRenderer.class, priority = 900)
abstract class LevelRendererMixin {
    @Shadow private ClientLevel level;

    @Inject(method = "tickRain", at = @At("HEAD"), require = 0)
    private void brollies$drip(Camera camera, CallbackInfo info) {
        if (level != null) Drips.tick(level, camera.getPosition());
    }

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

    /** Under cover the rain is muffled, as it is below a roof, and drops are heard tapping on the cloth. */
    @Redirect(method = "tickRain", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
    private void brollies$drumming(ClientLevel level, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, boolean delay) {
        Entity listener = Minecraft.getInstance().getCameraEntity();
        if (listener != null && (sound == SoundEvents.WEATHER_RAIN && Shelter.isSheltered(listener) || Shelter.isUnderParasol(listener))) {
            level.playLocalSound(pos, SoundEvents.WEATHER_RAIN_ABOVE, source, 0.1F, 0.5F, delay);
            level.playLocalSound(BlockPos.containing(listener.getEyePosition()).above(), SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, source,
                    0.3F, 1.2F + 0.6F * level.random.nextFloat(), false);
        } else {
            level.playLocalSound(pos, sound, source, volume, pitch, delay);
        }
    }
}

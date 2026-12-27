package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.ParasolBlockBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wind chimes and lanterns on parasols were plain blocks up to version 1.6.0, and awnings up to 1.7.0. In an older world nothing is stored for them
 * and the server has nothing to tell. Here the player's own game adds what it needs to draw them.
 */
@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {
    @Inject(method = "replaceWithPacketData", at = @At("RETURN"))
    private void brollies$addMissing(CallbackInfo info) {
        LevelChunk chunk = (LevelChunk) (Object) this;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            if (!sections[i].maybeHas(LevelChunkMixin::brollies$isDrawn)) continue;
            int bottom = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int n = 0; n < 4096; n++) {
                int x = n & 15, y = n >> 8, z = n >> 4 & 15;
                if (!brollies$isDrawn(sections[i].getBlockState(x, y, z))) continue;
                chunk.getBlockEntity(new BlockPos(chunk.getPos().getMinBlockX() + x, bottom + y, chunk.getPos().getMinBlockZ() + z), LevelChunk.EntityCreationType.IMMEDIATE);
            }
        }
    }

    private static boolean brollies$isDrawn(BlockState state) {
        return state.is(Content.chimes) || state.is(Content.awning) || state.getBlock() instanceof ParasolBlockBase && ParasolBlockBase.isTop(state);
    }
}

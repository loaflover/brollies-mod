package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.Lightning;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "findLightningTargetAround", at = @At("RETURN"), cancellable = true)
    private void brollies$attract(BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        BlockPos target = Lightning.redirect((ServerLevel) (Object) this, cir.getReturnValue());
        if (target != null) cir.setReturnValue(target);
    }

    /** No skeleton trap where a lightning rod is hit, nor where one of these is. If another mod is first here, that is all right. */
    @Redirect(method = "tickThunder", require = 0, expect = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean brollies$noTrap(BlockState state, TagKey<Block> tag) {
        return state.is(tag) || tag == BlockTags.LIGHTNING_RODS && state.is(Content.lightningParasol);
    }
}

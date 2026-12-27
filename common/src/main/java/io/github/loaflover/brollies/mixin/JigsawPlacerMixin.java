package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.VillageShops;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells VillageShops what a village has so far. If another mod changes this, a village may just get a second shop. */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
abstract class JigsawPlacerMixin {
    @Shadow @Final private List<? super PoolElementStructurePiece> pieces;

    @Inject(method = "tryPlacingChildren", at = @At("HEAD"), require = 0)
    private void brollies$layOut(CallbackInfo info) {
        VillageShops.layOut(pieces);
    }

    @Inject(method = "tryPlacingChildren", at = @At("RETURN"), require = 0)
    private void brollies$done(CallbackInfo info) {
        VillageShops.done();
    }
}

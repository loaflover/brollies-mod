package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.VillageShops;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplatePool.class)
abstract class TemplatePoolMixin {
    @Inject(method = "getShuffledTemplates", at = @At("RETURN"))
    private void brollies$onlyOneShop(RandomSource random, CallbackInfoReturnable<List<StructurePoolElement>> info) {
        VillageShops.onlyOne(info.getReturnValue());
    }
}

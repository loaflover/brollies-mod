package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.RainyMonsters;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every monster comes through here when it spawns: by itself, in a patrol or in a raid. */
@Mixin(Mob.class)
abstract class MobSpawnMixin {
    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void brollies$umbrella(CallbackInfoReturnable<SpawnGroupData> cir) {
        RainyMonsters.equip((Mob) (Object) this);
    }
}

package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.RainyMonsters;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Zombie.class, AbstractSkeleton.class})
abstract class MonsterSpawnMixin {
    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void brollies$umbrella(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        RainyMonsters.equip((Mob) (Object) this, random);
    }
}

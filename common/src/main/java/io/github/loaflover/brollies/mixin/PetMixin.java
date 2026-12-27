package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Config;
import io.github.loaflover.brollies.SeekShelterGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cats and wolves look for shelter. Both follow their owner at 6, and that has to come first. */
@Mixin({Wolf.class, Cat.class})
abstract class PetMixin extends TamableAnimal {
    private PetMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void brollies$seekShelter(CallbackInfo info) {
        if (Config.pets) goalSelector.addGoal(7, new SeekShelterGoal(this));
    }
}

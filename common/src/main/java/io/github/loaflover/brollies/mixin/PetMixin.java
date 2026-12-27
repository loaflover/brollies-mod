package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.Config;
import io.github.loaflover.brollies.PetCoat;
import io.github.loaflover.brollies.SeekShelterGoal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cats and wolves look for shelter, and wear raincoats. */
@Mixin({Wolf.class, Cat.class})
abstract class PetMixin extends TamableAnimal {
    private PetMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    /** Both follow their owner at 6, and that has to come first. */
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void brollies$seekShelter(CallbackInfo info) {
        if (Config.pets) goalSelector.addGoal(7, new SeekShelterGoal(this));
    }

    /** Their owner puts on a raincoat, or takes it off. Everything else they can be clicked with comes after that. */
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void brollies$raincoat(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        InteractionResult done = PetCoat.click(this, player, hand);
        if (done != null) info.setReturnValue(done);
    }
}

package io.github.loaflover.brollies.mixin;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import io.github.loaflover.brollies.Relax;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One more thing to do while at work, at the meeting point and at leisure. */
@Mixin(VillagerGoalPackages.class)
abstract class VillagerGoalPackagesMixin {
    @Inject(method = {"getWorkPackage", "getMeetPackage", "getIdlePackage"}, at = @At("RETURN"), cancellable = true)
    private static void brollies$relax(CallbackInfoReturnable<ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>>> cir) {
        cir.setReturnValue(ImmutableList.<Pair<Integer, ? extends BehaviorControl<? super Villager>>>builder()
                .addAll(cir.getReturnValue()).add(Pair.of(4, new Relax())).build());
    }
}

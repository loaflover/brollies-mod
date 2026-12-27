package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.SeatEntityBase;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On a beach towel a player lies as in a bed, but does not sleep. */
@Mixin(Player.class)
abstract class PlayerMixin {
    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void brollies$lie(CallbackInfo info) {
        Player self = (Player) (Object) this;
        if (SeatEntityBase.lies(self) == null) return;
        self.setPose(Pose.SLEEPING);
        info.cancel();
    }
}

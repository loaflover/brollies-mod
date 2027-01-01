package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.SeatEntityBase;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Seen from outside, the camera turns around the eyes. On a beach towel those are so low that it often had no room
 * but inside the head, so there it turns around a place above. The game only asks for the distance in that view.
 */
@Mixin(Camera.class)
abstract class CameraMixin {
    @Shadow private Entity entity;
    @Shadow private Vec3 position;

    @Shadow
    protected abstract void setPosition(Vec3 to);

    @Inject(method = "getMaxZoom", at = @At("HEAD"))
    private void brollies$aboveTowel(CallbackInfoReturnable<?> info) {
        if (!(entity instanceof LivingEntity lying) || SeatEntityBase.lies(lying) == null) return;
        Vec3 up = position.add(0, 0.9, 0);
        BlockPos pos = BlockPos.containing(up);
        if (entity.level().getBlockState(pos).getCollisionShape(entity.level(), pos).isEmpty()) setPosition(up);
    }
}

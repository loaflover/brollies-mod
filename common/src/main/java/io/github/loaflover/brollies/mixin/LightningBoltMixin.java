package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.LightningParasolBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lightning that comes down on a lightning parasol sets nothing on fire and hurts nobody. */
@Mixin(LightningBolt.class)
abstract class LightningBoltMixin {
    @Shadow
    private int life;

    /** It strikes in its first tick, and starts with 2. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void brollies$caught(CallbackInfo ci) {
        LightningBolt self = (LightningBolt) (Object) this;
        if (life == 2 && self.level() instanceof ServerLevel level) LightningParasolBlock.catches(level, self);
    }
}

package io.github.loaflover.brollies.mixin;

import io.github.loaflover.brollies.RainOutfit;
import io.github.loaflover.brollies.PetRaincoatItem;
import io.github.loaflover.brollies.RainwearItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rainwear that nobody has dyed is yellow, not brown like leather. */
@Mixin(DyedItemColor.class)
abstract class DyedItemColorMixin {
    @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
    private static void brollies$yellow(ItemStack stack, int other, CallbackInfoReturnable<Integer> info) {
        if ((stack.getItem() instanceof RainwearItem || stack.getItem() instanceof PetRaincoatItem) && !stack.has(DataComponents.DYED_COLOR)) info.setReturnValue(0xFF000000 | RainOutfit.YELLOW);
    }
}

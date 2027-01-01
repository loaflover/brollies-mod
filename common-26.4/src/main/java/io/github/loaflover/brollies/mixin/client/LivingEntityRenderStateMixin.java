package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.Dressed;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
abstract class LivingEntityRenderStateMixin implements Dressed {
    @Unique
    private int brollies$coat;
    @Unique
    private ItemStackRenderState brollies$held;
    @Unique
    private boolean brollies$lies;

    @Override
    public boolean brollies$lies() {
        return brollies$lies;
    }

    @Override
    public void brollies$lie(boolean lies) {
        brollies$lies = lies;
    }

    @Override
    public int brollies$coat() {
        return brollies$coat;
    }

    @Override
    public ItemStackRenderState brollies$held() {
        return brollies$held;
    }

    @Override
    public void brollies$dress(int coat, ItemStackRenderState held) {
        brollies$coat = coat;
        brollies$held = held;
    }
}

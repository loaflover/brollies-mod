package io.github.loaflover.brollies.mixin.client;

import io.github.loaflover.brollies.client.RainyVillager;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(VillagerRenderState.class)
abstract class VillagerRenderStateMixin implements RainyVillager {
    @Unique
    private final ItemStackRenderState brollies$umbrella = new ItemStackRenderState();

    @Override
    public ItemStackRenderState brollies$umbrella() {
        return brollies$umbrella;
    }

    @Unique
    private boolean brollies$sits;

    @Override
    public boolean brollies$sits() {
        return brollies$sits;
    }

    @Override
    public void brollies$sit(boolean sits) {
        brollies$sits = sits;
    }
}

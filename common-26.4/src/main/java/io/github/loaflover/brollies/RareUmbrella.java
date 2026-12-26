package io.github.loaflover.brollies;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/** "brollies:rare_pattern" in the wandering trader's data: turns the plain umbrella into one with a rare pattern. */
public final class RareUmbrella implements LootItemFunction {
    public static final String ID = "rare_pattern";
    public static final MapCodec<RareUmbrella> CODEC = MapCodec.unit(new RareUmbrella());

    private RareUmbrella() {}

    @Override
    public ItemStack apply(ItemStack plain, LootContext context) {
        return UmbrellaPattern.rare(context.getRandom());
    }

    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return CODEC;
    }

    @Override
    public void validate(ValidationContext context) {}
}

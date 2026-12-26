package io.github.loaflover.brollies;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/** "brollies:smith_finish" in the Brellasmith's data: gives something a random colour, or an umbrella a pattern as well. */
public final class SmithFinish implements LootItemFunction {
    public static final String ID = "smith_finish";
    public static final MapCodec<SmithFinish> CODEC = Codec.STRING.fieldOf("finish")
            .xmap(name -> new SmithFinish(Brellasmith.Finish.valueOf(name.toUpperCase(Locale.ROOT))), f -> f.finish.name().toLowerCase(Locale.ROOT));

    private final Brellasmith.Finish finish;

    private SmithFinish(Brellasmith.Finish finish) {
        this.finish = finish;
    }

    @Override
    public ItemStack apply(ItemStack plain, LootContext context) {
        return finish.apply(plain, context.getRandom());
    }

    @Override
    public MapCodec<? extends LootItemFunction> codec() {
        return CODEC;
    }

    @Override
    public void validate(ValidationContext context) {}
}

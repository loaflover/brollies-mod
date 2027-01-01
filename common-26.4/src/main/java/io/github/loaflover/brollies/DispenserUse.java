package io.github.loaflover.brollies;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** An item says which file in data/brollies/dispense_behavior it goes by, and "brollies:use" in such a file leads here. */
public final class DispenserUse implements DispenseBehavior {
    public static final String ID = "use";
    private static final DispenserUse INSTANCE = new DispenserUse();
    public static final MapCodec<DispenserUse> CODEC = MapCodec.unit(INSTANCE);
    /** The file for everything that has a use of its own. */
    static final ResourceKey<List<DispenseBehavior>> FILE = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Brollies.id(ID));
    private static final Map<Item, Dispensers.Use> USES = new HashMap<>();

    private DispenserUse() {}

    static void set(Item item, Dispensers.Use how) {
        USES.put(item, how);
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack) {
        Dispensers.Use how = USES.get(stack.getItem());
        int had = stack.getCount();
        if (how == null || !how.at(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)), stack)) return DispenseResult.failure();
        if (stack.getCount() == had) stack.shrink(1);
        return DispenseResult.success(stack);
    }

    @Override
    public MapCodec<DispenserUse> codec() {
        return CODEC;
    }
}

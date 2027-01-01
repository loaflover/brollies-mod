package io.github.loaflover.brollies;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** From 26.4 on this is data. */
final class DispenserUse {
    private DispenserUse() {}

    static void set(Item item, Dispensers.Use how) {
        DispenserBlock.registerBehavior(item, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                int had = stack.getCount();
                setSuccess(how.at(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)), stack));
                if (isSuccess() && stack.getCount() == had) stack.shrink(1);
                return stack;
            }
        });
    }
}

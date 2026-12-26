package io.github.loaflover.brollies;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What hangs at one side of the pole of a parasol. */
public enum Lamp implements StringRepresentable {
    NONE(0), LANTERN(15), SOUL(10);

    /** The same as the lantern gives when it hangs anywhere else. */
    public final int brightness;

    Lamp(int brightness) {
        this.brightness = brightness;
    }

    public Item item() {
        return switch (this) {
            case NONE -> Items.AIR;
            case LANTERN -> Items.LANTERN;
            case SOUL -> Items.SOUL_LANTERN;
        };
    }

    /** What it looks like. Not for NONE. */
    public BlockState hanging() {
        return (this == SOUL ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, true);
    }

    /** How a parasol writes down which ones it has. */
    char letter() {
        return this == NONE ? '-' : this == LANTERN ? 'l' : 's';
    }

    static Lamp of(char letter) {
        return letter == 'l' ? LANTERN : letter == 's' ? SOUL : NONE;
    }

    public static Lamp of(ItemStack stack) {
        return stack.is(Items.LANTERN) ? LANTERN : stack.is(Items.SOUL_LANTERN) ? SOUL : NONE;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}

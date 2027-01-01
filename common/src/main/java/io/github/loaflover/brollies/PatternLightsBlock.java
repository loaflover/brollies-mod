package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * String lights whose bulbs have a row of colours that starts at the end they were hung from and goes on from block to block.
 * A piece that is painted becomes an ordinary one, and the others keep their colours.
 */
public class PatternLightsBlock extends StringLightsBlock {
    /** Which colour the first bulb of this piece has, counted from the end they were hung from. */
    private static final IntegerProperty FIRST = IntegerProperty.create("first", 0, 3);
    /** They were hung from the east or south end. */
    private static final BooleanProperty BACKWARDS = BooleanProperty.create("backwards");

    private final List<DyeColor> colours;

    public PatternLightsBlock(DyeColor... colours) {
        this.colours = List.of(colours);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        addShared(builder);
        builder.add(FIRST, BACKWARDS);
    }

    @Override
    protected BlockState start(BlockState state) {
        return state.setValue(FIRST, 0).setValue(BACKWARDS, false);
    }

    @Override
    DyeColor colour(BlockState state, int bulb) {
        return colours.get((state.getValue(FIRST) + (state.getValue(BACKWARDS) ? BULBS - 1 - bulb : bulb)) % colours.size());
    }

    @Override
    BlockState piece(BlockState state, int index, boolean forwards) {
        return state.setValue(FIRST, index * BULBS % colours.size()).setValue(BACKWARDS, !forwards);
    }

    @Override
    BlockState endsSwapped(BlockState state) {
        return state.cycle(BACKWARDS);
    }

    @Override
    protected BlockState painted(BlockState state, DyeColor colour) {
        return ((StringLightsBlock) Content.lights).like(state).setValue(COLOR, colour);
    }
}

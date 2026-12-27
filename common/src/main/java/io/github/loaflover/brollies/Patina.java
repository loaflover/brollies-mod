package io.github.loaflover.brollies;

import java.util.Locale;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * How our copper things turn green: in the four steps of the game, as fast as the game's own copper blocks. Honeycomb keeps them as
 * they are, and an axe takes off first the wax and then one step after the other.
 */
public final class Patina {
    public enum Stage implements StringRepresentable {
        UNAFFECTED, EXPOSED, WEATHERED, OXIDIZED;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        private Stage step(int by) {
            return values()[ordinal() + by];
        }
    }

    public static final EnumProperty<Stage> STAGE = EnumProperty.create("weathering", Stage.class);
    public static final BooleanProperty WAXED = BooleanProperty.create("waxed");

    /** What the game uses for its own copper: the chance in a random tick, how far it looks for other copper, and how much slower the first step is. */
    private static final float CHANCE = 0.05688889F;
    private static final int REACH = 4;
    private static final float FIRST_STEP = 0.75F;
    /**
     * A held umbrella only ages while it keeps off rain. This is the chance each time when it could also lose a point of durability,
     * about every five seconds. So a step takes about 15 minutes of rain, and it is all green after 45. A new one lasts about an hour.
     */
    private static final int UMBRELLA_STEP = 180;

    private static final String STAGE_KEY = "brollies_weathering";
    private static final String WAXED_KEY = "brollies_waxed";

    /** The clouds of small sparks the game shows for these. */
    private static final int WAX_ON = 3003, WAX_OFF = 3004, SCRAPE = 3005;

    private Patina() {}

    /** A block of ours that ages. */
    public interface Copper {
        /** Changes all the blocks that belong together. */
        default void change(Level level, BlockPos pos, UnaryOperator<BlockState> how) {
            level.setBlock(pos, how.apply(level.getBlockState(pos)), Block.UPDATE_ALL);
        }

        /** Whether this is the block that counts, where several belong together. */
        default boolean counts(BlockState state) {
            return true;
        }
    }

    static void addTo(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, WAXED);
    }

    static BlockState fresh(BlockState state) {
        return state.setValue(STAGE, Stage.UNAFFECTED).setValue(WAXED, false);
    }

    static boolean ages(BlockState state) {
        return !state.getValue(WAXED) && state.getValue(STAGE) != Stage.OXIDIZED && ((Copper) state.getBlock()).counts(state);
    }

    /** The game's own rule: copper waits for younger copper around it, and goes faster next to older copper. */
    static void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!Config.copperAgeing || !ages(state) || random.nextFloat() >= CHANCE) return;
        int own = state.getValue(STAGE).ordinal();
        int same = 0;
        int older = 0;
        for (BlockPos near : BlockPos.withinManhattan(pos, REACH, REACH, REACH)) {
            if (near.distManhattan(pos) > REACH) break;
            if (near.equals(pos)) continue;
            int other = stage(level.getBlockState(near));
            if (other < 0) continue;
            if (other < own) return;
            if (other > own) older++;
            else same++;
        }
        float share = (older + 1F) / (older + same + 1F);
        if (random.nextFloat() < share * share * (own == 0 ? FIRST_STEP : 1)) {
            ((Copper) state.getBlock()).change(level, pos, s -> s.setValue(STAGE, s.getValue(STAGE).step(1)));
        }
    }

    /** Which step this block is at, or -1 when it is no copper, or waxed, which the game does not count either. */
    private static int stage(BlockState state) {
        if (state.getBlock() instanceof Copper copper) return copper.counts(state) && !state.getValue(WAXED) ? state.getValue(STAGE).ordinal() : -1;
        return state.getBlock() instanceof ChangeOverTimeBlock<?> block && block.getAge() instanceof WeatheringCopper.WeatherState age ? age.ordinal() : -1;
    }

    private static boolean isAxe(ItemStack stack) {
        return stack.is(ItemTags.AXES);
    }

    /** Someone used honeycomb or an axe on it. False when this changes nothing. */
    static boolean click(Level level, BlockPos pos, Player player, InteractionHand hand) {
        BlockState state = level.getBlockState(pos);
        ItemStack held = player.getItemInHand(hand);
        boolean waxed = state.getValue(WAXED);
        UnaryOperator<BlockState> how;
        if (held.is(Items.HONEYCOMB) && !waxed) how = s -> s.setValue(WAXED, true);
        else if (isAxe(held) && waxed) how = s -> s.setValue(WAXED, false);
        else if (isAxe(held) && state.getValue(STAGE) != Stage.UNAFFECTED) how = s -> s.setValue(STAGE, s.getValue(STAGE).step(-1));
        else return false;
        if (level.isClientSide) return true;
        boolean wax = held.is(Items.HONEYCOMB);
        ((Copper) state.getBlock()).change(level, pos, how);
        level.levelEvent(null, wax ? WAX_ON : waxed ? WAX_OFF : SCRAPE, pos, 0);
        if (!wax) level.playSound(null, pos, waxed ? SoundEvents.AXE_WAX_OFF : SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1, 1);
        use(player, hand);
        return true;
    }

    private static void use(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (isAxe(held)) Compat.damageHeld(player, hand);
        else if (!player.getAbilities().instabuild) held.shrink(1);
    }

    // ---- as an item

    public static Stage stage(ItemStack stack) {
        String id = isUmbrella(stack) ? Compat.extra(stack).getString(STAGE_KEY) : isBlock(stack) ? Compat.state(stack, STAGE) : "";
        for (Stage stage : Stage.values()) if (stage.getSerializedName().equals(id)) return stage;
        return Stage.UNAFFECTED;
    }

    public static boolean isWaxed(ItemStack stack) {
        return isUmbrella(stack) ? Compat.extra(stack).getBoolean(WAXED_KEY) : isBlock(stack) && Compat.state(stack, WAXED).equals("true");
    }

    private static boolean isUmbrella(ItemStack stack) {
        return stack.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind == UmbrellaKind.COPPER;
    }

    private static boolean isBlock(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof Copper;
    }

    /** New ones have nothing written on them, so that they stack. */
    static ItemStack item(BlockState state) {
        ItemStack out = new ItemStack(state.getBlock());
        if (state.getValue(STAGE) != Stage.UNAFFECTED) Compat.setState(out, STAGE, state.getValue(STAGE).getSerializedName());
        if (state.getValue(WAXED)) Compat.setState(out, WAXED, "true");
        return out;
    }

    /** "Waxed Exposed Copper Umbrella", as the game names its copper. */
    static Component name(ItemStack stack, Component plain) {
        Stage stage = stage(stack);
        Component out = stage == Stage.UNAFFECTED ? plain : Component.translatable("copper.brollies." + stage.getSerializedName(), plain);
        return isWaxed(stack) ? Component.translatable("copper.brollies.waxed", out) : out;
    }

    private static void write(ItemStack umbrella, Stage stage, boolean waxed) {
        CompoundTag extra = Compat.extra(umbrella).copy();
        if (stage == Stage.UNAFFECTED) extra.remove(STAGE_KEY);
        else extra.putString(STAGE_KEY, stage.getSerializedName());
        if (waxed) extra.putBoolean(WAXED_KEY, true);
        else extra.remove(WAXED_KEY);
        Compat.setExtra(umbrella, extra);
    }

    /** An umbrella that keeps rain off someone, about every five seconds. */
    static void rainOn(LivingEntity holder, ItemStack umbrella) {
        if (!Config.copperAgeing || !isUmbrella(umbrella) || isWaxed(umbrella) || stage(umbrella) == Stage.OXIDIZED) return;
        if (holder.getRandom().nextInt(UMBRELLA_STEP) == 0) write(umbrella, stage(umbrella).step(1), false);
    }

    /** A copper umbrella in one hand and honeycomb or an axe in the other. False when this changes nothing. */
    static boolean treat(Level level, Player player, InteractionHand hand) {
        ItemStack umbrella = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack tool = player.getItemInHand(other);
        if (!isUmbrella(umbrella)) return false;
        Stage stage = stage(umbrella);
        boolean waxed = isWaxed(umbrella);
        SoundEvent sound;
        if (tool.is(Items.HONEYCOMB) && !waxed) sound = SoundEvents.HONEYCOMB_WAX_ON;
        else if (isAxe(tool) && waxed) sound = SoundEvents.AXE_WAX_OFF;
        else if (isAxe(tool) && stage != Stage.UNAFFECTED) sound = SoundEvents.AXE_SCRAPE;
        else return false;
        if (level.isClientSide) return true;
        write(umbrella, isAxe(tool) && !waxed ? stage.step(-1) : stage, !waxed && !isAxe(tool));
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1, 1);
        use(player, other);
        return true;
    }
}

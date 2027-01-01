package io.github.loaflover.brollies.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.loaflover.brollies.Brollies;
import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.Content;
import io.github.loaflover.brollies.ParasolBlockBase;
import io.github.loaflover.brollies.ParasolColours;
import io.github.loaflover.brollies.Patina;
import io.github.loaflover.brollies.StringLightsBlock;
import io.github.loaflover.brollies.UmbrellaItemBase;
import io.github.loaflover.brollies.UmbrellaKind;
import io.github.loaflover.brollies.UmbrellaPattern;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Each umbrella has three looks: a flat icon, an open 3D model and a closed 3D model. The files in assets/brollies/items
 * choose between the first two by where it is drawn. Where this mod draws one itself, it asks for "umbrella_open" or
 * "umbrella_closed" by name. What those files need to know about an umbrella is here.
 */
public final class UmbrellaModels {
    private static final int[] PATTERN_COLOURS = new int[DyeColor.values().length];

    static {
        for (DyeColor colour : DyeColor.values()) PATTERN_COLOURS[colour.getId()] = 0xFF000000 | Compat.dyeColour(colour);
    }

    /** The tint index of everything that belongs to a pattern. */
    public static final int PATTERN_TINT = 2;

    private UmbrellaModels() {}

    /** Prepares an umbrella for drawing, open or closed. */
    static void pose(ItemStackRenderState out, ItemStack umbrella, boolean open, Level level) {
        ItemStack posed = umbrella.copy();
        if (umbrella.getItem() instanceof UmbrellaItemBase item) {
            posed.set(DataComponents.ITEM_MODEL, Brollies.id(item.kind.id + (open ? "_open" : "_closed")));
        }
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(out, posed, ItemDisplayContext.NONE, level, null, 0);
    }

    static boolean glows(ItemStack stack) {
        return stack.is(Content.UMBRELLAS.get(UmbrellaKind.WOOL)) && UmbrellaPattern.glows(stack);
    }

    /** The bulbs of string lights: warm unless dyed, and dark when they are off. */
    private static int bulbTint(BlockState state, int bulb) {
        DyeColor colour = StringLightsBlock.colourOf(state, bulb);
        int rgb = colour == DyeColor.WHITE ? state.is(Content.lights) ? 0xFFDF9A : 0xFFF0D2
                : colour == DyeColor.GREEN ? 0x3F9F38 : Compat.dyeColour(colour); // green dye is olive, and no lamp is
        return state.getValue(StringLightsBlock.LIT) ? shining(rgb) : 0xFF000000 | (rgb >> 2 & 0x3F3F3F) + 0x101010;
    }

    /** As bright as the colour gets, and a little to white. */
    private static int shining(int rgb) {
        int most = Math.max(rgb & 0xFF, Math.max(rgb >> 8 & 0xFF, rgb >> 16 & 0xFF));
        float more = Math.min(2, 245F / most);
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int part = Math.min(255, (int) ((rgb >> shift & 0xFF) * more));
            out |= part + (255 - part) / 8 << shift;
        }
        return out;
    }

    /** Part of the way to white, because light looks paler than paint. */
    private static int paler(int rgb) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int part = rgb >> shift & 0xFF;
            out |= part + (255 - part) * 2 / 5 << shift;
        }
        return out;
    }

    private static int patternTint(ItemStack stack) {
        int colour = PATTERN_COLOURS[UmbrellaPattern.colourOf(stack).getId()];
        return UmbrellaPattern.glows(stack) ? paler(colour) : colour;
    }

    /** For blocks: the first number is for faces with tint index 0. */
    public static List<BlockTintSource> bulbs(Block lights) {
        List<BlockTintSource> out = new ArrayList<>();
        for (int i = 0; i < StringLightsBlock.BULBS; i++) {
            int bulb = i;
            out.add(new BlockTint(state -> bulbTint(state, bulb), Set.copyOf(lights.getStateDefinition().getProperties())));
        }
        return out;
    }

    private static final BlockTint STRIPES = new BlockTint(state -> ParasolColours.of(state.getValue(ParasolBlockBase.COLOR)), Set.of(ParasolBlockBase.COLOR));
    public static final List<BlockTintSource> CLOTH = List.of(STRIPES, STRIPES);

    private record BlockTint(ToIntFunction<BlockState> colour, Set<Property<?>> relevantProperties) implements BlockTintSource {
        @Override
        public int color(BlockState state) {
            return colour.applyAsInt(state);
        }
    }

    /** "brollies:cloth" in the item files: the dye on an umbrella. */
    public record ClothTint() implements ItemTintSource {
        public static final MapCodec<ClothTint> CODEC = MapCodec.unit(new ClothTint());

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity holder) {
            return 0xFF000000 | Compat.colour(stack);
        }

        @Override
        public MapCodec<ClothTint> type() {
            return CODEC;
        }
    }

    /** "brollies:pattern": the colour of the picture on an umbrella. */
    public record PatternTint() implements ItemTintSource {
        public static final MapCodec<PatternTint> CODEC = MapCodec.unit(new PatternTint());

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity holder) {
            return patternTint(stack);
        }

        @Override
        public MapCodec<PatternTint> type() {
            return CODEC;
        }
    }

    /** "brollies:stripes": the colour of a parasol or awning. */
    public record StripesTint() implements ItemTintSource {
        public static final MapCodec<StripesTint> CODEC = MapCodec.unit(new StripesTint());

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity holder) {
            return ParasolColours.of(Compat.stripes(stack));
        }

        @Override
        public MapCodec<StripesTint> type() {
            return CODEC;
        }
    }

    /** "brollies:pattern" as a choice between models: the name of the picture, or nothing. */
    public record Pattern() implements SelectItemModelProperty<String> {
        public static final SelectItemModelProperty.Type<Pattern, String> TYPE = SelectItemModelProperty.Type.create(MapCodec.unit(new Pattern()), Codec.STRING);

        @Override
        public String get(ItemStack stack, ClientLevel level, LivingEntity holder, int seed, ItemDisplayContext context) {
            UmbrellaPattern pattern = UmbrellaPattern.of(stack);
            return pattern == null ? null : pattern.id();
        }

        @Override
        public Codec<String> valueCodec() {
            return Codec.STRING;
        }

        @Override
        public SelectItemModelProperty.Type<Pattern, String> type() {
            return TYPE;
        }
    }

    /** "brollies:weathering" as a choice between models: how green a thing of copper is, or nothing while it is new. */
    public record Weathering() implements SelectItemModelProperty<String> {
        public static final SelectItemModelProperty.Type<Weathering, String> TYPE = SelectItemModelProperty.Type.create(MapCodec.unit(new Weathering()), Codec.STRING);

        @Override
        public String get(ItemStack stack, ClientLevel level, LivingEntity holder, int seed, ItemDisplayContext context) {
            Patina.Stage stage = Patina.stage(stack);
            return stage == Patina.Stage.UNAFFECTED ? null : stage.getSerializedName();
        }

        @Override
        public Codec<String> valueCodec() {
            return Codec.STRING;
        }

        @Override
        public SelectItemModelProperty.Type<Weathering, String> type() {
            return TYPE;
        }
    }

    /** "brollies:closed" as a choice between models: "closed", or nothing while it is open. */
    public record Closed() implements SelectItemModelProperty<String> {
        public static final SelectItemModelProperty.Type<Closed, String> TYPE = SelectItemModelProperty.Type.create(MapCodec.unit(new Closed()), Codec.STRING);

        @Override
        public String get(ItemStack stack, ClientLevel level, LivingEntity holder, int seed, ItemDisplayContext context) {
            return UmbrellaItemBase.isOpen(stack) ? null : "closed";
        }

        @Override
        public Codec<String> valueCodec() {
            return Codec.STRING;
        }

        @Override
        public SelectItemModelProperty.Type<Closed, String> type() {
            return TYPE;
        }
    }
}

package io.github.loaflover.brollies;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

/** Everything the mod adds. Each loader calls these when it is time to register. */
public final class Content {
    public static Block parasol;
    public static final Map<String, Block> MUSHROOM_PARASOLS = new LinkedHashMap<>();
    public static Block stand;
    public static Block sensor;
    public static Item parasolItem;
    public static Item sensorItem;
    public static Item standItem;
    public static final Map<UmbrellaKind, Item> UMBRELLAS = new EnumMap<>(UmbrellaKind.class);
    public static BlockEntityType<StandBlockEntity> standEntity;

    private Content() {}

    public static void blocks(BiConsumer<ResourceLocation, Block> out) {
        out.accept(Brollies.id("patio_parasol"), parasol = new ParasolBlock());
        MUSHROOM_PARASOLS.put("red_mushroom_parasol", new MushroomParasolBlock(MapColor.COLOR_RED, 20, 19));
        MUSHROOM_PARASOLS.put("brown_mushroom_parasol", new MushroomParasolBlock(MapColor.DIRT, 16, 18));
        MUSHROOM_PARASOLS.forEach((id, block) -> out.accept(Brollies.id(id), block));
        out.accept(Brollies.id("umbrella_stand"), stand = new StandBlock());
        out.accept(Brollies.id("rain_sensor"), sensor = new RainSensorBlock());
    }

    public static void items(BiConsumer<ResourceLocation, Item> out) {
        for (UmbrellaKind kind : UmbrellaKind.values()) {
            Item item = Compat.umbrella(kind);
            UMBRELLAS.put(kind, item);
            out.accept(Brollies.id(kind.id), item);
        }
        out.accept(Brollies.id("patio_parasol"), parasolItem = new DescribedBlockItem(parasol, "tooltip.brollies.patio_parasol"));
        MUSHROOM_PARASOLS.forEach((id, block) -> out.accept(Brollies.id(id), new DescribedBlockItem(block, "tooltip.brollies.mushroom_parasol")));
        out.accept(Brollies.id("umbrella_stand"), standItem = new DescribedBlockItem(stand, "tooltip.brollies.umbrella_stand"));
        out.accept(Brollies.id("rain_sensor"), sensorItem = new DescribedBlockItem(sensor, "tooltip.brollies.rain_sensor"));
    }

    public static void blockEntities(BiConsumer<ResourceLocation, BlockEntityType<?>> out) {
        out.accept(Brollies.id("umbrella_stand"),
                standEntity = BlockEntityType.Builder.of(StandBlockEntity::new, stand).build(null));
    }

    public static CreativeModeTab tab(CreativeModeTab.Builder builder) {
        return builder.title(Component.translatable("itemGroup.brollies"))
                .icon(() -> Compat.dyed(DyeColor.RED))
                .displayItems((parameters, output) -> {
                    output.accept(UMBRELLAS.get(UmbrellaKind.WOOL));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.dyed(colour));
                    output.accept(UMBRELLAS.get(UmbrellaKind.PAPER));
                    output.accept(UMBRELLAS.get(UmbrellaKind.COPPER));
                    output.accept(UMBRELLAS.get(UmbrellaKind.PHANTOM));
                    output.accept(UMBRELLAS.get(UmbrellaKind.RED_MUSHROOM));
                    output.accept(UMBRELLAS.get(UmbrellaKind.BROWN_MUSHROOM));
                    for (DyeColor colour : DyeColor.values()) output.accept(Compat.parasol(colour));
                    MUSHROOM_PARASOLS.values().forEach(output::accept);
                    output.accept(standItem);
                    output.accept(sensorItem);
                }).build();
    }

    /** Lets a cauldron wash the dye out, the same as leather armour. Call once everything is registered. */
    public static void afterRegistration() {
        Compat.washable(UMBRELLAS.get(UmbrellaKind.WOOL), CauldronInteraction.DYED_ITEM);
    }

    public static ItemStack stackOf(UmbrellaKind kind) {
        return new ItemStack(UMBRELLAS.get(kind));
    }
}

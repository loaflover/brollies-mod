package io.github.loaflover.brollies;

import io.github.loaflover.brollies.mixin.CauldronDispatcherAccessor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.CommonColors;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gamerules.GameRules;

/** The few calls that differ between game versions. This is the 26.4 copy. */
public final class Compat {
    /** Undyed cloth: a soft off-white. */
    private static final int UNDYED = 0xF2EEE2;

    private Compat() {}

    public static Item umbrella(UmbrellaKind kind) {
        return new UmbrellaItem(kind); // a recipe, umbrella_dyed, makes the wool one dyeable
    }

    public static ItemStack dyed(DyeColor colour) {
        return dyed(List.of(colour));
    }

    public static ItemStack dyed(List<DyeColor> colours) {
        return dye(Content.stackOf(UmbrellaKind.WOOL), colours);
    }

    /** Dyes anything that is dyed like leather. */
    public static ItemStack dye(ItemStack stack, List<DyeColor> colours) {
        return DyedItemColor.applyDyes(stack, colours);
    }

    /** Red is what a parasol or awning item is when nothing is written on it. */
    public static ItemStack parasol(DyeColor colour) {
        return coloured(Content.parasolItem, colour);
    }

    public static ItemStack coloured(Item striped, DyeColor colour) {
        ItemStack stack = new ItemStack(striped);
        if (colour != DyeColor.RED) stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(ParasolBlockBase.COLOR, colour));
        return stack;
    }

    public static DyeColor stripes(ItemStack stack) {
        DyeColor colour = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(ParasolBlockBase.COLOR);
        return colour == null ? DyeColor.RED : colour;
    }

    /** What is written on the item of a block about the block it becomes, or nothing. */
    public static String state(ItemStack stack, Property<?> property) {
        return stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).properties().getOrDefault(property.getName(), "");
    }

    public static void setState(ItemStack stack, Property<?> property, String value) {
        Map<String, String> state = new HashMap<>(stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).properties());
        state.put(property.getName(), value);
        stack.set(DataComponents.BLOCK_STATE, new BlockItemStateProperties(state));
    }

    /** Whether rain or snow falls in this place at all. */
    public static boolean hasRain(Level level, BlockPos pos) {
        return level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel()) != Biome.Precipitation.NONE;
    }

    /** The timers of the weather, and whether they run. */
    public static boolean weatherChanges(ServerLevel level) {
        return level.getGameRules().get(GameRules.ADVANCE_WEATHER);
    }

    public static int clearTime(ServerLevel level) {
        return level.getWeatherData().getClearWeatherTime();
    }

    public static int rainTime(ServerLevel level) {
        return level.getWeatherData().getRainTime();
    }

    public static int colour(ItemStack stack) {
        boolean wool = stack.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind == UmbrellaKind.WOOL;
        return DyedItemColor.getOrDefault(stack, wool ? UNDYED : stack.getItem() instanceof RainwearItem || stack.is(Content.petCoatItem) ? RainOutfit.YELLOW : 0xFFFFFF);
    }

    /** The colour of a dye. */
    public static int dyeColour(DyeColor colour) {
        return CommonColors.TEXTURE_TINT_COLORS.pick(colour) & 0xFFFFFF;
    }

    public static void damageHeld(LivingEntity holder, InteractionHand hand) {
        holder.getItemInHand(hand).hurtAndBreak(1, holder, hand);
    }

    public static void damageWorn(LivingEntity wearer, EquipmentSlot slot) {
        wearer.getItemBySlot(slot).hurtAndBreak(1, wearer, slot);
    }

    public static <T extends Entity> EntityType<T> build(EntityType.Builder<T> type, String id) {
        return type.build(ResourceKey.create(Registries.ENTITY_TYPE, Brollies.id(id)));
    }

    /** Helmets, chestplates, leggings and boots, from any mod. Not elytra or pumpkins, which protect from nothing. */
    public static boolean isArmour(ItemStack stack) {
        Equippable worn = stack.get(DataComponents.EQUIPPABLE);
        return worn != null && worn.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR
                && stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().stream().anyMatch(m -> m.attribute().is(Attributes.ARMOR));
    }

    /** The sounds of blocks have no names in the code. */
    public static SoundEvent sound(String id) {
        return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(id));
    }

    /** Data of our own on an item. For reading only. */
    public static CompoundTag extra(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void setExtra(ItemStack stack, CompoundTag extra) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, extra);
    }

    /** Lets a cauldron take the pattern off an umbrella first, and its colour after that. */
    public static void washableUmbrella(Item item) {
        ((CauldronDispatcherAccessor) CauldronInteractions.WATER).brollies$put(item, (state, level, pos, player, hand, stack) -> {
            boolean pattern = UmbrellaPattern.of(stack) != null;
            if (!pattern && !stack.has(DataComponents.DYED_COLOR)) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
                if (pattern) UmbrellaPattern.wash(stack);
                else stack.remove(DataComponents.DYED_COLOR);
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** Lets a cauldron take the dye off. */
    public static void washable(Item item) {
        ((CauldronDispatcherAccessor) CauldronInteractions.WATER).brollies$put(item, (state, level, pos, player, hand, stack) -> {
            if (!stack.has(DataComponents.DYED_COLOR)) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
                stack.remove(DataComponents.DYED_COLOR);
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            return InteractionResult.SUCCESS;
        });
    }

    /** What a dispenser does with this item. */
    static void dispenser(Item item, Dispensers.Use how) {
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

    /** Gives one part of an advancement. Nothing happens when they have it, or when a data pack has taken it out. */
    static void award(ServerPlayer player, String name, String part) {
        AdvancementHolder goal = player.level().getServer().getAdvancements().get(Brollies.id(name));
        if (goal != null) player.getAdvancements().award(goal, part);
    }
}

package io.github.loaflover.brollies;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.ServerLevelData;

/** The few calls that differ between game versions. This is the 1.21.1 copy. */
public final class Compat {
    /** Undyed cloth: a soft off-white. */
    private static final int UNDYED = 0xF2EEE2;

    private Compat() {}

    public static Item umbrella(UmbrellaKind kind) {
        return new UmbrellaItem(kind); // the minecraft:dyeable item tag makes the wool one dyeable
    }

    public static ItemStack dyed(DyeColor colour) {
        return dyed(List.of(colour));
    }

    public static ItemStack dyed(List<DyeColor> colours) {
        return dye(Content.stackOf(UmbrellaKind.WOOL), colours);
    }

    /** Dyes anything that is dyed like leather. */
    public static ItemStack dye(ItemStack stack, List<DyeColor> colours) {
        return DyedItemColor.applyDyes(stack, colours.stream().map(DyeItem::byColor).toList());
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
        return level.getBiome(pos).value().getPrecipitationAt(pos) != Biome.Precipitation.NONE;
    }

    /** The timers of the weather, and whether they run. */
    public static boolean weatherChanges(ServerLevel level) {
        return level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
    }

    public static int clearTime(ServerLevel level) {
        return ((ServerLevelData) level.getLevelData()).getClearWeatherTime();
    }

    public static int rainTime(ServerLevel level) {
        return ((ServerLevelData) level.getLevelData()).getRainTime();
    }

    public static int colour(ItemStack stack) {
        boolean wool = stack.getItem() instanceof UmbrellaItemBase umbrella && umbrella.kind == UmbrellaKind.WOOL;
        return DyedItemColor.getOrDefault(stack, wool ? UNDYED : 0xFFFFFF);
    }

    /** The colour of a dye. Unlike dyeing something, this also works before a world is loaded. */
    public static int dyeColour(DyeColor colour) {
        return colour.getTextureDiffuseColor() & 0xFFFFFF;
    }

    public static void damageHeld(LivingEntity holder, InteractionHand hand) {
        holder.getItemInHand(hand).hurtAndBreak(1, holder, LivingEntity.getSlotForHand(hand));
    }

    public static void damageWorn(LivingEntity wearer, EquipmentSlot slot) {
        wearer.getItemBySlot(slot).hurtAndBreak(1, wearer, slot);
    }

    public static <T extends Entity> EntityType<T> build(EntityType.Builder<T> type, String id) {
        return type.build(id);
    }

    /** Lets a cauldron take the dye off. */
    public static void washable(Item item) {
        CauldronInteraction.WATER.map().put(item, CauldronInteraction.DYED_ITEM);
    }

    /** Something the wandering trader sells once. */
    public static MerchantOffer sold(ItemStack goods, int emeralds) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), goods, 1, 5, 0.05F);
    }

    public static MerchantOffer trade(Item wanted, int count, ItemStack goods, int uses, int xp) {
        return new MerchantOffer(new ItemCost(wanted, count), goods, uses, xp, 0.05F);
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
        CauldronInteraction.WATER.map().put(item, (state, level, pos, player, hand, stack) -> {
            if (UmbrellaPattern.of(stack) == null) return CauldronInteraction.DYED_ITEM.interact(state, level, pos, player, hand, stack);
            if (!level.isClientSide) {
                UmbrellaPattern.wash(stack);
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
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
        AdvancementHolder goal = player.server.getAdvancements().get(Brollies.id(name));
        if (goal != null) player.getAdvancements().award(goal, part);
    }
}

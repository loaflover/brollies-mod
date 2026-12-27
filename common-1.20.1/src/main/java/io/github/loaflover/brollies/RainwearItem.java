package io.github.loaflover.brollies;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** A piece of the rain outfit. Dyed and washed like leather, only yellow to begin with. */
public class RainwearItem extends DyeableArmorItem {
    private final RainOutfit.Piece piece;

    public RainwearItem(RainOutfit.Piece piece) {
        super(new Rubber(piece), type(piece), new Item.Properties());
        this.piece = piece;
    }

    private static ArmorItem.Type type(RainOutfit.Piece piece) {
        return switch (piece) {
            case HAT -> ArmorItem.Type.HELMET;
            case COAT -> ArmorItem.Type.CHESTPLATE;
            case BOOTS -> ArmorItem.Type.BOOTS;
        };
    }

    @Override
    public int getColor(ItemStack stack) {
        return hasCustomColor(stack) ? super.getColor(stack) : RainOutfit.YELLOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, level, lines, flag);
        lines.add(Component.translatable("tooltip.brollies." + piece.id).withStyle(ChatFormatting.GRAY));
    }

    /** The name is also that of the picture. Each piece has its own, because coat and boots both draw on the legs. */
    private record Rubber(RainOutfit.Piece piece) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return piece.durability;
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return piece.protection;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.LEATHER);
        }

        @Override
        public String getName() {
            return "brollies_" + piece.id;
        }

        @Override
        public float getToughness() {
            return 0;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}

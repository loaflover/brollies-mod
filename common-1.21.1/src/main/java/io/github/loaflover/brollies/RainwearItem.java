package io.github.loaflover.brollies;

import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;

/** A piece of the rain outfit. The tag minecraft:dyeable lets it be dyed like leather, and DyedItemColorMixin makes it yellow to begin with. */
public class RainwearItem extends ArmorItem {
    private final RainOutfit.Piece piece;

    public RainwearItem(RainOutfit.Piece piece) {
        super(Holder.direct(rubber(piece)), type(piece), new Item.Properties().durability(piece.durability));
        this.piece = piece;
    }

    private static ArmorItem.Type type(RainOutfit.Piece piece) {
        return switch (piece) {
            case HAT -> ArmorItem.Type.HELMET;
            case COAT -> ArmorItem.Type.CHESTPLATE;
            case BOOTS -> ArmorItem.Type.BOOTS;
        };
    }

    /** Each piece has its own picture, because coat and boots both draw on the legs. */
    private static ArmorMaterial rubber(RainOutfit.Piece piece) {
        return new ArmorMaterial(Map.of(type(piece), piece.protection), 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
                List.of(new ArmorMaterial.Layer(Brollies.id(piece.id), "", true), new ArmorMaterial.Layer(Brollies.id(piece.id), "_overlay", false)), 0, 0);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.brollies." + piece.id).withStyle(ChatFormatting.GRAY));
    }
}

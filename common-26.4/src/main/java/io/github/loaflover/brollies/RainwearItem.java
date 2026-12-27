package io.github.loaflover.brollies;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/** A piece of the rain outfit. A recipe for each lets it be dyed, and its files in assets/brollies/equipment say that it is yellow to begin with. */
public class RainwearItem extends Item {
    private final RainOutfit.Piece piece;

    public RainwearItem(RainOutfit.Piece piece) {
        super(Ids.item(piece.id).durability(piece.durability).enchantable(15).repairable(Items.LEATHER)
                .attributes(protection(piece)).component(DataComponents.EQUIPPABLE, worn(piece)));
        this.piece = piece;
    }

    private static ItemAttributeModifiers protection(RainOutfit.Piece piece) {
        String type = switch (piece) {
            case HAT -> "helmet";
            case COAT -> "chestplate";
            case BOOTS -> "boots";
        };
        AttributeModifier armour = new AttributeModifier(Identifier.withDefaultNamespace("armor." + type), piece.protection, AttributeModifier.Operation.ADD_VALUE);
        return ItemAttributeModifiers.builder().add(Attributes.ARMOR, armour, EquipmentSlotGroup.bySlot(piece.slot)).build();
    }

    /** The hat names no picture, so the game draws the item itself on the head. */
    private static Equippable worn(RainOutfit.Piece piece) {
        Equippable.Builder out = Equippable.builder(piece.slot).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER);
        if (piece != RainOutfit.Piece.HAT) out.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Brollies.id(piece.id)));
        return out.build();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        lines.accept(Component.translatable("tooltip.brollies." + piece.id).withStyle(ChatFormatting.GRAY));
    }
}

package io.github.loaflover.brollies;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The raincoat of a cat or wolf. It sits where people wear a chestplate. The game has that place on every creature, but no use
 * for it on these two: wolf armour has its own. So the game itself saves it, shows it to everybody, and drops it on death.
 */
public final class PetCoat {
    private static final EquipmentSlot PLACE = EquipmentSlot.CHEST;

    private PetCoat() {}

    /** What this animal wears, or nothing. */
    public static ItemStack of(Entity pet) {
        if (!(pet instanceof Wolf) && !(pet instanceof Cat)) return ItemStack.EMPTY;
        ItemStack worn = ((LivingEntity) pet).getItemBySlot(PLACE);
        return worn.is(Content.petCoatItem) ? worn : ItemStack.EMPTY;
    }

    public static boolean isWorn(Entity pet) {
        return !of(pet).isEmpty();
    }

    /** On a grown, tamed one that wears nothing. Takes one from the stack. */
    static boolean putOn(TamableAnimal pet, ItemStack coat) {
        if (!(pet instanceof Wolf) && !(pet instanceof Cat) || !pet.isTame() || pet.isBaby() || !pet.getItemBySlot(PLACE).isEmpty()) return false;
        pet.setItemSlot(PLACE, coat.split(1));
        pet.setGuaranteedDrop(PLACE);
        pet.level().playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    /** What the owner's click does, or null when it has nothing to do with raincoats. Puppies and kittens grow too fast for one. */
    public static InteractionResult click(TamableAnimal pet, Player player, InteractionHand hand) {
        if (!pet.isTame() || !pet.isOwnedBy(player) || pet.isBaby()) return null;
        ItemStack held = player.getItemInHand(hand);
        ItemStack worn = of(pet);
        boolean on = held.is(Content.petCoatItem);
        if (on && (!pet.getItemBySlot(PLACE).isEmpty() && worn.isEmpty() || ItemStack.matches(held, worn))) return null;
        boolean shears = held.is(Items.SHEARS);
        if (!on && (worn.isEmpty() || !shears && !(held.isEmpty() && player.isSecondaryUseActive()))) return null;
        if (!pet.level().isClientSide) {
            ItemStack old = worn.copy();
            pet.setItemSlot(PLACE, on ? held.copyWithCount(1) : ItemStack.EMPTY);
            if (on) {
                Goals.dressedPet(player);
                pet.setGuaranteedDrop(PLACE);
                if (!player.getAbilities().instabuild) held.shrink(1);
            } else if (shears) Compat.damageHeld(player, hand);
            if (!old.isEmpty()) {
                if (player.getItemInHand(hand).isEmpty()) player.setItemInHand(hand, old);
                else if (!player.addItem(old)) player.drop(old, false);
            }
            if (shears) pet.level().playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
            else pet.level().playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(pet.level().isClientSide);
    }
}

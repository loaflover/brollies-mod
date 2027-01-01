package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.PetCoat;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.item.ItemStack;

/** What the game remembers about a creature while drawing it also has room for a pet's raincoat, and for an umbrella it would not show. */
public interface Dressed {
    /** The colour of the raincoat, or 0 when it wears none. */
    int brollies$coat();

    /** The umbrella of a witch or illager, or null. */
    ItemStackRenderState brollies$held();

    void brollies$dress(int coat, ItemStackRenderState held);

    /** Whether somebody lies on a beach towel. */
    boolean brollies$lies();

    void brollies$lie(boolean lies);

    /** Looks at the creature itself. */
    default void brollies$look(LivingEntity mob) {
        if (mob instanceof Wolf || mob instanceof Cat) {
            ItemStack coat = PetCoat.of(mob);
            brollies$dress(coat.isEmpty() ? 0 : 0xFF000000 | Compat.colour(coat), null);
        } else if (mob instanceof Witch || mob instanceof AbstractIllager) {
            ItemStackRenderState held = brollies$held() == null ? new ItemStackRenderState() : brollies$held();
            held.clear();
            if (Shelter.isOpen(mob, InteractionHand.OFF_HAND)) UmbrellaModels.pose(held, mob.getOffhandItem(), true, mob.level());
            brollies$dress(0, held);
        }
    }
}

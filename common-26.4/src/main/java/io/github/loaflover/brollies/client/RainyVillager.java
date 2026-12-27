package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Compat;
import io.github.loaflover.brollies.Config;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** What the game remembers about a villager while drawing it also has room for an umbrella. */
public interface RainyVillager {
    ItemStack[] STACKS = new ItemStack[DyeColor.values().length];

    /** Empty when it has none. */
    ItemStackRenderState brollies$umbrella();

    /** Whether it is drawn sitting in a deck chair. */
    boolean brollies$sits();

    void brollies$sit(boolean sits);

    /** Decides whether this villager has an umbrella up now. */
    default void brollies$look(AbstractVillager villager) {
        ItemStackRenderState umbrella = brollies$umbrella();
        umbrella.clear();
        if (!Config.villagers || villager.isInvisible() || villager.isSleeping()) return;
        if (!villager.getMainHandItem().isEmpty()) return; // both crossed arms are busy with that item
        if (!Shelter.rainReaches(villager) || Shelter.isUnderParasol(villager)) return;
        // Each villager keeps the same colour, picked from its unique id.
        int colour = Math.floorMod(villager.getUUID().hashCode(), STACKS.length);
        if (STACKS[colour] == null) STACKS[colour] = Compat.dyed(DyeColor.byId(colour));
        UmbrellaModels.pose(umbrella, STACKS[colour], true, villager.level());
    }
}

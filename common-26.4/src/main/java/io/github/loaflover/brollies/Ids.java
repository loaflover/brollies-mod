package io.github.loaflover.brollies;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Blocks and items want to know their own id before they are made. Content says it here first. Registering happens one by one. */
final class Ids {
    private static Identifier next;

    private Ids() {}

    static Identifier next(String path) {
        return next = Brollies.id(path);
    }

    static String named(String path) {
        next(path);
        return path;
    }

    static BlockBehaviour.Properties block() {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, next));
    }

    /** For the item that belongs to the block or item last named. */
    static Item.Properties item() {
        return item(next.getPath());
    }

    static Item.Properties item(String path) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Brollies.id(path)));
    }
}

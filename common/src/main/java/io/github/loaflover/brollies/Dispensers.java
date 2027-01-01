package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What dispensers do with our things. Where nothing is done the item stays inside, and the dispenser clicks as if it were empty. */
final class Dispensers {
    /** At the block in front. False when nothing was done. */
    interface Use {
        boolean at(ServerLevel level, BlockPos front, ItemStack stack);
    }

    private Dispensers() {}

    static void register() {
        Compat.dispenser(Content.petCoatItem, (level, front, coat) -> {
            for (TamableAnimal pet : level.getEntitiesOfClass(TamableAnimal.class, new AABB(front))) if (PetCoat.putOn(pet, coat)) return true;
            return false;
        });
        Compat.dispenser(Content.lanternItem, (level, front, lantern) -> level.getBlockState(front).getCollisionShape(level, front).isEmpty()
                && !SkyLanternBase.isFull(level) && SkyLanternBase.release(level, Vec3.atBottomCenterOf(front), Compat.stripes(lantern), SoundSource.BLOCKS));
    }
}

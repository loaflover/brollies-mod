package io.github.loaflover.brollies.client;

import io.github.loaflover.brollies.Canopy;
import io.github.loaflover.brollies.Config;
import io.github.loaflover.brollies.Shelter;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Rain running off the edges of everything that keeps it out. Only a picture. */
public final class Drips {
    private static final int REACH = 14;
    /** Columns looked at per tick, out of about 840. Every canopy gets its turn about twice a second. */
    private static final int LOOKS = 90;

    private Drips() {}

    /** Once per tick, around the camera. */
    public static void tick(ClientLevel level, Vec3 camera) {
        if (!Config.drips || !level.isRaining()) return;
        RandomSource random = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < LOOKS; i++) {
            int x = (int) Math.floor(camera.x) - REACH + random.nextInt(2 * REACH + 1);
            int z = (int) Math.floor(camera.z) - REACH + random.nextInt(2 * REACH + 1);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
            if (Math.abs(y - camera.y) > 2 * REACH) continue;
            BlockState state = level.getBlockState(pos.set(x, y, z));
            if (!(state.getBlock() instanceof Canopy canopy) || !level.isRainingAt(pos.setY(y + 1))) continue;
            Vec3 edge = canopy.edge(state, random);
            // A parasol has the longest edge, so it drips from more places at once.
            for (int n = canopy.covers(state, -1, -1) && canopy.covers(state, 1, 1) ? 5 : 2; n > 0 && edge != null; n--) {
                drop(level, x + edge.x, y + edge.y, z + edge.z);
                edge = canopy.edge(state, random);
            }
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || random.nextInt(3) != 0 || entity.distanceToSqr(camera) > REACH * REACH) continue;
            if (!Shelter.holdsAny(living) || !Shelter.rainReaches(living) || Shelter.isUnderParasol(living)) continue;
            Vec3 edge = Canopy.around(random, 0.95, living.getBbHeight() + 0.2);
            drop(level, living.getX() + edge.x - 0.5, living.getY() + edge.y, living.getZ() + edge.z - 0.5);
        }
    }

    private static void drop(ClientLevel level, double x, double y, double z) {
        level.addParticle(ParticleTypes.FALLING_WATER, x, y, z, 0, 0, 0);
    }
}

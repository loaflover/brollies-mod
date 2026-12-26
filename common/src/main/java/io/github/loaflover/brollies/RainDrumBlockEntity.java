package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Lets the rain play the drum. It has nothing to save and only works in a player's own game, so it costs the server nothing. */
public class RainDrumBlockEntity extends BlockEntity {
    /** How the rain gets here. */
    public enum Rain {
        /** No rain, or a roof or canopy above. */
        NONE(0),
        /** It simply falls on the drum. */
        FALLING(0.11F),
        /** The drum stands under the edge of a canopy, where the water runs off. */
        RUNNING(0.42F);

        /** The chance for a drop that makes a sound, each time one may. */
        final float chance;

        Rain(float chance) {
            this.chance = chance;
        }
    }

    /** The eight tongues, in half steps from F: the notes F, G, A, C and D. No two of them clash. */
    public static final int[] TONGUES = {-8, -5, -3, 0, 2, 4, 7, 9};
    /** Which tongues sound most at the moment. All drums change together, so many of them are one piece of music. */
    private static final int[][] MOODS = {{-8, -5, 0, 4, 7}, {-8, -3, 0, 4, 9}, {-5, -3, 2, 7, 9}, {-5, 0, 2, 4, 7}};
    private static final int MOOD_TICKS = 160;
    /** Drops only sound on this beat, so that they fall together or well apart. In ticks. */
    private static final int BEAT = 3;
    private static final int MOST_AT_ONCE = 2;
    private static final double HEARD = 20;
    /** How far above the drum a canopy may be. */
    private static final int REACH = 5;

    // What all drums near the player do together.
    private static long beat;
    private static int notes;
    private static int drums;
    private static int drumsBefore = 1;

    private Rain rain = Rain.NONE;
    private int last;

    public RainDrumBlockEntity(BlockPos pos, BlockState state) {
        super(Content.drumEntity, pos, state);
    }

    public static int anyNote(RandomSource random) {
        return TONGUES[random.nextInt(TONGUES.length)];
    }

    void tick(Level level) {
        long now = level.getGameTime();
        BlockPos pos = getBlockPos();
        if (Math.floorMod(now + pos.hashCode(), 10) == 0) rain = rainAt(level, pos);
        if (rain == Rain.NONE || now % BEAT != 0) return;
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, HEARD, false) == null) return;
        if (beat != now) {
            beat = now;
            notes = 0;
            drumsBefore = Math.max(1, drums);
            drums = 0;
        }
        drums++;
        RandomSource random = level.random;
        // More drums play more notes, but not as many more as there are drums, and each a little softer.
        float share = share(drumsBefore);
        if (notes >= MOST_AT_ONCE || random.nextFloat() >= rain.chance * share * (level.isThundering() ? 1.3F : 1)) return;
        notes++;
        int[] mood = MOODS[(int) Math.floorMod(now / MOOD_TICKS * 7 / 3, (long) MOODS.length)];
        int note = random.nextInt(4) == 0 ? anyNote(random) : mood[random.nextInt(mood.length)];
        if (note == last) note = mood[random.nextInt(mood.length)];
        last = note;
        float loudness = (0.22F + 0.3F * random.nextFloat()) * (0.5F + 0.5F * share) * (drumsBefore > 2 ? 0.9F : 1);
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, Content.drumSound, SoundSource.BLOCKS, loudness, ChimesBlockEntity.pitch(note), false);
        level.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.25 + 0.5 * random.nextDouble(), pos.getY() + RainDrumBlock.TOP, pos.getZ() + 0.25 + 0.5 * random.nextDouble(), 0, 0.1, 0);
    }

    /** How often each of this many drums plays, compared with one alone. From three on they hold back more, or it gets restless. */
    public static float share(int drums) {
        return drums <= 2 ? 1 / (float) Math.sqrt(drums) : (float) (Math.sqrt(0.5) * Math.pow(2.0 / drums, 0.82));
    }

    /** What the rain does to a drum here. */
    public static Rain rainAt(Level level, BlockPos pos) {
        if (!level.isRaining()) return Rain.NONE;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        boolean covered = false;
        boolean edge = false;
        for (int up = 1; up <= REACH; up++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockState state = level.getBlockState(at.set(pos.getX() + dx, pos.getY() + up, pos.getZ() + dz));
                    if (!(state.getBlock() instanceof Canopy)) continue;
                    boolean over = reaches(state, -dx, -dz);
                    covered |= over;
                    // The edge runs between a column that it covers and one beside that. A drum on either side catches the water.
                    if (level.isRainingAt(at.above()) && atEdge(state, -dx, -dz, over)) edge = true;
                }
            }
            if (!level.getBlockState(at.set(pos.getX(), pos.getY() + up, pos.getZ())).getCollisionShape(level, at).isEmpty()) {
                // A roof, or the canopy's own block: nothing from higher up gets past it.
                return edge && covered ? Rain.RUNNING : Rain.NONE;
            }
        }
        if (edge) return covered || level.isRainingAt(pos.above()) ? Rain.RUNNING : Rain.NONE;
        return !covered && level.isRainingAt(pos.above()) ? Rain.FALLING : Rain.NONE;
    }

    private static boolean reaches(BlockState canopy, int dx, int dz) {
        return Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && Shelter.covers(canopy, dx, dz);
    }

    private static boolean atEdge(BlockState canopy, int dx, int dz, boolean over) {
        for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            if (reaches(canopy, dx + step[0], dz + step[1]) == over) continue;
            // An awning does not drip at the wall, only at the end that points away from it.
            if (canopy.getBlock() instanceof AwningBlock && !AwningBlock.dripsBetween(canopy, dx, dz, dx + step[0], dz + step[1])) continue;
            return true;
        }
        return false;
    }
}

package io.github.loaflover.brollies;

import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The part of the wind chimes that moves and rings. It has nothing to save and only lives in a player's own game,
 * so it costs the server nothing. See client/ChimesModel for how it looks.
 */
public class ChimesBlockEntity extends BlockEntity {
    public static final int TUBES = 4;
    /** Five notes that sound good together in any order, in half steps from the middle one. The rain drum has the same five. */
    private static final int[] NOTES = {-5, -3, 0, 2, 4, 7, 9};
    /** The chance to ring in one tick at the height of a gust. */
    private static final float CALM = 0.012F;
    private static final float RAIN = 0.035F;
    private static final float THUNDER = 0.12F;
    /** Two waves of different length together make gusts that never come at the same moment. In ticks, and they fit a day exactly. */
    private static final float GUST = Mth.TWO_PI / 375;
    private static final float GUST2 = Mth.TWO_PI / 160;

    /** When each tube, and last the clapper, was hit, and how hard. */
    private final long[] hit = new long[TUBES + 1];
    private final float[] force = new float[TUBES + 1];
    private int lastTube;
    /** The tune that is playing, or null. */
    private List<ChristmasTunes.Note> tune;
    private long tuneStart;
    private int tuneNext;

    public ChimesBlockEntity(BlockPos pos, BlockState state) {
        super(Content.chimesEntity, pos, state);
        Arrays.fill(hit, Long.MIN_VALUE / 2);
    }

    /** Makes chimes that hang far apart move differently. */
    public int own() {
        return Math.floorMod((int) Mth.getSeed(getBlockPos()), 360);
    }

    /** How hard the wind blows here, from 0 to 1. */
    public float gust(float time) {
        return Math.max(0, Mth.sin(time * GUST + own()) + Mth.sin(time * GUST2 + own() * 2)) / 2;
    }

    /** How far this tube (or TUBES for the clapper) swings because it was hit, from -1 to 1. */
    public float swing(int part, long now, float partialTick) {
        float since = now - hit[part] + partialTick;
        return since < 0 || since > 60 ? 0 : force[part] * (float) Math.exp(-since / 10) * Mth.sin(since * 0.75F);
    }

    /** The tube that the clapper went to. */
    public int lastTube() {
        return lastTube;
    }

    void tick(Level level) {
        if (!Config.chimes) return;
        if (WindChimesBlock.isSilent(getBlockState())) {
            tune = null;
            return;
        }
        long now = level.getGameTime();
        RandomSource random = level.random;
        if (tune == null) {
            tune = ChristmasTunes.startAt(level, getBlockPos(), random);
            tuneStart = now;
            tuneNext = 0;
        }
        if (tune != null) {
            playOn(level, now);
            return;
        }
        float chance = level.isThundering() ? THUNDER : level.isRaining() ? RAIN : CALM;
        if (random.nextFloat() < chance * gust(now % 24000)) ring(level, NOTES[random.nextInt(NOTES.length)], 0.15F + 0.3F * random.nextFloat());
    }

    private void playOn(Level level, long now) {
        while (tuneNext < tune.size() && now - tuneStart >= tune.get(tuneNext).tick()) {
            ChristmasTunes.Note note = tune.get(tuneNext++);
            ring(level, note.step(), note.loudness());
        }
        if (tuneNext >= tune.size()) tune = null;
    }

    private void ring(Level level, int step, float loudness) {
        strike(level, Math.floorMod(step, TUBES), 0.4F + loudness);
        BlockPos pos = getBlockPos();
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, WindChimesBlock.sound(getBlockState()), SoundSource.BLOCKS, loudness, pitch(step), false);
    }

    /** Someone pushed the chimes. Everybody hears that, but only their own chimes are seen to move. */
    void push(Level level) {
        strike(level, level.random.nextInt(TUBES), 1);
    }

    private void strike(Level level, int tube, float how) {
        // The clapper swings out to the tube, and the tube swings away from it.
        for (int part : new int[]{tube, TUBES}) {
            hit[part] = level.getGameTime();
            force[part] = how;
        }
        lastTube = tube;
    }

    static float pitch(int step) {
        return (float) Math.pow(2, step / 12.0);
    }

    static float randomPitch(RandomSource random) {
        return pitch(NOTES[random.nextInt(NOTES.length)]);
    }
}

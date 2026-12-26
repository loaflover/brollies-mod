package io.github.loaflover.brollies;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/**
 * In December the wind now and then finds a tune in the chimes. All of them are far older than any copyright.
 * Nobody plays them, so they come slowly, unevenly, and often stop after one phrase.
 */
public final class ChristmasTunes {
    /** tick: when, counted from the first note. step: half steps from the middle note. */
    public record Note(int tick, int step, float loudness) {}

    /** For trying it out: -Dbrollies.date=2026-12-24 pretends that it is that day. */
    private static final String DATE = "brollies.date";
    /** For trying it out: the longest pause between two tunes, in seconds. */
    private static final String PAUSE = "brollies.tune_pause";
    /** A tune comes once in 10 to 25 minutes for someone who stays near chimes. */
    private static final int SHORTEST = 12000;
    private static final int LONGEST = 30000;
    /** Someone has to be this close, or nobody would hear it. */
    private static final double NEAR = 12;
    private static final double BEAT = 8.5;

    // Every phrase is a row of pairs: half steps above F, and beats. The chimes and the drum are in F too.
    private static final double[][] JINGLE_BELLS = {
            {4, 1, 4, 1, 4, 2, 4, 1, 4, 1, 4, 2, 4, 1, 7, 1, 0, 1.5, 2, 0.5, 4, 4},
            {5, 1, 5, 1, 5, 1.5, 5, 0.5, 5, 1, 4, 1, 4, 1.5, 4, 0.5, 4, 1, 2, 1, 2, 1, 4, 1, 2, 2, 7, 3}};
    private static final double[][] SILENT_NIGHT = {
            {-5, 1.5, -3, 0.5, -5, 1, -8, 3, -5, 1.5, -3, 0.5, -5, 1, -8, 3},
            {2, 2, 2, 1, -1, 3, 0, 2, 0, 1, -5, 3}};
    private static final double[][] DECK_THE_HALLS = {
            {7, 1.5, 5, 0.5, 4, 1, 2, 1, 0, 1, 2, 1, 4, 1, 0, 1},
            {2, 0.5, 4, 0.5, 5, 0.5, 2, 0.5, 4, 1.5, 2, 0.5, 0, 1, -1, 1, 0, 2}};
    private static final double[][] WE_WISH_YOU = {
            {-5, 1, 0, 1, 0, 0.5, 2, 0.5, 0, 0.5, -1, 0.5, -3, 1, -3, 1, -3, 1, 2, 1, 2, 0.5, 4, 0.5, 2, 0.5, 0, 0.5, -1, 1, -5, 1.5},
            {-5, 1, 4, 1, 4, 0.5, 5, 0.5, 4, 0.5, 2, 0.5, 0, 1, -3, 1, -5, 0.5, -5, 0.5, -3, 1, 2, 1, -1, 1, 0, 2}};
    public static final List<double[][]> TUNES = List.of(JINGLE_BELLS, SILENT_NIGHT, DECK_THE_HALLS, WE_WISH_YOU);

    /** The game time from which the next tune may start. Shared by all chimes, so two never play at once. */
    private static long next = -1;

    private ChristmasTunes() {}

    public static boolean isSeason(LocalDate date) {
        return date.getMonth() == Month.DECEMBER;
    }

    private static LocalDate today() {
        try {
            String wanted = System.getProperty(DATE);
            if (wanted != null) return LocalDate.parse(wanted);
        } catch (DateTimeParseException e) {
            Brollies.LOG.warn("Not a date: -D{}", DATE);
        }
        return LocalDate.now();
    }

    /** A tune when it is time for one, or null. */
    static List<Note> startAt(Level level, BlockPos pos, RandomSource random) {
        long now = level.getGameTime();
        int longest = Integer.getInteger(PAUSE, LONGEST / 20) * 20;
        int shortest = Math.min(SHORTEST, longest / 2);
        // Also when the player went to another world, where it is a different time.
        if (next < 0 || next - now > longest + 2400) next = now + (shortest + random.nextInt(longest - shortest + 1)) / 2;
        if (now < next || level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, NEAR, false) == null) return null;
        next = now + shortest + random.nextInt(longest - shortest + 1);
        if (!Config.christmas || !isSeason(today())) return null;
        List<Note> out = played(TUNES.get(random.nextInt(TUNES.size())), random);
        next += out.get(out.size() - 1).tick();
        return out;
    }

    /** The way the wind would play it. */
    public static List<Note> played(double[][] tune, RandomSource random) {
        List<Note> out = new ArrayList<>();
        int phrases = random.nextInt(3) == 0 ? tune.length : 1;
        double time = 0;
        double wind = random.nextDouble() * 6;
        double beat = BEAT * (0.9 + 0.3 * random.nextDouble());
        for (int p = 0; p < phrases; p++) {
            double[] phrase = tune[p];
            for (int i = 0; i < phrase.length; i += 2) {
                // The wind swells and drops, and no two taps are as hard.
                double swell = 0.30 + 0.12 * Math.sin(wind + time / 23);
                float loudness = (float) (swell * (0.65 + 0.6 * random.nextDouble()) * (i == 0 ? 0.8 : 1));
                out.add(new Note((int) Math.round(time), (int) phrase[i], loudness));
                // Sometimes the clapper brushes another tube on its way: one that fits, and hardly to be heard.
                if (random.nextInt(9) == 0) out.add(new Note((int) Math.round(time) + 2, (int) phrase[i] > 0 ? 0 : 4, loudness * 0.3F));
                double step = phrase[i + 1] * beat * (0.86 + 0.3 * random.nextDouble());
                if (random.nextInt(8) == 0) step += 2 + random.nextInt(5); // it hesitates
                time += Math.max(3, step);
            }
            time += 6 + random.nextInt(14);
        }
        out.sort((a, b) -> Integer.compare(a.tick(), b.tick()));
        return out;
    }
}

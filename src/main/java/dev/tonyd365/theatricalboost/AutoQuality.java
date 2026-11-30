package dev.tonyd365.theatricalboost;

/**
 * Steps the beams down when the frame rate is under the target and up again when it has held for a
 * while. A step down that doesn't help (the beams aren't what is slow) is taken back.
 */
public final class AutoQuality {
    /** Size of the beam picture and share of the ray steps, best first. */
    static final float[][] LEVELS = {{1, 1}, {0.5F, 1}, {0.5F, 0.7F}, {0.34F, 0.8F}, {0.25F, 0.7F}};

    int level = 1;
    private long windowStart;
    private int frames, good, hold, backoff = 8;
    private float before = -1;

    /** One frame with beams ended at {@code now} (ns). */
    void frame(long now, int target) {
        if (windowStart == 0 || now - windowStart > 3_000_000_000L) {
            windowStart = now; // a pause: start over
            frames = 0;
            before = -1;
            return;
        }
        frames++;
        if (now - windowStart < 1_000_000_000L) {
            return;
        }
        float fps = frames * 1.0E9F / (now - windowStart);
        windowStart = now;
        frames = 0;
        second(fps, target);
    }

    /** A second passed at {@code fps}. */
    void second(float fps, int target) {
        if (before >= 0) {
            boolean helped = fps > before * 1.04F || fps >= target * 0.95F;
            before = -1;
            if (!helped && level > 1) {
                level--;
                hold = 30;
                return;
            }
        }
        if (hold > 0) {
            hold--;
            return;
        }
        if (fps < target * 0.92F && level < LEVELS.length - 1) {
            if (good < 0) {
                backoff = Math.min(120, backoff * 2); // the last step up was too much
            }
            before = fps;
            level++;
            good = 0;
        } else if (fps >= target * 0.97F && level > 1) {
            good = Math.max(good, 0) + 1;
            if (good >= backoff) {
                level--;
                good = -3;
            }
        } else if (good < 0) {
            good++;
        }
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * A scuttler drawn up a wall it climbs, its rider with it (0.98.21, the owner: "Scuttlers should also orient vertically
 * (and their riders) vertically when climbing walls. But only on surfaces more than 3-4 blocks high so it they dont
 * constantly flip back and forth from basic block stepping vs needing to wall climb").
 */
public final class WallPoseRules {
    /** The least wall it turns up: a face this many blocks tall. */
    public static final int MIN_WALL = 4;
    /** How far a scan runs up and down the wall's face from beside the scuttler. */
    public static final int SCAN = 8;
    /** How much of the turn it makes each tick: a quarter turn over 4 ticks, either way. */
    public static final float STEP = 0.25F;

    private WallPoseRules() {
    }

    /** Whether a face {@code height} blocks tall turns it up the wall. */
    public static boolean tall(int height) {
        return height >= MIN_WALL;
    }

    /** The turn (0 flat, 1 up the wall) a tick after {@code from}, heading for {@code to}. */
    public static float step(float from, float to) {
        return from < to ? Math.min(to, from + STEP) : Math.max(to, from - STEP);
    }
}

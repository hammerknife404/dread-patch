package io.github.hammerknife404.dreadpatch.magic;

/**
 * Dread thralls and liches riding scuttlers (0.98.18, the owner: "Dread thralls and dread liches can mount large enough
 * scuttlers like skeleton jokeys"). A scuttler's size is Ice and Fire's 0.5-1.65 (its box 1.5 x 1.3 times that); at
 * {@link #MIN_SIZE} it's a spider's breadth and half again its height, big enough for a thrall's 0.6 x 1.95.
 */
public final class JockeyRules {
    /** The smallest scuttler that carries a rider: a little over half of them (sizes are even over 0.5-1.65). */
    public static final float MIN_SIZE = 1.0F;
    /**
     * The smallest that carries a dread knight (1.0.22, the owner: "Max sized scuttlers can carry dread knights"): the
     * largest tenth of them, sizes 1.5 to 1.65 (2.25 x 1.95 to 2.5 x 2.15), under a knight 2.7 tall.
     */
    public static final float KNIGHT_MIN_SIZE = 1.5F;
    /** How far a rider looks for one, and how near it mounts. */
    public static final double LOOK = 10.0;
    public static final double MOUNT = 2.0;
    /** A skeleton's riding offset on its spider, before the scuttler's size. */
    public static final float RIDING_OFFSET = -0.7F;

    /**
     * Dread jockeys spawning so (0.98.19, the owner: "Do add 'dread jockeys' as natural rare spawns too. Size 1+ is
     * good"): this share of the scuttlers of {@link #MIN_SIZE} or more that come naturally carry a thrall, as about one
     * spider in a hundred carries a skeleton; a little under 3 in 100 of all of them. Never a lich: their natural
     * spawning was undone at the owner's word (0.87.0).
     */
    public static final double SPAWN_CHANCE = 0.05;

    private JockeyRules() {
    }

    /** Whether a scuttler of {@code size} carries a rider. */
    public static boolean carries(float size) {
        return size >= MIN_SIZE;
    }

    /** Whether a scuttler of {@code size} carries a knight. */
    public static boolean carriesKnight(float size) {
        return size >= KNIGHT_MIN_SIZE;
    }

    /** Whether a scuttler of {@code size} that came naturally carries a thrall, given a roll in 0..1. */
    public static boolean spawnsRidden(float size, double roll) {
        return carries(size) && roll < SPAWN_CHANCE;
    }

    /** How near a rider has to be to mount one of {@code size}: its reach grown with it. */
    public static double mountDistance(float size) {
        return MOUNT + 0.75 * size;
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * Dread thralls and liches riding scuttlers (0.98.18, the owner: "Dread thralls and dread liches can mount large enough
 * scuttlers like skeleton jokeys"). A scuttler's size is Ice and Fire's 0.5-1.65 (its box 1.5 x 1.3 times that); at
 * {@link #MIN_SIZE} it's a spider's breadth and half again its height, big enough for a thrall's 0.6 x 1.95.
 */
public final class JockeyRules {
    /** The smallest scuttler that carries a rider: a little over half of them (sizes are even over 0.5-1.65). */
    public static final float MIN_SIZE = 1.0F;
    /** How far a rider looks for one, and how near it mounts. */
    public static final double LOOK = 10.0;
    public static final double MOUNT = 2.0;
    /** A skeleton's riding offset on its spider, before the scuttler's size. */
    public static final float RIDING_OFFSET = -0.7F;

    private JockeyRules() {
    }

    /** Whether a scuttler of {@code size} carries a rider. */
    public static boolean carries(float size) {
        return size >= MIN_SIZE;
    }

    /** How near a rider has to be to mount one of {@code size}: its reach grown with it. */
    public static double mountDistance(float size) {
        return MOUNT + 0.75 * size;
    }
}

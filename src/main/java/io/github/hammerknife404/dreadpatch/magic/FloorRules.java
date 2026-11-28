package io.github.hammerknife404.dreadpatch.magic;

/**
 * The cover over the bedrock (0.98.12) made uneven (0.98.16, the owner: "Make the bottom ice and rocky layers above
 * the bedrock layers in the open pools slightly bumpy, some flat areas are ok"): {@link #COVER} layers everywhere,
 * and where a slow noise rises past {@link #FLAT_BELOW}, up to {@link #MAX_BUMP} more, only into open water or air.
 * So a bit under half the floor stays flat, the rest in low mounds a few blocks high.
 */
public final class FloorRules {
    /** The layers over the bedrock everywhere. */
    public static final int COVER = 4;
    /** The most a mound adds over them. */
    public static final int MAX_BUMP = 3;
    /** Noise (in -1..1) at or under this leaves the floor flat. */
    public static final double FLAT_BELOW = -0.2;
    /** Blocks across the broad noise's features, and the fine noise's. */
    public static final double BROAD = 14.0;
    public static final double FINE = 5.0;
    /** How much of the fine noise roughens the broad. */
    public static final double FINE_WEIGHT = 0.3;

    private FloorRules() {
    }

    /** The noise at a column, from the broad and fine noises' values there (each in -1..1). */
    public static double blend(double broad, double fine) {
        return (broad + FINE_WEIGHT * fine) / (1.0 + FINE_WEIGHT);
    }

    /** The layers a mound adds at a column whose blended noise is {@code noise}: 0 (flat) to {@link #MAX_BUMP}. */
    public static int bump(double noise) {
        if (noise <= FLAT_BELOW) {
            return 0;
        }
        double rise = (noise - FLAT_BELOW) / (1.0 - FLAT_BELOW);
        return Math.min(MAX_BUMP, (int) Math.round(rise * (MAX_BUMP + 0.5)));
    }
}

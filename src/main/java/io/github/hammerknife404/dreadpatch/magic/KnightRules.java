package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free rules for Ice and Fire's dread knights (0.75.0, the owner's Feature_Dump_11-24: "Scaled 50%
 * larger, move faster, adjust step height to match size, and can duck into 2-block-tall hallways and still
 * attack"; then "should not be 50% faster, keep them the same speed or at most an 8th faster. They should
 * also duck like a player to 'squeez' into lower areas").
 */
public final class KnightRules {
    /** Half again as large: Ice and Fire's 0.6 x 1.8 becomes 0.9 x 2.7. */
    public static final double SCALE_BONUS = 0.5;
    /** An eighth faster, the owner's most. */
    public static final double SPEED_BONUS = 0.125;
    /** A step a full block high (a mob's 0.6, grown with it, and a little more, so it walks up blocks). */
    public static final double STEP_BONUS = 0.4;
    /** Crouched it stands this tall, fitting a 2-block passage, as a player crouches into 1.5. */
    public static final float CROUCH_HEIGHT = 1.8F;
    /** Its eyes, crouched: as a standing mob's, 0.85 of its height. */
    public static final float CROUCH_EYES = 0.85F;
    /** How it's drawn crouched: leaning forward, squashed, so it fits under what it ducks under. */
    public static final float LEAN_DEGREES = 25.0F;
    /**
     * Its knockback resistance (0.98.15, the owner: "Make dread knights have high knockback resistance. A snow golem
     * should not push such a mob back with a mere snowball"): a ravager's 0.75 and a little more, so a blow moves it a
     * fifth as far. A hit that does it no harm (a snowball, an egg) doesn't move it at all ({@link #shoved}).
     */
    public static final double KNOCKBACK_RESISTANCE = 0.8;

    /**
     * Where a knight sits on what it rides (0.98.17, the owner: "double check dread knights sitting above dread
     * horses"): a zombie's riding offset and a little more, its feet this far under the seat before its scale. Ice and
     * Fire gave it none, so it stood on the horse's back, its hips a block over the saddle; at a zombie's 0.7 it still
     * sat a little high (0.98.20, the owner's picture: "a slight offset correction needed").
     */
    public static final float RIDING_OFFSET = -0.85F;
    /**
     * Dread horses, which only knights ride, grown as the knights are (0.98.17, the owner: "Now that dread knights are
     * larger, should dread horses be scaled up too? Im thinking yes to share the scale").
     */
    public static final double HORSE_SCALE_BONUS = SCALE_BONUS;
    /**
     * A Dread Horse's speed while a knight rides it (0.98.22, the owner: "dread knight horses should be ridden faster"):
     * a mob's pace goes about with the square of its speed, and a horse's 0.3 was barely over a knight's 0.28 afoot
     * (1.14 times its pace); a quarter more makes it about 1.8 times.
     */
    public static final double RIDDEN_HORSE_SPEED_BONUS = 0.25;

    /** Whether a hit of {@code damage} moves a knight at all: only one that hurts it. */
    public static boolean shoved(float damage) {
        return damage > 0.0F;
    }

    /**
     * Better Mob Combat Reimagined's reach for a mob's swing, before its config's extra: 2.5 blocks however large the
     * mob (0.85.0, the owner: "Verify/add compensated melee attack reach/range"). A knight's is grown with it.
     */
    public static final double BMCR_REACH = 2.5;

    /** What a knight's weapon adds to that reach: the reach grown as the knight is. */
    public static double reachBonus() {
        return BMCR_REACH * SCALE_BONUS;
    }

    private KnightRules() {
    }

    /** Its crouched height, given its standing height: never more than standing. */
    public static float crouchedHeight(float standing) {
        return Math.min(standing, CROUCH_HEIGHT);
    }

    /** How tall a crouching humanoid model stands against standing: a player's 1.5 of 1.8. */
    public static final float HUMANOID_CROUCH_SHARE = 1.5F / 1.8F;

    /**
     * The vertical squash that, with a humanoid model's own crouch, draws a {@code standing}-tall body {@code crouched}
     * tall (the queen, 1.0.8: her model crouches as a player's, which alone leaves her too tall for a 2-block passage).
     */
    public static float crouchSquash(float standing, float crouched) {
        if (standing <= 0.0F || crouched >= standing * HUMANOID_CROUCH_SHARE) {
            return 1.0F;
        }
        return crouched / (standing * HUMANOID_CROUCH_SHARE);
    }

    /** The vertical squash that, with the lean, draws a {@code standing}-tall body {@code crouched} tall. */
    public static float drawnSquash(float standing, float crouched) {
        if (standing <= 0.0F || crouched >= standing) {
            return 1.0F;
        }
        return (float) (crouched / (standing * Math.cos(Math.toRadians(LEAN_DEGREES))));
    }
}

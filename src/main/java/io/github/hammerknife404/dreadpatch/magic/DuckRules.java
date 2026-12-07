package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: ducking past the knights and the queen ({@link KnightRules}). Dread thralls and ghouls (1.0.20, the owner:
 * "give dread thralls and ghouls the duck like the player, dread knights and dread queen"), a player's size, crouch to a
 * player's {@link #PLAYER_CROUCH_HEIGHT}. Dread Horses ("Dread Horses can also duck and while having a rider") crouch to
 * {@link #HORSE_CROUCH_SHARE} of their height, and a knight in the saddle ducks with its horse, leaning
 * {@link #RIDER_LEAN_DEGREES} over its neck from the hips, so the two fit a 3-block passage where standing they need 4.
 */
public final class DuckRules {
    /** A crouching player's height, and a ducking thrall's or ghoul's (0.6 x 1.8, a player's size). */
    public static final float PLAYER_CROUCH_HEIGHT = 1.5F;
    /** A Dread Horse crouched: three quarters of its height (grown 1.5 times, 2.4 to 1.8, a 2-block passage). */
    public static final float HORSE_CROUCH_SHARE = 0.75F;
    /**
     * A dread scuttler crouched (1.0.20, the owner: "scuttlers can duck showing their tail/back segment lay flatter too
     * during ducks"): seven tenths of its height (Ice and Fire's 1.3 x its size: the largest, 2.15, to 1.5).
     */
    public static final float SCUTTLER_CROUCH_SHARE = 0.7F;
    /** How much of their pitch its back segments and tail keep, fully ducked: laid flatter. */
    public static final float SCUTTLER_BACK_KEPT = 0.3F;
    /** How far a scuttler's drawn duck goes a tick, of the whole: four ticks down or up. */
    public static final float SCUTTLER_DUCK_STEP = 0.25F;
    /** A rider ducking with its horse leans this far forward over its neck from its hips. */
    public static final float RIDER_LEAN_DEGREES = 45.0F;

    private DuckRules() {
    }

    /** A crouched thrall's or ghoul's height: a player's crouch, never more than standing. */
    public static float playerCrouch(float standing) {
        return Math.min(standing, PLAYER_CROUCH_HEIGHT);
    }

    public static float horseCrouch(float standing) {
        return standing * HORSE_CROUCH_SHARE;
    }

    public static float scuttlerCrouch(float standing) {
        return standing * SCUTTLER_CROUCH_SHARE;
    }

    /** A back segment's pitch at {@code ducked} of the way into a duck (0 standing, 1 ducked). */
    public static float flattened(float pitch, float ducked) {
        float d = Math.max(0.0F, Math.min(1.0F, ducked));
        return pitch * (1.0F - d * (1.0F - SCUTTLER_BACK_KEPT));
    }

    /**
     * How high a horse and its rider reach: the seat (the horse's top less the rider's hips over its feet) and the rider
     * on it. Its {@code riderHips} is the rider's vehicle attachment, the same standing or crouched (it sits as deep).
     */
    public static float stackTop(float horseHeight, float riderHips, float riderHeight) {
        return horseHeight - riderHips + riderHeight;
    }

    /**
     * How much of a block at its head's level a mob needs open from that block's floor to pass crouched: what's left of
     * its crouched height over the {@code blocksBelow} full blocks under its head. A top slab (from 0.5 up) passes a
     * thrall's 1.5 over one block; a closed top trapdoor (from 0.8125 up) a knight's 1.8.
     */
    public static double headroomNeeded(float crouched, int blocksBelow) {
        return crouched - blocksBelow;
    }

    /** Whether a block whose collision starts {@code bottom} up its cell leaves room for that. */
    public static boolean roomUnder(double bottom, double needed) {
        return bottom >= needed - 1.0E-6;
    }

    /** How tall a body {@code length} long from its pivot stands leaning {@code degrees} forward. */
    public static double leaned(double length, float degrees) {
        return length * Math.cos(Math.toRadians(degrees));
    }
}

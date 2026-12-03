package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free rules for the dread phantom (0.45.0): what its bite leaves, how often it dives, and how
 * many come when they're called.
 * <ul>
 * <li>Its bite rolls Rimefrost (the slow) and Withering Rime apart, so both can land (the owner: "it
 * would still be possible for both to apply"; ours: 35% and 15%).</li>
 * <li>Its aggression scales with difficulty: vanilla's 8–11 s between dives on Easy, less above it,
 * and a new target is dived on sooner.</li>
 * <li>The queen, a Dread Lich and Syndrigossa call 1–2 every 45 s while they've a target, at most 4
 * of theirs at once; the spell calls 2 for 60 s.</li>
 * </ul>
 */
public final class PhantomRules {
    /** Every sound of theirs at 45% (0.64.0, the owner: "Lower all dread phantom sounds by 55% globally"). */
    public static final float VOLUME = 0.45F;
    /**
     * The usual quieting of vanilla's phantoms, done on ours (0.98.31, the owner: "Make the more common sound adjustments
     * to the dread phantoms that usually get applied to vanilla phantoms. Like volume stepping, closer range to hear, less
     * frequency"): its swoop at {@link #SWOOP_VOLUME} (vanilla's 10, which Minecraft hears 16 blocks a point of volume
     * past 1: 160 blocks, 72 at our 45%; at 1, 16), its idle sounds every {@link #AMBIENT_INTERVAL} ticks or so (a mob's
     * 80), and a flock quieter each ({@link #crowdVolume}).
     */
    public static final float SWOOP_VOLUME = 1.0F;
    public static final int AMBIENT_INTERVAL = 240;
    /** How far round one counts its flock, and the least a crowd brings each down to. */
    public static final double CROWD_RANGE = 16.0;
    public static final float CROWD_FLOOR = 0.35F;

    /** Each one's share of its volume with {@code count} of them (itself among them) within {@link #CROWD_RANGE}: 1 alone, then 1/sqrt(n). */
    public static float crowdVolume(int count) {
        return count <= 1 ? 1.0F : Math.max(CROWD_FLOOR, (float) (1.0 / Math.sqrt(count)));
    }

    public static final float RIMEFROST_CHANCE = 0.35F;
    public static final float WITHERING_CHANCE = 0.15F;
    public static final int RIMEFROST_TICKS = 100;
    public static final int WITHERING_TICKS = 60;

    /** A Dread summoner's first call this long into a fight, then one every {@link #CALL_COOLDOWN}; blocked, it tries again after {@link #CALL_RETRY}. */
    public static final int FIRST_CALL = 300;
    public static final int CALL_COOLDOWN = 900;
    public static final int CALL_RETRY = 20;
    public static final int MAX_STANDING = 4;

    /**
     * The spell (scroll only): how many by its level, and for how long. Three levels since 1.0.3 (the owner: "Dread Phantom
     * spell goes to level 3 legendary - rank 2 summons 3 and rank 3 summons 5"); one level of 2 until then.
     */
    static final int[] SPELL_COUNTS = {2, 3, 5};
    public static final int SPELL_MAX_LEVEL = SPELL_COUNTS.length;
    public static final int SPELL_SECONDS = 60;

    /** How many the spell calls at {@code level} (1 to {@link #SPELL_MAX_LEVEL}, clamped). */
    public static int spellCount(int level) {
        return SPELL_COUNTS[Math.max(1, Math.min(SPELL_MAX_LEVEL, level)) - 1];
    }

    /** Vanilla's difficulty ids. */
    public static final int EASY = 1;
    public static final int NORMAL = 2;
    public static final int HARD = 3;

    /**
     * Into water (0.86.0, the owner: "Dread phantoms are slowed by water some, but only persue up to about 8 blocks down
     * to attack or feed"): in water its flight keeps {@link #WATER_DRAG} of its speed a tick, and it goes after nothing
     * more than {@link #MAX_DEPTH} blocks under the surface.
     */
    public static final double WATER_DRAG = 0.8;
    public static final int MAX_DEPTH = 8;

    /** Whether something {@code depth} blocks under water (0 out of it) is still in a dread phantom's reach. */
    public static boolean withinDepth(int depth) {
        return depth <= MAX_DEPTH;
    }

    private PhantomRules() {
    }

    /** Whether a bite leaves Rimefrost, from a roll in {@code [0, 1)}. */
    public static boolean rimefrost(float roll) {
        return roll < RIMEFROST_CHANCE;
    }

    /** Whether a bite leaves Withering Rime, from its own roll in {@code [0, 1)}. */
    public static boolean witheringRime(float roll) {
        return roll < WITHERING_CHANCE;
    }

    /** How many a summoner calls: as many as it wants (1–2), but never past {@link #MAX_STANDING} of its own. */
    public static int toCall(int standing, int wanted) {
        return Math.max(0, Math.min(wanted, MAX_STANDING - standing));
    }

    /**
     * Ticks between dives, from a roll in {@code [0, 1)}: vanilla's 8–11 s on Easy (and Peaceful,
     * though none stay), 6–8 s on Normal, 4–6 s on Hard.
     */
    public static int swoopTicks(int difficulty, double roll) {
        double r = Math.max(0.0, Math.min(1.0, roll));
        if (difficulty >= HARD) {
            return 80 + (int) (r * 40);
        }
        if (difficulty == NORMAL) {
            return 120 + (int) (r * 40);
        }
        return 160 + (int) (r * 60);
    }

    /** Ticks before it dives on a target it's just taken (revenge, or its summoner's): vanilla's 10 on Easy, sooner above it. */
    public static int firstSwoopTicks(int difficulty) {
        if (difficulty >= HARD) {
            return 2;
        }
        return difficulty == NORMAL ? 5 : 10;
    }
}

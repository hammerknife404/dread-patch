package io.github.hammerknife404.dreadpatch.magic;

import java.util.Random;

/**
 * Game-free rules for what comes on its own in the Dreadlands (0.52.0, the owner's second drop):
 * <ul>
 * <li><b>The Dread</b> (Ice and Fire's thralls, ghouls, knights and scuttlers, her court's mix), day and
 * night, more in snow and a little more again in a heavy snowstorm (thunder): every
 * {@link #SPAWN_INTERVAL} each player has a one-in-N chance, N by the weather (the server config's,
 * defaults {@link #CLEAR_ONE_IN} / {@link #SNOW_ONE_IN} / {@link #STORM_ONE_IN}), of 1-3 rising 24-48
 * blocks off, never past {@link #CAP} of them within {@link #CAP_RANGE}.</li>
 * <li><b>Patrols</b>, small, day and night: every {@link #PATROL_INTERVAL}, one in {@link #PATROL_ONE_IN}
 * a player, a dread knight on foot leading 2-4 more, 32-48 blocks off, walking the waste; near a spire one in
 * {@link #PATROL_NEAR_SPIRE_ONE_IN}, and only {@link #PATROL_NEAR_SPIRE_SPACING} from another patrol (0.98.24).</li>
 * <li><b>Dread phantoms</b> come more often near a spire: one in {@link #PHANTOM_NEAR_SPIRE_ONE_IN}
 * instead of {@link #PHANTOM_ONE_IN} every 30 s.</li>
 * </ul>
 */
public final class DreadlandsSpawning {
    public enum Weather { CLEAR, SNOW, STORM }

    public static final int SPAWN_INTERVAL = 200;
    public static final int CLEAR_ONE_IN = 12;
    public static final int SNOW_ONE_IN = 6;
    public static final int STORM_ONE_IN = 5;
    public static final int CAP = 8;
    public static final double CAP_RANGE = 64.0;
    public static final double MIN_DISTANCE = 24.0;
    public static final double MAX_DISTANCE = 48.0;

    public static final int PATROL_INTERVAL = 2400;
    public static final int PATROL_ONE_IN = 3;
    /**
     * Near a spire (within {@link #SPIRE_REACH}), more (0.98.24, the owner: "Dread patrols are generally increased near
     * dread spires"): every time, and with another patrol only half as far off kept clear.
     */
    public static final int PATROL_NEAR_SPIRE_ONE_IN = 1;
    public static final double PATROL_SPACING = 128.0;
    public static final double PATROL_NEAR_SPIRE_SPACING = 64.0;
    public static final double PATROL_MIN_DISTANCE = 32.0;
    public static final double PATROL_MAX_DISTANCE = 48.0;
    /** A patrol's next waypoint, this far from where its leader stands. */
    public static final double PATROL_LEG_MIN = 64.0;
    public static final double PATROL_LEG_MAX = 128.0;

    public static final int PHANTOM_ONE_IN = 8;
    public static final int PHANTOM_NEAR_SPIRE_ONE_IN = 3;
    /** How near a spire's middle counts as near it. */
    public static final double SPIRE_REACH = 96.0;
    /**
     * Vanilla's undead strayed in (0.60.0, the owner's dump: "Add vanilla undead and cold variants ... at low weights";
     * ours): a one-in-this chance per player every {@link #SPAWN_INTERVAL} of 1-2, never past {@link #UNDEAD_CAP}
     * of them within {@link #CAP_RANGE}.
     */
    public static final int UNDEAD_ONE_IN = 16;
    public static final int UNDEAD_CAP = 4;
    /**
     * Iron's ice spiders near the Dreadlands' villages (0.98.6, the owner: "Frost spiders can also sometimes spawn near
     * villages too"): within {@link #VILLAGE_REACH} of a village's middle, on the same roll, one in {@link #ICE_SPIDER_ONE_IN}
     * a player of 1-2, never past {@link #ICE_SPIDER_CAP} within 64.
     */
    public static final int ICE_SPIDER_ONE_IN = 20;
    public static final int ICE_SPIDER_CAP = 2;
    /**
     * Underground (1.0.12, the owner: "Allow more vanilla undead to spawn in caves, along with rare ice spiders"): on the same
     * roll, one in {@link #CAVE_UNDEAD_ONE_IN} a player of 1-2 of the same undead on a dark cave floor near them, never past
     * {@link #CAVE_UNDEAD_CAP} undead out of the sky within 64 (their own count, so the surface's don't crowd them out); and one
     * in {@link #CAVE_ICE_SPIDER_ONE_IN} of an ice spider there, under the ice spiders' cap.
     */
    public static final int CAVE_UNDEAD_ONE_IN = 8;
    public static final int CAVE_UNDEAD_CAP = 4;
    public static final int CAVE_ICE_SPIDER_ONE_IN = 60;
    public static final double VILLAGE_REACH = 96.0;
    /**
     * An abandoned village's Dread Lich (0.70.0, the owner: "Ice and Fire's Liches Should sometimes spawn in dread
     * villages"; ours: one village in this many, at its heart as it's made).
     */
    public static final int VILLAGE_LICH_ONE_IN = 3;
    /** Which, by weight: stray 3, zombie 2, skeleton 2, zombie villager 1 (cold kinds first; no husks, a desert's). */
    public enum Undead {
        STRAY(3), ZOMBIE(2), SKELETON(2), ZOMBIE_VILLAGER(1);

        public final int weight;

        Undead(int weight) {
            this.weight = weight;
        }
    }

    public static final int UNDEAD_WEIGHT = 8;

    /** The undead kind for a roll in 0 to {@link #UNDEAD_WEIGHT} - 1. */
    public static Undead undead(int roll) {
        for (Undead kind : Undead.values()) {
            if (roll < kind.weight) {
                return kind;
            }
            roll -= kind.weight;
        }
        return Undead.STRAY;
    }

    private DreadlandsSpawning() {
    }

    /** One in how many, for the weather, from the three settings. Zero or less means never. */
    public static int oneIn(Weather weather, int clear, int snow, int storm) {
        return switch (weather) {
            case CLEAR -> clear;
            case SNOW -> snow;
            case STORM -> storm;
        };
    }

    /** Whether a one-in-{@code oneIn} chance comes up. Zero or less never does. */
    /** How far from another patrol's leader a new patrol may rise. */
    public static double patrolSpacing(boolean nearSpire) {
        return nearSpire ? PATROL_NEAR_SPIRE_SPACING : PATROL_SPACING;
    }

    public static boolean comesUp(int oneIn, Random random) {
        return oneIn > 0 && random.nextInt(oneIn) == 0;
    }

    /**
     * The Dreadlands' spawn rate by difficulty (1.0.30, the owner: "Increase the default spawn numbers for all dreadlands mobs
     * across all difficulties, keeping easy normal and hard slightly different to reflect difficulty"): every Dreadlands spawn
     * chance is this many times its one-in setting, and every cap there this many times its setting. Easy, Normal, Hard (the
     * server config's defaults); Peaceful has none.
     */
    public static final double[] DEFAULT_RATES = {1.25, 1.5, 1.75};

    /** Whether a one-in-{@code oneIn} chance comes up, made {@code rate} times as likely (never past certain). Zero or less never does. */
    public static boolean comesUp(int oneIn, double rate, Random random) {
        return oneIn > 0 && rate > 0.0 && random.nextDouble() * oneIn < rate;
    }

    /** A cap of {@code cap}, at {@code rate}: rounded to the nearest, and never below 1 unless the cap is 0. */
    public static int scaledCap(int cap, double rate) {
        return cap <= 0 || rate <= 0.0 ? 0 : Math.max(1, (int) Math.round(cap * rate));
    }

    /** How many rise together: 1-3, never past the cap. */
    public static int groupSize(int standing, int cap, Random random) {
        return Math.max(0, Math.min(1 + random.nextInt(3), cap - standing));
    }

    /** A patrol: its leader and 2-4 more. */
    public static int patrolFollowers(Random random) {
        return 2 + random.nextInt(3);
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the Dread Fish (0.71.0, the owner's spec: "an elongated, serpentine dread-anglerfish ... scaling in size
 * from a standard fish up to a squid (~0.6 to 1.4 blocks long) with HP scaling roughly from 10–18 and 4 natural armor
 * points"; its aura "every few seconds" for "a few seconds", its lure "remaining off far more often than on", a Frenzy
 * "doubling the fish's attack speed", a bite with "a low chance" of Withering Rime, food healing "roughly 0.25 to 1 HP
 * per item"; spawning in dark water "(minimum 1x2 water blocks) at light level 6 or below"). Where the spec gave no
 * number, the number is ours.
 */
public final class DreadFishRules {
    /** Its model's length at scale 1, in blocks: curled at rest, about 2 across (tools/models/make_dread_fish.py prints it). */
    public static final double MODEL_LENGTH = 2.0;
    /**
     * How big it comes, across its curl: 0.6 to 2.5 blocks (0.71.1, the owner: "up to about 2.5 on average with a rare
     * alpha or matron getting that large say up to 3.5 or 4"; 0.71.0's spec had 0.6-1.4); and one in {@link #ALPHA_ONE_IN}
     * an alpha or matron, 2.5 to 4.
     */
    public static final double LENGTH_MIN = 0.6;
    public static final double LENGTH_MAX = 2.5;
    public static final double ALPHA_LENGTH_MAX = 4.0;
    /** Ours: rare. */
    public static final int ALPHA_ONE_IN = 20;
    /** Its health, with its size: 10 to 18 (the spec's), and on up the same line for an alpha, to 24.5. */
    public static final double HEALTH_MIN = 10.0;
    public static final double HEALTH_MAX = 18.0;
    public static final double ARMOR = 4.0;
    /** Its bite, with its size: 2 to 4 (ours), an alpha's up to 5.5. */
    public static final double BITE_MIN = 2.0;
    public static final double BITE_MAX = 4.0;

    /** Its attribute speed (as an axolotl's), times these in water and on land (ours: swift in water, a slither on land). */
    public static final double SPEED = 1.0;
    public static final float WATER_SPEED = 0.035F;
    public static final float LAND_SPEED = 0.2F;

    /** Ticks between bites, and in a Frenzy (twice as fast). */
    public static final int BITE_TICKS = 20;
    public static final int FRENZY_BITE_TICKS = 10;
    /** A bite's chance of Withering Rime, and how long it lasts (ours). */
    public static final float WITHERING_CHANCE = 0.1F;
    public static final int WITHERING_TICKS = 60;
    /**
     * A Rime Wyrm's bite (1.0.18, the owner: "Rimefrost Wyrm dread fish variants invflist withering rimefrost II 50% per bit
     * refreshing if already infected"): half its bites lay Withering Rime II, for {@link #WITHERING_TICKS} afresh on one
     * already withering.
     */
    public static final float WYRM_WITHERING_CHANCE = 0.5F;
    public static final int WYRM_WITHERING_AMPLIFIER = 1;
    /**
     * A lantern Rime Wyrm's Lich Skull (1.0.18, the owner: "The lantern alpha variant can fire a lich skull level 1 from its
     * lantern once ever 8 - 24 seconds"): in a fight, its foe in sight, every 160-480 ticks, at the spell's level 1.
     */
    public static final int SKULL_LEVEL = 1;
    public static final int SKULL_MIN_TICKS = 160;
    public static final int SKULL_SPREAD_TICKS = 320;
    /**
     * A fish without a lantern breathes Sublimate (1.0.18, the owner: "The non-lantern dread fish in general can also use
     * level 1 whiteout ... during pursuits or combat against any number of foes"; asked, Sublimate at level 1): its cone
     * on its foes in reach, every 160-320 ticks (ours: the spell's own 8 s cooldown, up to twice that).
     */
    public static final int SUBLIMATE_LEVEL = 1;
    public static final int SUBLIMATE_MIN_TICKS = 160;
    public static final int SUBLIMATE_SPREAD_TICKS = 160;

    /** Its aura (in combat only): this far (4, 5 since 0.91.0 at the owner's word), every 3-5 s, its effect 4 s; a Frenzy 4 s once it catches anything (ours). */
    public static final double AURA_RADIUS = 5.0;
    public static final int AURA_MIN_TICKS = 60;
    public static final int AURA_SPREAD_TICKS = 40;
    public static final int AURA_EFFECT_TICKS = 80;
    public static final int FRENZY_TICKS = 80;
    /**
     * A Glowing target sends it into a Frenzy (0.76.0, the owner: "Highlighted creatures also send dread fish into
     * frenzies"), kept up this many ticks at a time while it glows.
     */
    public static final int GLOW_FRENZY_TICKS = 20;
    /**
     * One in this many spawns with its lantern (0.76.0, the owner: "Only about 10-25% spawn with the lantern"; ours 1 in 6,
     * about 17%). Without one it has no lure at all ("no fish horns"), and no pulse (asked: "No pulse without it").
     */
    public static final int LANTERN_ONE_IN = 6;
    /**
     * Its lure reaching out while it hunts or swims about, drawn in while still (0.76.0, the owner: "It retracts closer
     * when idle and extends out when searching"): how much of the way a tick (0 drawn in, 1 out).
     */
    public static final float REACH_STEP = 0.08F;
    /**
     * Where its lantern's glass hangs reaching out and drawn in, in model pixels from its feet ({@code x} to its left, {@code y}
     * up, {@code z} back), at scale 1: {@code tools/models/make_dread_fish.py} prints them.
     */
    public static final double[] LANTERN_OUT = {9.0, 24.0 - 10.6, -15.1};
    public static final double[] LANTERN_IN = {9.0, 24.0 - 4.9, -11.6};

    /** On land, in combat: a lunge at a target 1.5-5 blocks off, then 2 s before the next (ours). */
    public static final double LUNGE_MIN = 1.5;
    public static final double LUNGE_MAX = 7.0;  // 5 until 0.90.1, when its lunge became the leap
    public static final int LUNGE_TICKS = 40;

    /** Out of water it looks for water this far round (and this far up or down). */
    public static final int WATER_SEARCH = 12;
    public static final int WATER_SEARCH_DEPTH = 4;
    /** It looks for food this far round, and eats one item every this many ticks. */
    public static final double FOOD_SEARCH = 8.0;
    public static final int EAT_TICKS = 10;

    /**
     * Its lure's light in steps of this many ticks, lit on about this share of them, easing between dark and lit over
     * {@link #FADE_TICKS}, each lit step at its own brightness from {@link #DIMMEST_LIT} up (0.99.0, the owner: "Dread fish
     * lanterns should blink less chaotically or on/off so quick. Add a small dimming as it brightens or dims"; until then
     * on or off in 3-tick steps, a lit one stuttering).
     */
    public static final int FLICKER_STEP = 20;
    public static final double LIT_SHARE = 0.35;
    public static final float FADE_TICKS = 10.0F;
    public static final float DIMMEST_LIT = 0.7F;
    /** And burns bright this long after a pulse. */
    public static final int FLARE_TICKS = 10;

    /** Spawning in the Dreadlands: no brighter than this (their sun is never past 6). */
    public static final int MAX_LIGHT = 6;
    public static final int SUN_CAP = 6;
    /** Each player's one-in-this chance every 10 s of one in dark water near them (on top of the cave and chasma rolls). */
    public static final int DARK_WATER_ONE_IN = 10;
    /**
     * In the Rime Chasma (0.84.1, the owner: "Rime fish can spawn naturally on the surface of chasmas, but prefer water"):
     * each player's one-in-this chance every 10 s of one more there: in dark water near them if there's any, else out on
     * the chasma's open floor.
     */
    public static final int CHASMA_SURFACE_ONE_IN = 20;
    /** Never past this many within 64 of the player. */
    public static final int CAP = 4;
    /**
     * The deeps (1.0.12, the owner: "Allow more dread fish to spawn in the large underground lakes that spawn near ontop of the
     * bedrock layers"): with the player within {@link #DEEP_REACH} over the deeps' water, each player's one-in-this chance every
     * 10 s of a Dread Fish in it (dark water down there, 8-32 off), never past {@link #DEEP_CAP} fish within 64.
     */
    public static final int DEEP_ONE_IN = 3;
    public static final int DEEP_CAP = 8;
    public static final int DEEP_REACH = 48;
    /** Where: 8-32 blocks off, within 16 up or down. */
    public static final int SEARCH_MIN = 8;
    public static final int SEARCH_MAX = 32;
    public static final int SEARCH_DEPTH = 16;

    /**
     * 0.86.0 (the owner: "Double aggro range on glowing/highlighted targets, swim slowly in a straight line while idle,
     * and add a Sea Serpent-style water leap attack/feed (few blocks high, 3–8s cooldown)"): a Glowing target is noticed
     * {@link #GLOW_RANGE_FACTOR} times as far off; idle, it cruised slowly in straight lines until 0.90.1 (now it swims
     * as a dolphin, below); and from just under the surface (within
     * {@link #LEAP_DEPTH}) it leaps at prey or food up to {@link #LEAP_MAX_HEIGHT} over the water and {@link #LEAP_REACH}
     * off, every {@link #LEAP_MIN_COOLDOWN} to {@link #LEAP_MAX_COOLDOWN} ticks at most.
     */
    public static final double GLOW_RANGE_FACTOR = 2.0;
    /** Idle, it swims as a dolphin does (0.90.1, the owner: "dread fish need to swim and mimic dolphins in the water"):
     * at its full pace (0.5 until then, which crept), a new way every {@link #SWIM_INTERVAL} ticks or so, breaching now
     * and then near the surface (one chance in {@link #BREACH_INTERVAL} a tick). */
    public static final double CRUISE_SPEED = 1.0;
    public static final int SWIM_INTERVAL = 10;
    public static final int BREACH_INTERVAL = 40;
    public static final double LEAP_REACH = 7.0;
    public static final double LEAP_MAX_HEIGHT = 4.0;
    public static final double LEAP_DEPTH = 2.0;
    public static final int LEAP_MIN_COOLDOWN = 60;
    public static final int LEAP_MAX_COOLDOWN = 160;
    /** A mob's gravity, a tick, and its air drag (vanilla's). */
    static final double GRAVITY = 0.08;
    static final double DRAG = 0.98;

    /** A leap's cooldown from a roll in [0, 1): 3 to 8 s. */
    public static int leapCooldown(double roll) {
        return LEAP_MIN_COOLDOWN + (int) (roll * (LEAP_MAX_COOLDOWN - LEAP_MIN_COOLDOWN + 1));
    }

    /**
     * A leap's launch, to clear {@code height} blocks over its start (a block over its prey, at most
     * {@link #LEAP_MAX_HEIGHT}) and come down {@code distance} blocks off: its upward speed and its speed across, a tick.
     */
    public static double[] leap(double distance, double height) {
        double rise = Math.max(1.0, Math.min(LEAP_MAX_HEIGHT, height));
        double up = Math.sqrt(2.0 * GRAVITY * rise) / Math.sqrt(DRAG);
        double airborne = 2.0 * up / GRAVITY;
        double across = Math.min(1.2, distance / Math.max(1.0, airborne));
        return new double[] {up, across};
    }

    /** Whether something {@code dx} across and {@code dy} up is in a leap's reach from under the surface. */
    public static boolean inLeapReach(double dx, double dy) {
        return dx <= LEAP_REACH && dy >= -0.5 && dy <= LEAP_MAX_HEIGHT;
    }

    private DreadFishRules() {
    }

    /** Its {@code generic.scale}, from a roll in [0, 1): 0.6 to 2.5 blocks across. */
    public static double scale(double roll) {
        return (LENGTH_MIN + (LENGTH_MAX - LENGTH_MIN) * roll) / MODEL_LENGTH;
    }

    /** As it spawns: one in {@link #ALPHA_ONE_IN} ({@code alpha} rolled under it) an alpha, 2.5 to 4 across, by {@code roll}. */
    public static double scale(double roll, int alpha) {
        if (alpha != 0) {
            return scale(roll);
        }
        return (LENGTH_MAX + (ALPHA_LENGTH_MAX - LENGTH_MAX) * roll) / MODEL_LENGTH;
    }

    /** Whether one this size is an alpha or matron: past the usual most. */
    /**
     * An alpha's or matron's way of fighting (0.80.0, the owner: "A mix of heavy natural armor and slow easy to read
     * attacks. Hit hrd and with knockback."): heavy armour and toughness, a heavy body hard to shove; a bite every
     * {@link #ALPHA_BITE_TICKS} (a Frenzy's {@link #ALPHA_FRENZY_BITE_TICKS}), each after a wind-up of
     * {@link #ALPHA_WINDUP_TICKS} rearing back, its jaw gaping (in reach as it starts, and still in reach as it ends, or it
     * snaps on air); its bite {@link #ALPHA_BITE_FACTOR} times a size's, with knockback; its lunges half as often.
     */
    public static final double ALPHA_ARMOR = 14.0;
    public static final double ALPHA_TOUGHNESS = 4.0;
    public static final double ALPHA_KNOCKBACK_RESISTANCE = 0.6;
    public static final double ALPHA_KNOCKBACK = 1.5;
    public static final double ALPHA_BITE_FACTOR = 1.75;
    public static final int ALPHA_BITE_TICKS = 50;
    public static final int ALPHA_FRENZY_BITE_TICKS = 30;
    public static final int ALPHA_WINDUP_TICKS = 16;
    public static final int ALPHA_LUNGE_TICKS = 80;

    public static boolean alpha(double scale) {
        return scale * MODEL_LENGTH > LENGTH_MAX + 1e-9;
    }

    /** How far its size is along the usual range: 0 the smallest, 1 the usual largest, past 1 an alpha's (to 4's). */
    static double growth(double scale) {
        double length = Math.max(LENGTH_MIN, Math.min(ALPHA_LENGTH_MAX, scale * MODEL_LENGTH));
        return (length - LENGTH_MIN) / (LENGTH_MAX - LENGTH_MIN);
    }

    /** Its health at {@code scale}, to the half heart: 10 to 18, an alpha's up to 24.5. */
    public static double health(double scale) {
        return Math.round(2.0 * (HEALTH_MIN + (HEALTH_MAX - HEALTH_MIN) * growth(scale))) / 2.0;
    }

    /** An fish's bite at its size: an alpha's {@link #ALPHA_BITE_FACTOR} times what the size's line gives, to the half. */
    public static double fullBite(double scale) {
        double bite = bite(scale);
        return alpha(scale) ? Math.round(2.0 * bite * ALPHA_BITE_FACTOR) / 2.0 : bite;
    }

    public static double bite(double scale) {
        return Math.round(2.0 * (BITE_MIN + (BITE_MAX - BITE_MIN) * growth(scale))) / 2.0;
    }

    /** A bite's chance of Withering Rime: a Rime Wyrm's ({@code alpha}) or any other's. */
    public static float witheringChance(boolean alpha) {
        return alpha ? WYRM_WITHERING_CHANCE : WITHERING_CHANCE;
    }

    /** A bite's Withering Rime's amplifier: II a Rime Wyrm's, I any other's. */
    public static int witheringAmplifier(boolean alpha) {
        return alpha ? WYRM_WITHERING_AMPLIFIER : 0;
    }

    /** Ticks till a lantern Rime Wyrm's next skull, from a roll in [0, 1). */
    public static int skullTicks(double roll) {
        return SKULL_MIN_TICKS + (int) (roll * SKULL_SPREAD_TICKS);
    }

    /** Ticks till a fish without a lantern breathes Sublimate again, from a roll in [0, 1). */
    public static int sublimateTicks(double roll) {
        return SUBLIMATE_MIN_TICKS + (int) (roll * SUBLIMATE_SPREAD_TICKS);
    }

    /** Ticks till its next pulse, from a roll in [0, 1). */
    public static int auraTicks(double roll) {
        return AURA_MIN_TICKS + (int) (roll * AURA_SPREAD_TICKS);
    }

    /** What an item heals it: an eighth of its food's nutrition, 0.25 to 1 (rotten flesh 0.5, a steak 1, an ink sac 0.25). */
    public static float heal(int nutrition) {
        return (float) Math.max(0.25, Math.min(1.0, nutrition / 8.0));
    }

    /** Whether a lunge at a target {@code distance} off is on: on land, on the ground, in sight, its cooldown run. */
    public static boolean lunges(boolean inWater, boolean onGround, double distance, boolean seen, int cooldown) {
        return !inWater && onGround && seen && cooldown <= 0 && distance >= LUNGE_MIN && distance <= LUNGE_MAX;
    }

    /**
     * Whether its lure is lit at {@code tick}: erratic, by a hash of its own {@code seed} and the step, so each fish's
     * flickers its own way, and the same on every client. Off far more often than on.
     */
    /** Whether a spawn, rolling {@code roll} in {@code [0, LANTERN_ONE_IN)}, has its lantern. */
    public static boolean spawnsWithLantern(int roll) {
        return roll == 0;
    }

    /**
     * How straight its body is drawn (0.92.1, the owner: "they curl up or spazz out still"): 0 curled at rest, 1 straight
     * out behind. Until then the curl followed vanilla's limb swing, which counts only movement across the ground and
     * jumps from tick to tick, so a fish swimming up or down, breaching or leaping curled up mid-move, and one swimming
     * unevenly flicked between curled and straight. Now it's its whole speed (blocks a tick, up and down too): straight
     * from {@link #STRAIGHT_AT}, curled under {@link #CURL_UNDER}, always straight off the ground and out of water (a
     * leap, a breach, a fall); quick to straighten, slow to curl back.
     */
    public static final double CURL_UNDER = 0.01;
    public static final double STRAIGHT_AT = 0.05;
    public static final float STRAIGHTEN_STEP = 0.2F;
    public static final float CURL_STEP = 0.04F;

    /** Its straightness next tick, from this tick's and how fast it moved ({@link #CURL_UNDER}). */
    public static float straightToward(float straight, double speed, boolean airborne) {
        float target = airborne ? 1.0F : (float) Math.max(0.0, Math.min(1.0, (speed - CURL_UNDER) / (STRAIGHT_AT - CURL_UNDER)));
        return straight + Math.max(-CURL_STEP, Math.min(STRAIGHTEN_STEP, target - straight));
    }

    /**
     * Its drawing's states, eased (0.98.11, the owner: "Really dig into the dread fish animation. It seems to be a conflict
     * of idle animation states and maybe a cool down timer between state switching"). Found: its body's wave was
     * {@code sin(age * rate)}, the rate changing with how straight it was and whether it was in water, so every change
     * jumped the wave's phase by the fish's whole age times the change (an old fish's by tens of radians a frame: the
     * twitching, worst as it changed states); in water or not, and whether its pitch showed, switched at once; and its
     * pitch snapped where its goals set it straight to 0. Now its wave and fins run on phases that only advance, at the
     * rate of the moment; in water or not ({@link #WET_STEP}) and its pitch's weight ({@link #PITCH_WEIGHT_STEP}) ease
     * over a few ticks; and the pitch it's drawn at follows its own at {@link #PITCH_FOLLOW} a tick.
     */
    public static final float WET_STEP = 0.15F;
    public static final float PITCH_WEIGHT_STEP = 0.15F;
    public static final float PITCH_FOLLOW = 0.3F;
    /**
     * Its drawn pitch from its own movement (0.98.11; a review found its server pitch fought over by its swimming move
     * and look controls, a nod whenever a look goal started or stopped): the angle it went, past {@link #PITCH_MIN_SPEED}
     * a tick, at most {@link #PITCH_MAX} degrees, else level.
     */
    public static final double PITCH_MIN_SPEED = 0.05;
    public static final float PITCH_MAX = 45.0F;
    /** Its body's yaw turns toward its heading at most this a tick (degrees), moving or still: vanilla's snapped it on the move. */
    public static final float BODY_TURN = 12.0F;
    /**
     * Its body trailing through its turns, dives and climbs (1.1.0, the owner, of Ice and Fire 2.2's dragons, "more fluid
     * and dynamic looking": "Revisit the dread fish animations"; {@link ChainBend}): its eight segments, the share of a bend
     * each passes on a tick, and the most each bends. Curled at rest it takes only {@link #BEND_AT_REST} of it, or its ring
     * would close on itself.
     */
    public static final int BODY_SEGMENTS = 8;
    public static final float BEND_FOLLOW = 0.5F;
    public static final float BEND_MAX = 15.0F;
    public static final float BEND_AT_REST = 0.3F;
    /** How far it banks into a turn in water: degrees for each degree a tick it turns, the most, and how fast it follows. */
    public static final float BANK_PER_TURN = 2.5F;
    public static final float BANK_MAX = 22.0F;
    public static final float BANK_FOLLOW = 0.2F;

    /** The bank (degrees, over to the right positive) it eases toward, its body turning right {@code turned} degrees a tick. */
    public static float bankToward(float bank, float turned, boolean free) {
        float target = free ? Math.max(-BANK_MAX, Math.min(BANK_MAX, turned * BANK_PER_TURN)) : 0.0F;
        return bank + (target - bank) * BANK_FOLLOW;
    }

    /** How much of its wave the segment {@code i} takes (0 nearest its head): little there, most at the tail, 1 on average. */
    public static float waveShare(int i) {
        return 0.4F + 1.2F * i / (BODY_SEGMENTS - 1);
    }

    /** Turning on its own (seeking water) at most this a tick (degrees). */
    public static final float SEEK_TURN = 15.0F;
    /** Seeking water: given up within a lunge of its prey, taken up again only past {@link #SEEK_AGAIN}, and not for {@link #SEEK_REST} after. */
    public static final double SEEK_AGAIN = 10.0;
    public static final int SEEK_REST = 40;

    /** The pitch (degrees, nose down positive) it's drawn at going {@code dy} down and {@code horizontal} across in a tick. */
    public static float movementPitch(double dy, double horizontal) {
        if (Math.sqrt(dy * dy + horizontal * horizontal) < PITCH_MIN_SPEED) {
            return 0.0F;
        }
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, horizontal));
        return Math.max(-PITCH_MAX, Math.min(PITCH_MAX, pitch));
    }

    /** Its body's wave's rate (radians a tick): {@code wet} 0 on land to 1 in water, {@code straight} 0 curled to 1 straight. */
    public static float waveRate(float wet, float straight) {
        return lerp(wet, 0.2F + 0.25F * straight, 0.15F + 0.2F * straight);
    }

    /** Its body's wave's swing (radians a segment). */
    public static float waveSwing(float wet, float straight) {
        return lerp(wet, 0.1F + 0.14F * straight, 0.06F + 0.1F * straight);
    }

    /** Its fins' rate (radians a tick). */
    public static float finRate(float wet) {
        return lerp(wet, 0.5F, 0.25F);
    }

    /** {@code value} a step of at most {@code step} toward {@code target}. */
    public static float approach(float value, float target, float step) {
        return value + Math.max(-step, Math.min(step, target - value));
    }

    private static float lerp(float t, float from, float to) {
        return from + (to - from) * t;
    }

    /** Its lure's reach next tick: a step toward out (searching) or in. */
    public static float reachToward(float reach, boolean searching) {
        return searching ? Math.min(1.0F, reach + REACH_STEP) : Math.max(0.0F, reach - REACH_STEP);
    }

    /** Its lure's reach next tick: a step toward {@code target}. */
    public static float reachToward(float reach, float target) {
        return approach(reach, target, REACH_STEP);
    }

    /*
     * Its lure at rest (1.0.3, the owner: "Give the dread angler fish ... lamp apendage a little more animation. During idle it
     * should bob in and out slowly. Once extended mostly out, the light then pulsing more rythmically. Then going back to a
     * mostly still or lazy bobbing. Occasionally it should emit its glow pulse ... every 17-38 seconds"). Each fish runs its
     * own cycle, by its seed and the game's clock (so the same on the server and every client): a lazy bob mostly drawn in
     * for IDLE_REST_MIN to + IDLE_REST_SPREAD ticks, IDLE_SWING ticks reaching out, IDLE_OUT_MIN to + IDLE_OUT_SPREAD held
     * mostly out (IDLE_OUT_REACH) with its light pulsing every IDLE_BEAT ticks, IDLE_SWING drawing back in.
     */
    public static final int IDLE_REST_MIN = 160;
    public static final int IDLE_REST_SPREAD = 240;
    public static final int IDLE_SWING = 50;
    public static final int IDLE_OUT_MIN = 100;
    public static final int IDLE_OUT_SPREAD = 100;
    /** The longest a cycle can be. */
    static final int IDLE_CYCLE_MAX = IDLE_REST_MIN + IDLE_REST_SPREAD + 2 * IDLE_SWING + IDLE_OUT_MIN + IDLE_OUT_SPREAD;
    public static final float IDLE_REST_REACH = 0.1F;
    public static final float IDLE_REST_BOB = 0.06F;
    public static final float IDLE_OUT_REACH = 0.85F;
    public static final float IDLE_OUT_BOB = 0.04F;
    public static final int IDLE_BEAT = 30;
    /** Its light at the bottom of a beat; the top is full. */
    public static final float IDLE_BEAT_LOW = 0.45F;
    /** Its glow pulse at rest: Glowing only (asked), every 17-38 s. */
    public static final int IDLE_GLOW_MIN = 340;
    public static final int IDLE_GLOW_SPREAD = 420;

    /**
     * How far out its idle cycle holds it at {@code time} (game ticks, partial too), 0 (at rest) to 1 (held out): a smooth
     * swing out and back between rests. Cycles are {@link #IDLE_CYCLE_MAX} long slots, each of its own lengths by the hash.
     */
    public static float idleOut(int seed, float time) {
        int slot = (int) Math.floor(time / IDLE_CYCLE_MAX);
        float into = time - slot * (float) IDLE_CYCLE_MAX;
        int rest = IDLE_REST_MIN + (int) (hash(seed ^ 0x27d4eb2f, slot) * IDLE_REST_SPREAD);
        int out = IDLE_OUT_MIN + (int) (hash(seed ^ 0x165667b1, slot) * IDLE_OUT_SPREAD);
        if (into < rest) {
            return 0.0F;
        }
        into -= rest;
        if (into < IDLE_SWING) {
            return smooth(into / IDLE_SWING);
        }
        into -= IDLE_SWING;
        if (into < out) {
            return 1.0F;
        }
        into -= out;
        return into < IDLE_SWING ? 1.0F - smooth(into / IDLE_SWING) : 0.0F;
    }

    /** Its lure's reach at rest at {@code time}: a lazy bob mostly in, swinging out to a slower bob mostly out and back. */
    public static float idleReach(int seed, float time) {
        float out = idleOut(seed, time);
        float phase = (seed & 0xFF) / 40.0F;
        float rest = IDLE_REST_REACH + IDLE_REST_BOB * (float) Math.sin(time * 0.05F + phase);
        float held = IDLE_OUT_REACH + IDLE_OUT_BOB * (float) Math.sin(time * 0.035F + phase);
        return Math.max(0.0F, Math.min(1.0F, rest + (held - rest) * out));
    }

    /** Its light held out at rest: a steady beat every {@link #IDLE_BEAT} ticks, {@link #IDLE_BEAT_LOW} to full. */
    public static float beatLevel(float time) {
        float wave = 0.5F + 0.5F * (float) Math.sin(time * Math.PI * 2.0 / IDLE_BEAT);
        return IDLE_BEAT_LOW + (1.0F - IDLE_BEAT_LOW) * wave;
    }

    /** Ticks till its next glow pulse at rest, from a roll in [0, 1): 17 to 38 s. */
    public static int idleGlowTicks(double roll) {
        return IDLE_GLOW_MIN + (int) (roll * IDLE_GLOW_SPREAD);
    }

    private static float smooth(float t) {
        float c = Math.max(0.0F, Math.min(1.0F, t));
        return c * c * (3.0F - 2.0F * c);
    }

    public static boolean lureLit(int seed, int tick) {
        return lureLevel(seed, tick) >= 0.5F;
    }

    /** How bright one step of its lure is: 0 dark, else {@link #DIMMEST_LIT} to 1, by a hash of its seed and the step. */
    static float stepLevel(int seed, int step) {
        if (hash(seed, step) >= LIT_SHARE) {
            return 0.0F;
        }
        return DIMMEST_LIT + (1.0F - DIMMEST_LIT) * (float) hash(seed ^ 0x5bd1e995, step);
    }

    /** Its lure's brightness at {@code time} (ticks, partial too), 0 to 1: the step's, eased in from the last step's. */
    public static float lureLevel(int seed, float time) {
        int step = (int) Math.floor(time / FLICKER_STEP);
        float into = time - step * (float) FLICKER_STEP;
        float from = stepLevel(seed, step - 1);
        float to = stepLevel(seed, step);
        float t = Math.min(1.0F, into / FADE_TICKS);
        float eased = t * t * (3.0F - 2.0F * t);
        return from + (to - from) * eased;
    }

    /** A flare after a pulse, {@code since} ticks ago: full, then easing out over its last half. */
    public static float flareLevel(float since) {
        if (since < 0.0F || since >= FLARE_TICKS) {
            return 0.0F;
        }
        float half = FLARE_TICKS / 2.0F;
        return since <= half ? 1.0F : 1.0F - (since - half) / half;
    }

    /** A pseudo-random [0, 1) from two ints. */
    static double hash(int a, int b) {
        long x = a * 0x9E3779B97F4A7C15L + b * 0xC2B2AE3D27D4EB4FL;
        x ^= x >>> 33;
        x *= 0xFF51AFD7ED558CCDL;
        x ^= x >>> 33;
        x *= 0xC4CEB9FE1A85EC53L;
        x ^= x >>> 33;
        return (x >>> 11) * 0x1.0p-53;
    }

    /** Its light where it'd spawn: the block light, or the sky's, capped at the Dreadlands' sun. */
    public static int light(int block, int sky) {
        return Math.max(block, Math.min(sky, SUN_CAP));
    }

    public static boolean darkEnough(int block, int sky) {
        return light(block, sky) <= MAX_LIGHT;
    }
}

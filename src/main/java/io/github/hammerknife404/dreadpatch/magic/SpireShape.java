package io.github.hammerknife404.dreadpatch.magic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;

/**
 * Game-free: one of the Dreadlands' spires (0.46.0), in blocks round its base centre ({@code dx},
 * {@code dz}) and up from the ground ({@code y}). The owner: "rare tall spires (dreadstone, the ice
 * types, snow, stone)", with the Queen and Syndrigossa's encounter at the summit. Ours:
 * <ul>
 * <li>A rough tower {@link #height} tall, tapering from {@link #baseRadius} to a flat summit of
 * {@link #topRadius} (the encounter's floor), on a foundation sunk {@link #FOUNDATION} into the ground.</li>
 * <li>A ledge winds up the outside, a turn every {@link #LEDGE_PITCH} blocks, cut a block into the
 * spire with {@link #HEADROOM} clear above it, from the ground to the summit's rim.</li>
 * <li>A crown of ice spikes round the summit's rim, open where the ledge arrives.</li>
 * <li>Stone and dreadstone at the foot, dreadstone and its bricks through the middle banded with
 * packed and blue ice, packed ice and snow toward the top. No plain ice (0.47.0): torches by it, the
 * encounter's or a player's, would melt it into water running down the spire.</li>
 * <li>Its top flares out again over its last {@link #FLARE_HEIGHT} blocks (0.53.0, the owner's second drop:
 * "slightly wider to accommodate Syndragossa's size"), its summit {@link #summitRadius} across.</li>
 * <li>Half of them ({@link #SUMMIT_CHEST_CHANCE}) keep a loot chest on the summit, and a third of those a
 * Dread Lich beside it (0.53.0; the owner: "a 50/50 chance for a loot chest, occasionally with a Dread Lich").</li>
 * <li>Half of them ({@link #ENCOUNTER_CHANCE}; the owner: "each with a chance") hold the Queen and
 * Syndrigossa's encounter (0.47.0), marked by a dreadstone dais at the summit's middle and dread
 * torches round it, burning cyan.</li>
 * </ul>
 * Deterministic from its seed, so every chunk of it agrees.
 */
public final class SpireShape {
    public enum Material {
        STONE, DREAD_STONE, DREAD_BRICKS, DREAD_BRICKS_CRACKED, DREAD_BRICKS_CHISELED, DREAD_TILE, DREAD_TORCH, PACKED_ICE, BLUE_ICE, SNOW,
        /** A ruined Rimefrost dragonforge's (0.78.0). */
        FORGE_CORE, FORGE_BRICK, FORGE_INPUT, DRAGON_BONE
    }

    /** How deep its foundation goes under the ground it stands on. */
    /** How deep its stone goes under its foot: 24 since the dunes (0.66.0), 12 before. */
    public static final int FOUNDATION = 24;
    /** The ledge: how far out from the spire's face it reaches, how far it climbs a turn, and the room above it. */
    public static final double LEDGE_WIDTH = 2.6;
    public static final int LEDGE_PITCH = 22;
    public static final int HEADROOM = 3;
    public static final int MIN_HEIGHT = 64;
    public static final int MAX_HEIGHT = 100;
    /** How far its roughness may push its face out. */
    static final double ROUGHNESS = 2.0;
    static final int SPIKES = 8;
    static final int MAX_SPIKE = 6;
    /** How many spires hold the encounter. */
    public static final double ENCOUNTER_CHANCE = 0.5;
    /** The flare at its top: over this many blocks, 3-4 out past its narrowest. */
    public static final int FLARE_HEIGHT = 8;
    /** The most any spire's {@link #reach} can be: a base of 14 ({@link #roll}'s 11 + up to 3), roughened and ledged. */
    public static final int MAX_REACH = 21;
    public static final double SUMMIT_CHEST_CHANCE = 0.5;
    /** Of the spires with a chest, how many have a Dread Lich by it. */
    public static final double LICH_CHANCE = 1.0 / 3.0;
    /**
     * How many spires keep a partly built Rimefrost dragonforge on their summit (0.78.0, the owner: "include partially
     * built rimefrost dragon forge's on some spires as a low chance"; ours: about one in seven).
     */
    public static final double FORGE_CHANCE = 0.15;
    /** How far from the summit's middle the forge's core stands (its cube clear of the dais, torches and chest). */
    static final int FORGE_OFFSET = 5;
    /**
     * Of a ruined forge, how much of each layer still stands (bottom, middle, top); its aperture half the time; its core
     * (the owner: "make it sometimes missing the core") a little over half.
     */
    static final double[] FORGE_KEPT = {0.8, 0.65, 0.35};
    static final double FORGE_INPUT_KEPT = 0.5;
    static final double FORGE_CORE_KEPT = 0.6;
    /**
     * A roost (0.98.8, the owner: "in rare instances, wild stage 3-4 rimefrost dragons can spawn roosting atop a dread
     * spire. These will never include any other spire feature if a dragon roost spawn on a dread spire"): one spire in
     * about 16 of those made since (older ones never: {@link #roll(long, boolean)}), a wild Rimefrost dragon on its summit
     * and nothing else there, no encounter, chest, lich, forge or spiders.
     */
    public static final double ROOST_CHANCE = 0.06;
    /** Its roosting dragon's age: stage 3-4 (Ice and Fire's: 25 days a stage, stage 3 from 50). */
    public static final int ROOST_MIN_DAYS = 50;
    public static final int ROOST_MAX_DAYS = 99;
    /**
     * Iron's ice spiders on it (0.98.8, the owner: "The giant ice spiders can also spawn atop or on the staircase of dread
     * spires"): on {@link #SPIDER_CHANCE} of spires (not a roost), 1-{@link #MAX_SPIDERS}, placed as it's built, each on
     * its summit ({@link #SPIDER_SUMMIT} of them; never an encounter spire's, where she comes) or on its ledge.
     */
    public static final double SPIDER_CHANCE = 0.35;
    public static final int MAX_SPIDERS = 3;
    public static final double SPIDER_SUMMIT = 0.4;

    /** Its dread torches, this far out from the middle along the diagonals. */
    static final int TORCH_OFFSET = 3;

    public final long seed;
    public final int height;
    public final double baseRadius;
    public final double topRadius;
    /** Where the ledge starts, round from +x. */
    final double ledgeStart;
    /** Whether the Queen and Syndrigossa come to its summit. */
    public final boolean encounter;
    /** Whether a Rimefrost dragon roosts on its summit (its only feature then). */
    public final boolean roost;
    /** Its ice spiders' spots, each {dx, y to stand at, dz} from its base. */
    private final int[][] spiders;
    /** A well-mixed seed for its spiders' count and spots. */
    private final long featureRoll;
    /** How far its top flares out past its narrowest. */
    public final double flare;
    /** Its summit's radius: its narrowest plus its flare. */
    public final double summitRadius;
    /** Whether its summit keeps a chest, and a lich by it. */
    public final boolean chest;
    public final boolean lich;
    /** Whether its summit keeps a ruined Rimefrost dragonforge, and where its core stands (from the middle, on the summit's plane). */
    public final boolean forge;
    final int forgeX;
    final int forgeZ;
    private final int[] spikeX;
    private final int[] spikeZ;
    private final int[] spikeLength;

    public SpireShape(long seed, int height, double baseRadius, double topRadius) {
        this(seed, height, baseRadius, topRadius, false);
    }

    /** {@code roosts}: whether it may be a roost (or keep spiders), as spires made since 0.98.8 may. */
    public SpireShape(long seed, int height, double baseRadius, double topRadius, boolean roosts) {
        this.seed = seed;
        this.height = height;
        this.baseRadius = baseRadius;
        this.topRadius = topRadius;
        Random random = new Random(seed ^ 0x5B1BE5L);
        this.ledgeStart = random.nextDouble() * 2.0 * Math.PI;
        // Its roost and spiders by a well-mixed roll of its seed: the spire's seeds come from the world's chunk random, and
        // the hash below ran a roost on 10 of 46 spires placed in the dev world (5.6% on random seeds).
        SplittableRandom features = new SplittableRandom(seed ^ 0x2005_5B1D_E5L);
        double roostRoll = features.nextDouble();
        double spiderRoll = features.nextDouble();
        this.featureRoll = features.nextLong();
        this.roost = roosts && roostRoll < ROOST_CHANCE;
        this.encounter = !this.roost && hash(0, 0, 0, seed ^ 0xE4C0L) < ENCOUNTER_CHANCE;
        this.flare = 3.0 + hash(1, 0, 0, seed ^ 0xF1A5L);
        this.summitRadius = topRadius + this.flare;
        this.chest = !this.roost && hash(2, 0, 0, seed ^ 0xC4E5L) < SUMMIT_CHEST_CHANCE;
        this.lich = this.chest && hash(3, 0, 0, seed ^ 0x1C4L) < LICH_CHANCE;
        // The crown: spikes round the rim, none where the ledge comes up onto it.
        double arrival = this.ledgeAngle(height - 1);
        // Its forge: on whichever of the four sides faces most away from where the ledge arrives.
        this.forge = !this.roost && hash(4, 0, 0, seed ^ 0xF0E6L) < FORGE_CHANCE;
        int side = Math.floorMod((int) Math.round(wrapPositive(arrival + Math.PI) / (Math.PI / 2.0)), 4);
        this.forgeX = side == 0 ? FORGE_OFFSET : side == 2 ? -FORGE_OFFSET : 0;
        this.forgeZ = side == 1 ? FORGE_OFFSET : side == 3 ? -FORGE_OFFSET : 0;
        this.spikeX = new int[SPIKES];
        this.spikeZ = new int[SPIKES];
        this.spikeLength = new int[SPIKES];
        for (int i = 0; i < SPIKES; i++) {
            double angle = 2.0 * Math.PI * (i + 0.5 * random.nextDouble()) / SPIKES;
            double rim = this.summitRadius - 0.5;
            boolean onLedge = Math.abs(wrap(angle - arrival)) < 0.7;
            this.spikeX[i] = (int) Math.round(Math.cos(angle) * rim);
            this.spikeZ[i] = (int) Math.round(Math.sin(angle) * rim);
            this.spikeLength[i] = onLedge ? 0 : 3 + random.nextInt(MAX_SPIKE - 2);
        }
        this.spiders = roosts && !this.roost && spiderRoll < SPIDER_CHANCE ? this.spiderSpots() : new int[0][];
    }

    /** Where its 1-{@link #MAX_SPIDERS} ice spiders stand: on its summit (clear of its dais, chest and forge) or its ledge. */
    private int[][] spiderSpots() {
        SplittableRandom roll = new SplittableRandom(this.featureRoll);
        int count = 1 + roll.nextInt(MAX_SPIDERS);
        List<int[]> spots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            double where = roll.nextDouble();
            double angle = 2.0 * Math.PI * roll.nextDouble();
            double outRoll = roll.nextDouble();
            double upRoll = roll.nextDouble();
            if (!this.encounter && where < SPIDER_SUMMIT) {
                double out = 2.0 + (this.summitRadius - 4.0) * outRoll;
                int dx = (int) Math.round(Math.cos(angle) * out);
                int dz = (int) Math.round(Math.sin(angle) * out);
                boolean byForge = this.forge && Math.abs(dx - this.forgeX) <= 2 && Math.abs(dz - this.forgeZ) <= 2;
                boolean byChest = this.chest && Math.abs(dx) <= 1 && Math.abs(dz) <= 3;
                if (!byForge && !byChest) {
                    spots.add(new int[]{dx, this.height, dz});
                }
                continue;
            }
            // On the ledge: somewhere between a quarter of the way up and near the top, where it runs at that height.
            int y = (int) (this.height * (0.25 + 0.6 * upRoll));
            double run = this.ledgeAngle(y);
            double out = this.radius(y) + 1.0;
            int dx = (int) Math.round(Math.cos(run) * out);
            int dz = (int) Math.round(Math.sin(run) * out);
            int top = this.ledgeTop(dx, dz, y, -2, 2);
            if (top != Integer.MIN_VALUE && this.ledge(dx, top, dz) && !this.ledge(dx, top + 1, dz) && !this.solid(dx, top + 1, dz)) {
                spots.add(new int[]{dx, top + 1, dz});
            }
        }
        return spots.toArray(new int[0][]);
    }

    /** Its ice spiders' spots ({dx, y to stand at, dz} from its base); none on older spires or a roost. */
    public int[][] spiders() {
        return this.spiders;
    }

    /** A spire from a seed: 64–100 tall, 11–14 wide at the base, a summit 6–8 across its radius. As made before 0.98.8. */
    public static SpireShape roll(long seed) {
        return roll(seed, false);
    }

    /** The same, and {@code roosts}: whether it may be a roost or keep spiders (0.98.8: spires made since, as their pieces save). */
    public static SpireShape roll(long seed, boolean roosts) {
        Random random = new Random(seed);
        int height = MIN_HEIGHT + random.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);
        double base = 11.0 + random.nextDouble() * 3.0;
        double top = 6.0 + random.nextDouble() * 2.0;
        return new SpireShape(seed, height, base, top, roosts);
    }

    /** How far from its centre anything of it reaches. */
    public int reach() {
        return (int) Math.ceil(Math.max(this.baseRadius + 1.0, this.summitRadius) + ROUGHNESS + LEDGE_WIDTH) + 1;
    }

    /**
     * Its radius at height {@code y}: concave, wide at the foot, narrowing fast and then slowly, then
     * flaring out again (smoothly) over its last {@link #FLARE_HEIGHT} to its summit.
     */
    public double radius(int y) {
        if (y < 0) {
            return this.baseRadius + 1.0;
        }
        double t = Math.min(1.0, y / (double) this.height);
        double taper = this.topRadius + (this.baseRadius - this.topRadius) * Math.pow(1.0 - t, 1.6);
        double f = Math.max(0.0, Math.min(1.0, (y - (this.height - FLARE_HEIGHT)) / (double) (FLARE_HEIGHT - 1)));
        return taper + this.flare * f * f * (3.0 - 2.0 * f);
    }

    /** Where its summit chest stands (on the summit): beside the dais on an encounter spire, else in the middle. */
    public int[] chestAt() {
        return new int[]{0, this.height, this.encounter ? 2 : 0};
    }

    /** Whether its body stands at this block (its ledge's headroom cut out). */
    public boolean solid(int dx, int y, int dz) {
        if (y < -FOUNDATION || y >= this.height || this.headroom(dx, y, dz)) {
            return false;
        }
        return Math.hypot(dx, dz) <= this.radius(y) + this.rough(dx, y, dz);
    }

    /** Whether its ledge runs here: two blocks thick, its top at the ledge's height for this side of the spire. */
    public boolean ledge(int dx, int y, int dz) {
        if (y < -1 || y >= this.height) {
            return false;
        }
        int top = this.ledgeTop(dx, dz, y, -1, 0);
        return top != Integer.MIN_VALUE && this.onLedgeBand(dx, dz, top);
    }

    /** The open air over its ledge. */
    public boolean headroom(int dx, int y, int dz) {
        if (y < 1 || y > this.height + HEADROOM) {
            return false;
        }
        int top = this.ledgeTop(dx, dz, y, 1, HEADROOM);
        return top != Integer.MIN_VALUE && this.onLedgeBand(dx, dz, top);
    }

    /** Whether one of its crown's ice spikes stands here, over the summit. */
    public boolean spike(int dx, int y, int dz) {
        int above = y - this.height;
        if (above < 0 || above >= MAX_SPIKE) {
            return false;
        }
        for (int i = 0; i < SPIKES; i++) {
            int length = this.spikeLength[i];
            if (above >= length) {
                continue;
            }
            int off = Math.abs(dx - this.spikeX[i]) + Math.abs(dz - this.spikeZ[i]);
            // A cross at its foot, a single column above.
            if (off == 0 || off == 1 && above < length / 2) {
                return true;
            }
        }
        return false;
    }

    /**
     * An encounter spire's summit dressing, standing on the summit, or null: a 3×3 dais of dreadstone
     * tiles round chiseled bricks, and a dread torch on each diagonal.
     */
    public Material summit(int dx, int y, int dz) {
        if (!this.encounter || y != this.height) {
            return null;
        }
        if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
            return dx == 0 && dz == 0 ? Material.DREAD_BRICKS_CHISELED : Material.DREAD_TILE;
        }
        return Math.abs(dx) == TORCH_OFFSET && Math.abs(dz) == TORCH_OFFSET ? Material.DREAD_TORCH : null;
    }

    /**
     * Its ruined forge here, or null (none, or that block's fallen): Ice and Fire's forge shape (as {@link ForgeRules#assembled}
     * wants it) round a core one block over the summit, its aperture on the side facing the summit's middle. The core stands
     * by {@link #FORGE_CORE_KEPT}; each other block by {@link #FORGE_KEPT} for its layer (hashed, so every chunk agrees), the
     * aperture by {@link #FORGE_INPUT_KEPT}.
     */
    public Material forge(int dx, int y, int dz) {
        if (!this.forge) {
            return null;
        }
        int fx = dx - this.forgeX;
        int fy = y - this.height - 1;
        int fz = dz - this.forgeZ;
        if (Math.abs(fx) > 1 || Math.abs(fy) > 1 || Math.abs(fz) > 1) {
            return null;
        }
        double roll = hash(dx, y, dz, this.seed ^ 0xF0E7L);
        if (fx == 0 && fy == 0 && fz == 0) {
            return roll < FORGE_CORE_KEPT ? Material.FORGE_CORE : null;
        }
        // The aperture: the middle layer's side toward the summit's middle.
        if (fy == 0 && fx == -Integer.signum(this.forgeX) && fz == -Integer.signum(this.forgeZ) && (fx == 0) != (fz == 0)) {
            return roll < FORGE_INPUT_KEPT ? Material.FORGE_INPUT : null;
        }
        if (roll >= FORGE_KEPT[fy + 1]) {
            return null;
        }
        return fy != 0 && fx != 0 && fz != 0 ? Material.DRAGON_BONE : Material.FORGE_BRICK;
    }

    /** Whether a spot {@code dx}, {@code dz} from its middle and {@code above} its summit's top block is on its summit. */
    public boolean onSummit(double dx, double above, double dz) {
        return above >= -1.0 && above <= 8.0 && Math.hypot(dx, dz) <= this.summitRadius + 2.0;
    }

    /** What its body is made of here. */
    public Material material(int dx, int y, int dz) {
        double grain = hash(dx, y, dz, this.seed + 3);
        double t = y / (double) this.height;
        if (t > 0.82) {
            return grain < 0.6 ? Material.PACKED_ICE : grain < 0.8 ? Material.SNOW : grain < 0.9 ? Material.BLUE_ICE : Material.DREAD_STONE;
        }
        // Ice strata through the stone, wavering a little round the spire.
        double band = noise(dx * 0.08, y * 0.35, dz * 0.08, this.seed + 4);
        if (y > 4 && band > 0.66) {
            return grain < 0.75 ? Material.PACKED_ICE : Material.BLUE_ICE;
        }
        if (t < 0.15) {
            return grain < 0.45 ? Material.STONE : grain < 0.85 ? Material.DREAD_STONE : Material.DREAD_BRICKS_CRACKED;
        }
        return grain < 0.5 ? Material.DREAD_STONE : grain < 0.78 ? Material.DREAD_BRICKS : grain < 0.9 ? Material.DREAD_BRICKS_CRACKED : Material.STONE;
    }

    /** What a crown spike is made of here. */
    public Material spikeMaterial(int dx, int y, int dz) {
        return hash(dx, y, dz, this.seed + 5) < 0.7 ? Material.PACKED_ICE : Material.BLUE_ICE;
    }

    /** The angle of the ledge's ground plan at height {@code y}. */
    double ledgeAngle(int y) {
        return this.ledgeStart + 2.0 * Math.PI * Math.floorMod(y, LEDGE_PITCH) / LEDGE_PITCH;
    }

    /**
     * The ledge's top on this column's side of the spire with {@code y} between {@code low} and
     * {@code high} above it, or {@link Integer#MIN_VALUE}. On a given side it's at the same height
     * every turn, {@link #LEDGE_PITCH} apart (more than any span asked for, so there's at most one).
     */
    int ledgeTop(int dx, int dz, int y, int low, int high) {
        double turn = wrapPositive(Math.atan2(dz, dx) - this.ledgeStart) / (2.0 * Math.PI);
        int first = Math.min(LEDGE_PITCH - 1, (int) Math.floor(turn * LEDGE_PITCH));
        int k = Math.max(0, -Math.floorDiv(-(y - high - first), LEDGE_PITCH));
        int top = first + k * LEDGE_PITCH;
        int above = y - top;
        return above >= low && above <= high && top <= this.height - 1 ? top : Integer.MIN_VALUE;
    }

    /** Whether a column is in the band the ledge runs along at that height: a block into the face, out to its width. */
    private boolean onLedgeBand(int dx, int dz, int top) {
        double distance = Math.hypot(dx, dz);
        double face = this.radius(top);
        return distance > face - 1.0 && distance <= face + LEDGE_WIDTH;
    }

    /** How far its face is pushed in or out here: rough at the foot, smoother up top. */
    double rough(int dx, int y, int dz) {
        double t = Math.max(0.0, Math.min(1.0, y / (double) this.height));
        double amplitude = 0.5 + (ROUGHNESS - 0.5) * (1.0 - t);
        return amplitude * (noise(dx / 4.5, y / 6.0, dz / 4.5, this.seed + 1) * 2.0 - 1.0);
    }

    private static double wrap(double angle) {
        double a = wrapPositive(angle);
        return a > Math.PI ? a - 2.0 * Math.PI : a;
    }

    private static double wrapPositive(double angle) {
        double a = angle % (2.0 * Math.PI);
        return a < 0 ? a + 2.0 * Math.PI : a;
    }

    /** Smooth 3D value noise in [0, 1). */
    static double noise(double x, double y, double z, long seed) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int z0 = (int) Math.floor(z);
        double fx = smooth(x - x0);
        double fy = smooth(y - y0);
        double fz = smooth(z - z0);
        double c00 = lerp(hash(x0, y0, z0, seed), hash(x0 + 1, y0, z0, seed), fx);
        double c10 = lerp(hash(x0, y0 + 1, z0, seed), hash(x0 + 1, y0 + 1, z0, seed), fx);
        double c01 = lerp(hash(x0, y0, z0 + 1, seed), hash(x0 + 1, y0, z0 + 1, seed), fx);
        double c11 = lerp(hash(x0, y0 + 1, z0 + 1, seed), hash(x0 + 1, y0 + 1, z0 + 1, seed), fx);
        return lerp(lerp(c00, c10, fy), lerp(c01, c11, fy), fz);
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    static double hash(int x, int y, int z, long seed) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return (h >>> 11) * 0x1.0p-53;
    }
}

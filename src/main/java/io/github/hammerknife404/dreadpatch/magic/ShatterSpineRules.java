package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the player's Shatter-Spine (1.0.19, the owner: "a mid range icy grenade"). A core lobbed at
 * {@link #THROW_SPEED} under {@link #GRAVITY} bursts on touching anything, or after {@link #FUSE_TICKS},
 * into {@link #shardsMin}-{@link #shardsMax} shards thrown up and out to rain down round it ({@link #shard}; 1.0.25, the owner:
 * "explode sending the smaller shards up and outward to rain them down in the immediate area - think shrapnel grenade";
 * every way, half into the ground, before). Each shard cuts as the dragons' do
 * ({@link DragonBreath#SHARD_RADIUS} round where it lands), for {@link #shardDamage} before spell power
 * (the owner: "starts at say 3-4 dmg per projectile up to 8-9 at max and scales with spell powers").
 * One throw's shards hit any one victim fully only {@link #FULL_HITS} times, then at {@link #LATER_SHARE}
 * (the owner took the cap: a burst against a mob would otherwise land most of its shards on it).
 * The dragons' Shatter-Spine is untouched: its damage is by stage, uncapped.
 */
public final class ShatterSpineRules {
    public static final int MAX_LEVEL = 5;
    /**
     * Blocks a tick it leaves the hand at: about 24 blocks thrown at 45 degrees (1.0.25, the owner: "should either go further
     * or have a shorter 'fuse'"; 1.0 under 0.05 before, about 17).
     */
    public static final double THROW_SPEED = 1.3;
    public static final double GRAVITY = 0.06;
    /** It bursts by itself after this, having touched nothing: about as a 45-degree throw comes down (40 before 1.0.25). */
    public static final int FUSE_TICKS = 28;
    /** The shards' speed range, blocks a tick: with {@link #SHARD_RISE_MIN}-{@link #SHARD_RISE_MAX}, up 1-2.5 blocks, landing 1-5 out. */
    public static final double SHARD_SPEED_MIN = 0.3;
    public static final double SHARD_SPEED_MAX = 0.45;
    /** How steeply each shard flies up: the sine of its angle over level. */
    public static final double SHARD_RISE_MIN = 0.55;
    public static final double SHARD_RISE_MAX = 0.95;
    public static final int FULL_HITS = 3;
    public static final float LATER_SHARE = 0.25F;

    private ShatterSpineRules() {
    }

    private static int clampLevel(int level) {
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }

    /** A shard's damage before spell power: 3.5 at level 1, 1.25 more a level, 8.5 at level 5. */
    public static float shardDamage(int level) {
        return 3.5F + 1.25F * (clampLevel(level) - 1);
    }

    /** The fewest shards a throw bursts into: 4 at levels 1-2, 5 at 3-4, 6 at 5. */
    public static int shardsMin(int level) {
        return 4 + (clampLevel(level) - 1) / 2;
    }

    /** The most: one more than the fewest. */
    public static int shardsMax(int level) {
        return shardsMin(level) + 1;
    }

    /**
     * A shard's flight from the burst, x, y, z blocks a tick, from three rolls in [0, 1): its way round, how steeply it rises,
     * how fast. Up and out, or down and out off a ceiling ({@code down}).
     */
    public static double[] shard(double around, double rise, double fast, boolean down) {
        double angle = around * Math.PI * 2.0;
        double up = SHARD_RISE_MIN + rise * (SHARD_RISE_MAX - SHARD_RISE_MIN);
        double out = Math.sqrt(1.0 - up * up);
        double speed = SHARD_SPEED_MIN + fast * (SHARD_SPEED_MAX - SHARD_SPEED_MIN);
        return new double[]{Math.cos(angle) * out * speed, (down ? -up : up) * speed, Math.sin(angle) * out * speed};
    }

    /** What the {@code hit}th shard of one throw (counting from 1) does to one victim, of a shard's full {@code damage}. */
    public static float capped(float damage, int hit) {
        return hit <= FULL_HITS ? damage : damage * LATER_SHARE;
    }

    /** The most one throw can do to one victim at a shard's full {@code damage}, every shard of {@code shards} striking it. */
    public static float mostOnOne(float damage, int shards) {
        float total = 0.0F;
        for (int hit = 1; hit <= shards; hit++) {
            total += capped(damage, hit);
        }
        return total;
    }
}

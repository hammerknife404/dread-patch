package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the player's Shatter-Spine (1.0.19, the owner: "a mid range icy grenade"). A core lobbed at
 * {@link #THROW_SPEED} under {@link #GRAVITY} bursts on touching anything, or after {@link #FUSE_TICKS},
 * into {@link #shardsMin}-{@link #shardsMax} shards flung every way. Each shard cuts as the dragons' do
 * ({@link DragonBreath#SHARD_RADIUS} round where it lands), for {@link #shardDamage} before spell power
 * (the owner: "starts at say 3-4 dmg per projectile up to 8-9 at max and scales with spell powers").
 * One throw's shards hit any one victim fully only {@link #FULL_HITS} times, then at {@link #LATER_SHARE}
 * (the owner took the cap: a burst against a mob would otherwise land most of its shards on it).
 * The dragons' Shatter-Spine is untouched: its damage is by stage, uncapped.
 */
public final class ShatterSpineRules {
    public static final int MAX_LEVEL = 5;
    /** Blocks a tick it leaves the hand at: about 20 blocks thrown at 45 degrees, mid range. */
    public static final double THROW_SPEED = 1.0;
    public static final double GRAVITY = 0.05;
    /** It bursts by itself after this, having touched nothing. */
    public static final int FUSE_TICKS = 40;
    /** The shards' speed range, blocks a tick, any way at all: most land within 1-3.5 blocks of the burst. */
    public static final double SHARD_SPEED_MIN = 0.12;
    public static final double SHARD_SPEED_MAX = 0.26;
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

package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the queen's and the boss Syndrigossa's rest out of a fight (1.0.6, the owner: "the queen nor boss only
 * syndragossa do not eat unless idle for at least 10 seconds. If either Dread Queen or Ancient boss syndragossa are out of
 * combat for more than 15 seconds they begin regenerating HP at a rate of 5 per second. It would then end once engaged.").
 * Idle is counted in ticks with no target and nothing hurting her; a fight sets it back to 0.
 */
public final class BossRestRules {
    /** She eats only after this long idle (10 s). */
    public static final int EAT_IDLE_TICKS = 200;
    /** She mends only after this long idle (15 s). */
    public static final int REGEN_IDLE_TICKS = 300;
    /** What she mends each second while resting. */
    public static final float REGEN_PER_SECOND = 5.0F;

    private BossRestRules() {
    }

    public static boolean mayEat(int idleTicks) {
        return idleTicks >= EAT_IDLE_TICKS;
    }

    /** What she mends on the tick she has been idle {@code idleTicks}: {@link #REGEN_PER_SECOND} once a second past 15 s. */
    public static float regen(int idleTicks) {
        return idleTicks > REGEN_IDLE_TICKS && (idleTicks - REGEN_IDLE_TICKS) % 20 == 0 ? REGEN_PER_SECOND : 0.0F;
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the share of a target's max health a Withering Rime-Bolt takes (0.51.0, the owner's
 * second drop): a player's, by its level, from 3% (3% at level 1, a point a level, 7% at 5); the
 * queen's, by difficulty, 5% on Easy and Normal, 8% on Hard. Still capped at 20 ({@link DreadDamage}).
 * Until 0.51.0 a player's was 8% and hers 15%.
 */
public final class RimeBoltRules {
    /**
     * An execute since 1.0.3 (the owner: "Consider changing withing rimebolts percentage of remaining health as bonus damage
     * instead, or invert it as an execute type spell?"; asked, the execute): its bonus is this many times its share, of
     * what the target has lost, not of its max health. So a player's 3-7% is 9-21% of the missing, hers 15% (24% on Hard),
     * a scuttler's 4% 12%: nothing on a fresh target, its old bonus at a third lost, twice it at two thirds.
     */
    public static final float EXECUTE_FACTOR = 3.0F;
    /** How far from where it strikes its splash reaches (1.0.30, the owner's 1.5 blocks), to the nearest point of a box. */
    public static final double SPLASH_RADIUS = 1.5;

    public static final float SPELL_BASE_SHARE = 0.02F;
    public static final float SPELL_SHARE_PER_LEVEL = 0.01F;
    public static final float QUEEN_SHARE = 0.05F;
    public static final float QUEEN_HARD_SHARE = 0.08F;
    /** Vanilla's Hard difficulty id. */
    static final int HARD = 3;

    private RimeBoltRules() {
    }

    /** A player's bolt at {@code level}. */
    public static float spellShare(int level) {
        return SPELL_BASE_SHARE + SPELL_SHARE_PER_LEVEL * Math.max(1, level);
    }

    /**
     * Its bonus damage on a target with {@code health} of {@code maxHealth}: {@link #EXECUTE_FACTOR} times {@code share} of
     * its missing health, at most {@link DreadDamage#CAP}.
     */
    public static float bonus(float share, float maxHealth, float health) {
        return DreadDamage.maxHealthShare(Math.max(0.0F, maxHealth - Math.max(0.0F, health)), share * EXECUTE_FACTOR);
    }

    /** {@code share} as an execute's share of missing health, for a tooltip. */
    public static float missingShare(float share) {
        return share * EXECUTE_FACTOR;
    }

    /**
     * What its shooter heals from a hit (0.99.1, the owner: "Withering Rime-Bolt heals the caster for half of the
     * percentage of heath damage bonus"; 0.99.3, the owner: "Wither rime-bolts initial heal is based on the percentage
     * bonus itself. So the players version has 5% bonus, so the player is healed for 5% of their max hp"; 1.0.4, the owner:
     * "Withering Rime-Bolt's initial heal should heal the caster inversly to how it damages. A reverse execute?"): its
     * execute's share of what the shooter has lost, as its bonus is of what the target has, on a hit that hurts, at most
     * {@link DreadDamage#CAP}. Nothing to a whole shooter, the most to one near death. Until 1.0.4 its share of the shooter's
     * max health.
     */
    public static float heal(float share, float shooterMaxHealth, float shooterHealth) {
        return bonus(share, shooterMaxHealth, shooterHealth);
    }

    /**
     * Her own heal from a hit is capped lower (1.0.5, the owner: "Perhaps a smaller range on the queens upper limit?"):
     * at 20 a bolt every 4 s, the reverse execute kept her up too well once hurt.
     */
    public static final float QUEEN_HEAL_CAP = 10.0F;

    /** {@link #heal}, at most {@link #QUEEN_HEAL_CAP}: the queen's. */
    public static float queenHeal(float share, float maxHealth, float health) {
        return Math.min(QUEEN_HEAL_CAP, heal(share, maxHealth, health));
    }

    /** The queen's bolt on a difficulty (its id: 0 Peaceful to 3 Hard). */
    public static float queenShare(int difficulty) {
        return difficulty >= HARD ? QUEEN_HARD_SHARE : QUEEN_SHARE;
    }
}

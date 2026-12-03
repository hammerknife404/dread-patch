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
     * bonus itself. So the players version has 5% bonus, so the player is healed for 5% of their max hp"): its share of the
     * shooter's own max health, on a hit that hurts, at most {@link DreadDamage#CAP} (as its damage bonus is: her 8% on
     * Hard would heal her 24 a bolt). Its share still, not the execute's (1.0.3): healing 9-21% of max health a hit, on top of
     * the withering's own heal, would be too much.
     */
    public static float heal(float share, float shooterMaxHealth) {
        return DreadDamage.maxHealthShare(shooterMaxHealth, share);
    }

    /** The queen's bolt on a difficulty (its id: 0 Peaceful to 3 Hard). */
    public static float queenShare(int difficulty) {
        return difficulty >= HARD ? QUEEN_HARD_SHARE : QUEEN_SHARE;
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: Create Rimefrost Dragon's numbers. A raised dragon rises with a third (rounded down) of the max health its
 * corpse had (1.0.12, the owner: "The rimefrost Dragon is created with a 3rd of its corpses max health had"); from 0.38.0 until
 * then, half its caster's missing health. At least 1 (it's raised, not dead), at most its own max.
 */
public final class RimefrostRaising {
    public static final float HEALTH_SHARE = 1.0F / 3.0F;
    /** The queen raises one only once she's lost at least this share of her health (0.38.0: she raises it to turn a losing fight). */
    public static final float QUEEN_RAISES_BELOW = 0.75F;

    private RimefrostRaising() {
    }

    public static float risingHealth(float corpseMax, float dragonMax) {
        float health = (float) Math.floor(corpseMax * HEALTH_SHARE);
        return Math.max(1.0F, Math.min(dragonMax, health));
    }
}

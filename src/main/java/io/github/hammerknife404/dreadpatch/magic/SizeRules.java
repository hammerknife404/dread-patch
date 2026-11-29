package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: a dread beast's and scuttler's health and damage with its size (0.99.0, the owner: "Make dread fish, beasts
 * and scuttlers damage and hp scale"). Ice and Fire rolls each a size as it spawns (a beast 0.85-1.35, a scuttler
 * 0.5-1.65) and draws it so, but its health and bite stay its kind's whatever the size. Ours: health times its size
 * ({@link #healthBonus}), damage half as steeply ({@link #damageBonus}): a scuttler of 1.65 has 66 health and bites for
 * about 9, one of 0.5 has 20 and bites for about 5. (The Dread Fish's own health and bite have scaled with it since 0.71.0.)
 */
public final class SizeRules {
    /** How much of its size's difference from 1 its damage takes. */
    public static final double DAMAGE_SHARE = 0.5;
    /** Below this a size was never rolled (it's 0 then: summoned with data, skipping Ice and Fire's roll): left alone. */
    public static final float MIN_ROLLED = 0.1F;

    private SizeRules() {
    }

    /** Its max health's change, as a share of its kind's (an {@code ADD_MULTIPLIED_BASE} modifier): its size less 1. */
    public static double healthBonus(float size) {
        return size - 1.0;
    }

    /** Its attack damage's change, as a share of its kind's: half its size's difference from 1. */
    public static double damageBonus(float size) {
        return (size - 1.0) * DAMAGE_SHARE;
    }
}

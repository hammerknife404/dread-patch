package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: the Dread's shields and banners (0.99.0, the owner: "Dread thralls should sometimes spawn with shields, dread
 * liches too", "Sometimes Dread Knights And Dread Lichs will carry a dread banner on their backs"). Rolled once each, as
 * they first join a world: a shield bearing the Dread Banner in the off hand of one thrall in {@link #THRALL_SHIELD_ONE_IN}
 * and one lich in {@link #LICH_SHIELD_ONE_IN}; the banner itself on the back of one knight in {@link #KNIGHT_BANNER_ONE_IN}
 * and one lich in {@link #LICH_BANNER_ONE_IN}.
 */
public final class DreadGearRules {
    public static final int THRALL_SHIELD_ONE_IN = 6;
    public static final int LICH_SHIELD_ONE_IN = 4;
    public static final int KNIGHT_BANNER_ONE_IN = 8;
    public static final int LICH_BANNER_ONE_IN = 6;

    private DreadGearRules() {
    }

    /** Whether a roll in [0, 1) comes up one in {@code oneIn}. */
    public static boolean comesUp(int oneIn, double roll) {
        return oneIn > 0 && roll * oneIn < 1.0;
    }
}

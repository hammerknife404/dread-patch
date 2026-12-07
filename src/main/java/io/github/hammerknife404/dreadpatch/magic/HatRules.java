package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: Christmas hats (1.0.24, the owner: "For holiday xmas spirit, add a toggle to let some dread mobs spawn
 * wearing christmas themed gear variants, including red or green santa hats. Rimefrost dragons too just keep the scale
 * under control, it can be a little comically small haha"; asked how far, "Hats only"). With the server's
 * {@code christmas_hats} on, {@link #WEAR_PERCENT} in 100 of the Dread wear one, and the queen and Syndrigossa always;
 * red or green. Who wears which is read from each one's UUID, so every client agrees with no data sent, and a mob keeps
 * its hat through saves. A Rimefrost dragon's is {@link #DRAGON_SIZE} across, whatever its size.
 * <p>1.0.25 (the owner, from the dev client): a scuttler's moved onto its abdomen ("maybe put the hats on top of their
 * 'butts'lol?"); a ghoul's smaller and cocked to one side ({@link #GHOUL_SIZE}, {@link #GHOUL_TILT}, {@link #left}: "worn on
 * one side or corner to show that they're always running lol gives em a rushed look").
 */
public final class HatRules {
    public static final int WEAR_PERCENT = 35;
    public static final float DRAGON_SIZE = 0.6F;
    /** A ghoul's hat, of a thrall's (0.56 of its scale), and how far it's cocked over, degrees. */
    public static final float GHOUL_SIZE = 0.42F;
    public static final float GHOUL_TILT = 24.0F;

    private HatRules() {
    }

    /** A UUID's two halves, mixed (SplitMix64's finaliser), so close UUIDs differ. */
    static long mix(long most, long least) {
        long z = most ^ Long.rotateLeft(least, 32) ^ 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    /** Whether the one with this UUID wears a hat; {@code always} for the queen and Syndrigossa. */
    public static boolean wears(long most, long least, boolean always) {
        return always || Math.floorMod(mix(most, least), 100L) < WEAR_PERCENT;
    }

    /** Red, or else green. */
    public static boolean red(long most, long least) {
        return (mix(most, least) >>> 40 & 1L) == 0L;
    }

    /** Which side a ghoul's hat is cocked to: its left, or else its right. */
    public static boolean left(long most, long least) {
        return (mix(most, least) >>> 44 & 1L) == 0L;
    }
}

package io.github.hammerknife404.dreadpatch.magic;

/**
 * A dread ghoul's reach (1.0.32, the owner: "Dread Ghouls feel like their reach is about a half block farther than it
 * should be"). Ice and Fire's ghoul slashes, on its slash animation's ticks 9 and 19, whatever it's after while its
 * feet are within {@link #ICE_AND_FIRE} of the target's ({@code Entity.distanceTo}), no matter how close its claws
 * come. Ours: a slash lands only within {@link #REACH}, measured the same way, so half a block shorter.
 */
public final class GhoulReach {
    /** Ice and Fire's: a ghoul slashes within 4 blocks, feet to feet. */
    public static final double ICE_AND_FIRE = 4.0;
    /** Ours: half a block less. */
    public static final double REACH = 3.5;

    private GhoulReach() {
    }

    /** Whether a ghoul's slash, its feet {@code distance} from its target's, lands. */
    public static boolean lands(double distance) {
        return distance < REACH;
    }
}

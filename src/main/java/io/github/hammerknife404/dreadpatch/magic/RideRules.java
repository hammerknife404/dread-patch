package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: riding the Dread's larger mounts (1.0.23). The owner: "Players can ride large enough scuttlers but only
 * their own tammed ones" (their own: their court's), then "Add riding to large enough dread beasts and dread fish, likely
 * just the rime wyrm alpha type variants", ridden by "Players and the Dread". A player steers (the owner: "Player steers
 * by default - but maybe a short cooldown of 3-5 seconds and the scuttlers ai takes over acting on its own until the
 * player gives directional inputs again. Attacking, item usage, spell casting etc should not swap the scuttlers ai"):
 * {@link #TAKEOVER_TICKS} after their last move key, the mount's own mind has it again.
 * <p>Large enough: a scuttler of {@link JockeyRules#MIN_SIZE} (as the jockeys'), a dread beast of {@link #BEAST_MIN_SIZE}
 * (Ice and Fire's 0.85-1.35: the largest three in ten, 1.44 x 1.08 up), a Dread Fish that's a Rime Wyrm (an alpha).
 * Summon Dread Beast's beasts, small to fit a 1 by 1 hole, now and then rise large (the owner, asked whether some should
 * rise large enough to ride: "keep it random"): each one in {@link #LARGE_BEAST_ONE_IN}, sized
 * {@link #BEAST_MIN_SIZE}-{@link #LARGE_BEAST_MAX}.
 */
public final class RideRules {
    public static final float BEAST_MIN_SIZE = 1.2F;
    public static final float LARGE_BEAST_MAX = 1.35F;
    public static final int LARGE_BEAST_ONE_IN = 4;
    /** Four seconds: the owner's 3-5. */
    public static final int TAKEOVER_TICKS = 80;
    /** A move key held at least this far counts. */
    public static final float DEAD_ZONE = 0.01F;
    /** How far ahead a steered mount is sent each tick. */
    public static final double LEAD = 3.0;

    private RideRules() {
    }

    public static boolean beastCarries(float size) {
        return size >= BEAST_MIN_SIZE;
    }

    /** Whether a player's keys move them: either way, forward or across. */
    public static boolean moving(float strafe, float forward) {
        return Math.abs(strafe) > DEAD_ZONE || Math.abs(forward) > DEAD_ZONE;
    }

    /** Whether the player still steers, their last move key at {@code lastInput} (game time; 0 never). */
    public static boolean steering(long now, long lastInput) {
        return lastInput > 0L && now - lastInput < TAKEOVER_TICKS;
    }

    /**
     * Where a player's keys send their mount, as Minecraft turns a player's own keys by their facing ({@code yaw},
     * {@code pitch} in degrees; {@code strafe} left positive): a unit vector {x, y, z}, level unless {@code swims}
     * (then forward is where they look); null with no keys held.
     */
    public static double[] steer(float yaw, float pitch, float strafe, float forward, boolean swims) {
        if (!moving(strafe, forward)) {
            return null;
        }
        double yawRad = Math.toRadians(yaw), pitchRad = swims ? Math.toRadians(pitch) : 0.0;
        double sin = Math.sin(yawRad), cos = Math.cos(yawRad);
        double flat = Math.cos(pitchRad);
        double x = -sin * flat * forward + cos * strafe;
        double y = -Math.sin(pitchRad) * forward;
        double z = cos * flat * forward + sin * strafe;
        double length = Math.sqrt(x * x + y * y + z * z);
        return length < 1.0E-6 ? null : new double[] {x / length, y / length, z / length};
    }

    /** A summoned beast's size: small ({@code small}), or one in {@link #LARGE_BEAST_ONE_IN} large, by two rolls in 0..1. */
    public static float summonedBeastSize(float small, double chance, double roll) {
        return chance * LARGE_BEAST_ONE_IN < 1.0 ? (float) (BEAST_MIN_SIZE + (LARGE_BEAST_MAX - BEAST_MIN_SIZE) * roll) : small;
    }
}

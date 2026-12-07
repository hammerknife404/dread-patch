package io.github.hammerknife404.dreadpatch.magic;

/**
 * Game-free: dread scuttlers on ceilings (1.0.22, the owner: "Scuttlers can now climb upside down while keeping
 * orientation correct including riders and their upside orientation to match", then "Crawl and drop"). One that
 * comes up against a ceiling (up a wall, as a spider) with {@link #DROP_ROOM} or more of air below it clings: hunting
 * something below, it crawls along it toward it at {@link #SPEED_SHARE} of its speed and lets go over it
 * ({@link #dropsNow}), dropping onto it; hunting nothing, it waits there in ambush for up to {@link #IDLE_TICKS}. It
 * lets go too when the ceiling ends, what it hunts is above it, or after {@link #GIVE_UP_TICKS} hunting; and won't
 * cling again for {@link #RECLING_TICKS}. A rider hangs beneath it, upside down ({@link #hungY}).
 */
public final class CeilingRules {
    /** How near above its top a ceiling has to be. */
    public static final double REACH = 0.3;
    /** Air under it, at the least, to be worth crawling over. */
    public static final double DROP_ROOM = 1.5;
    public static final double SPEED_SHARE = 0.6;
    /** Over it: within this much past its own half-width, across. */
    public static final double DROP_REACH = 1.0;
    /** A push toward what it drops on, blocks a tick. */
    public static final double DROP_PUSH = 0.15;
    public static final int GIVE_UP_TICKS = 600;
    public static final int IDLE_TICKS = 400;
    /** How far it watches below for something to drop on while it waits: across, and down. */
    public static final double WATCH = 12.0;
    public static final int RECLING_TICKS = 60;

    private CeilingRules() {
    }

    /** Whether one {@code width} across, {@code across} from what it hunts (horizontally), is over it. */
    public static boolean dropsNow(double across, double width) {
        return across <= width * 0.5 + DROP_REACH;
    }

    /** Whether something at {@code targetY} is below one clinging at {@code y}: not above its feet. */
    public static boolean below(double targetY, double y) {
        return targetY <= y;
    }

    /**
     * Where a rider sat at {@code riderY}, {@code riderHeight} tall, hangs from a vehicle clinging at {@code vehicleY},
     * {@code vehicleHeight} tall: mirrored about the vehicle's middle, its feet where its head would be.
     */
    public static double hungY(double vehicleY, double vehicleHeight, double riderY, double riderHeight) {
        double middle = vehicleY + vehicleHeight * 0.5;
        return 2.0 * middle - riderY - riderHeight;
    }
}

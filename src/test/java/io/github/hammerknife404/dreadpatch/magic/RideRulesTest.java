package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RideRulesTest {
    @Test
    void onlyLargeBeasts() {
        assertFalse(RideRules.beastCarries(1.19F));
        assertTrue(RideRules.beastCarries(1.2F));
    }

    @Test
    void theMountsMindTakesOverAfterFourSeconds() {
        assertFalse(RideRules.steering(100L, 0L));
        assertTrue(RideRules.steering(100L, 21L));
        assertFalse(RideRules.steering(100L, 20L));
    }

    @Test
    void keysTurnedByFacing() {
        // Facing south (yaw 0): forward is +z; left (strafe +) is +x, as a player's own.
        assertArrayEquals(new double[] {0, 0, 1}, RideRules.steer(0, 0, 0, 1, false), 1.0E-9);
        assertArrayEquals(new double[] {1, 0, 0}, RideRules.steer(0, 0, 1, 0, false), 1.0E-9);
        // Facing west (yaw 90): forward is -x.
        assertArrayEquals(new double[] {-1, 0, 0}, RideRules.steer(90, 0, 0, 1, false), 1.0E-9);
        // Looking down doesn't send a walker down; a swimmer, yes.
        assertArrayEquals(new double[] {0, 0, 1}, RideRules.steer(0, 90, 0, 1, false), 1.0E-9);
        assertArrayEquals(new double[] {0, -1, 0}, RideRules.steer(0, 90, 0, 1, true), 1.0E-9);
        assertNull(RideRules.steer(0, 0, 0, 0, false));
    }

    @Test
    void summonedBeastsMostlySmall() {
        assertEquals(0.75F, RideRules.summonedBeastSize(0.75F, 0.5, 0.0));
        assertEquals(1.2F, RideRules.summonedBeastSize(0.75F, 0.1, 0.0));
        assertEquals(1.35F, RideRules.summonedBeastSize(0.75F, 0.1, 1.0), 1.0E-6F);
    }
}

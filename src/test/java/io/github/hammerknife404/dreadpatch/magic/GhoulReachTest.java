package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GhoulReachTest {
    @Test
    void halfABlockShortOfIceAndFires() {
        assertEquals(0.5, GhoulReach.ICE_AND_FIRE - GhoulReach.REACH, 1e-9);
        assertTrue(GhoulReach.lands(1.0));
        assertTrue(GhoulReach.lands(3.4));
        assertFalse(GhoulReach.lands(3.5));
        assertFalse(GhoulReach.lands(3.9), "Ice and Fire's would have landed");
    }
}

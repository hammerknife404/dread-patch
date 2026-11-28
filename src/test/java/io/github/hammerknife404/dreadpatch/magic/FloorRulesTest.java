package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FloorRulesTest {
    @Test
    void flatWhereTheNoiseIsLow() {
        assertEquals(0, FloorRules.bump(-1.0));
        assertEquals(0, FloorRules.bump(FloorRules.FLAT_BELOW));
        assertEquals(0, FloorRules.bump(FloorRules.FLAT_BELOW + 0.1));
    }

    @Test
    void moundsRiseToTheirMost() {
        assertEquals(FloorRules.MAX_BUMP, FloorRules.bump(1.0));
        int last = 0;
        for (double n = -1.0; n <= 1.0; n += 0.01) {
            int bump = FloorRules.bump(n);
            assertTrue(bump >= last && bump <= FloorRules.MAX_BUMP);
            last = bump;
        }
    }

    @Test
    void theBlendStaysInRange() {
        assertEquals(1.0, FloorRules.blend(1.0, 1.0), 1e-9);
        assertEquals(-1.0, FloorRules.blend(-1.0, -1.0), 1e-9);
    }
}

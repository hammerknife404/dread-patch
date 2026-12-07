package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CeilingRulesTest {
    @Test
    void dropsOnceOverWhatItHunts() {
        // A size-1 scuttler, 1.5 across: within 1.75.
        assertTrue(CeilingRules.dropsNow(1.5, 1.5));
        assertFalse(CeilingRules.dropsNow(2.0, 1.5));
    }

    @Test
    void aRiderHangsMirroredBeneath() {
        // A scuttler 1.3 tall clinging with its feet at 100: its middle at 100.65. A thrall 1.95 tall sat at 101.0
        // (its feet 0.35 above the middle) hangs with its feet 0.35 below it, its head at 98.35.
        assertEquals(98.35, CeilingRules.hungY(100.0, 1.3, 101.0, 1.95), 1.0E-9);
    }

    @Test
    void onlyWhatIsBelow() {
        assertTrue(CeilingRules.below(99.0, 103.0));
        assertFalse(CeilingRules.below(104.0, 103.0));
    }
}

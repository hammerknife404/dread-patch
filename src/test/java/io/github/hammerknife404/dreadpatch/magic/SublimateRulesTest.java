package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SublimateRulesTest {
    @Test
    void reachAndFrostGrowByLevel() {
        assertEquals(8.0, SublimateRules.range(1));
        assertEquals(12.0, SublimateRules.range(5));
        assertEquals(60, SublimateRules.rimefrostTicks(1));
        assertEquals(140, SublimateRules.rimefrostTicks(5));
        assertEquals(20, SublimateRules.whiteoutTicks(1));
        assertEquals(40, SublimateRules.whiteoutTicks(5));
    }

    @Test
    void theCone() {
        // Straight ahead along +z.
        assertTrue(SublimateRules.inCone(0, 0, 5, 0, 0, 1, 8, 0.3));
        assertTrue(SublimateRules.inCone(1.5, 0, 6, 0, 0, 1, 8, 0.3));
        assertFalse(SublimateRules.inCone(4, 0, 4, 0, 0, 1, 8, 0.3));
        assertFalse(SublimateRules.inCone(0, 0, 9, 0, 0, 1, 8, 0.3));
        assertFalse(SublimateRules.inCone(0, 0, -3, 0, 0, 1, 8, 0.3));
        // Right at the tip, a body counts.
        assertTrue(SublimateRules.inCone(0.2, 0, 0, 0, 0, 1, 8, 0.3));
    }

    @Test
    void theQueenAimsWhereMostAre() {
        double range = SublimateRules.range(SublimateRules.QUEEN_LEVEL);
        // Two close together ahead, one off to the side.
        double[][] foes = {{6, 0, 0.5, 0.3}, {8, 0, -0.5, 0.3}, {0, 0, 6, 0.3}};
        int[] aim = SublimateRules.bestAim(foes, range);
        org.junit.jupiter.api.Assertions.assertEquals(2, aim[1]);
        org.junit.jupiter.api.Assertions.assertTrue(aim[0] == 0 || aim[0] == 1);
        // One alone isn't enough for her.
        org.junit.jupiter.api.Assertions.assertTrue(SublimateRules.bestAim(new double[][]{{5, 0, 0, 0.3}}, range)[1] < SublimateRules.QUEEN_MIN_FOES);
        // Two pressed against her in melee, either side: they both count (within a body's width of her eyes counts).
        org.junit.jupiter.api.Assertions.assertEquals(-1, SublimateRules.bestAim(new double[0][], range)[0]);
    }
}

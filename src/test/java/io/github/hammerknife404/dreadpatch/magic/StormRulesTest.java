package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StormRulesTest {
    @Test
    void aStrikesPatchIsADiscRoundIt() {
        Random random = new Random(4);
        for (int i = 0; i < 200; i++) {
            List<int[]> cells = StormRules.patch(random);
            assertTrue(cells.stream().anyMatch(c -> c[0] == 0 && c[1] == 0), "the strike's own block always burns");
            for (int[] c : cells) {
                assertTrue(c[0] * c[0] + c[1] * c[1] <= StormRules.PATCH_RADIUS * StormRules.PATCH_RADIUS, "within its radius");
            }
            // 21 blocks in the disc; most of them.
            assertTrue(cells.size() >= 6 && cells.size() <= 21, "a patch of " + cells.size());
        }
    }

    @Test
    void itsFogIsAWarningNotAWhiteout() {
        assertTrue(StormRules.FOG_FAR > 10.0F, "further than Whiteout Dominion's 10");
        assertTrue(StormRules.FOG_FAR < 48.0F, "but close: heavy fog");
        assertTrue(StormRules.FOG_FAR_SNOW > StormRules.FOG_FAR + 16.0F, "plain snow lighter than thunder");
    }

    @Test
    void powderSnowDriftsTwiceAsOftenInThunder() {
        assertEquals(20, StormRules.driftOneIn(20, false));
        assertEquals(10, StormRules.driftOneIn(20, true));
        assertEquals(1, StormRules.driftOneIn(1, true));
        assertEquals(0, StormRules.driftOneIn(0, true));
        // A drift's disc always has its middle, and stays inside its radius.
        List<int[]> cells = StormRules.drift(new Random(3L));
        assertTrue(cells.stream().anyMatch(c -> c[0] == 0 && c[1] == 0));
        assertTrue(cells.stream().allMatch(c -> c[0] * c[0] + c[1] * c[1] <= StormRules.DRIFT_RADIUS * StormRules.DRIFT_RADIUS));
    }
}

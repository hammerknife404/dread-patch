package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RimefrostRaisingTest {
    @Test
    void itRisesWithAThirdOfItsCorpsesMaxHealthRoundedDown() {
        assertEquals(269.0F, RimefrostRaising.risingHealth(808, 808), "the pack's stage-5 ice dragon at 100 days: 269.33");
        assertEquals(100.0F, RimefrostRaising.risingHealth(300, 300), "a corpse of 300");
        assertEquals(33.0F, RimefrostRaising.risingHealth(100, 100), "33.3, rounded down");
    }

    @Test
    void neverBelowOneNorAboveItsOwnMax() {
        assertEquals(1.0F, RimefrostRaising.risingHealth(2, 2), "a third of 2 rounds to 0");
        assertEquals(50.0F, RimefrostRaising.risingHealth(300, 50), "its own max caps it");
    }
}

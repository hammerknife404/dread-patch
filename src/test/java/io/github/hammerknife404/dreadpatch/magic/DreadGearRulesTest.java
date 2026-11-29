package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DreadGearRulesTest {
    @Test
    void oneInSoMany() {
        int shields = 0;
        for (int i = 0; i < 600; i++) {
            shields += DreadGearRules.comesUp(DreadGearRules.THRALL_SHIELD_ONE_IN, i / 600.0) ? 1 : 0;
        }
        assertEquals(100, shields);
        assertFalse(DreadGearRules.comesUp(0, 0.0), "0: never");
    }
}

package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossRestRulesTest {
    @Test
    void sheEatsAfterTenSecondsIdle() {
        assertFalse(BossRestRules.mayEat(199));
        assertTrue(BossRestRules.mayEat(200));
    }

    @Test
    void sheMendsFivePerSecondAfterFifteen() {
        float mended = 0.0F;
        for (int idle = 0; idle <= 300; idle++) {
            mended += BossRestRules.regen(idle);
        }
        assertEquals(0.0F, mended, 1e-6F);
        // The next 10 s: 50.
        for (int idle = 301; idle <= 500; idle++) {
            mended += BossRestRules.regen(idle);
        }
        assertEquals(50.0F, mended, 1e-6F);
    }
}

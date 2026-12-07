package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JockeyRulesTest {
    @Test
    void onlyLargeScuttlersCarry() {
        assertFalse(JockeyRules.carries(0.5F));
        assertFalse(JockeyRules.carries(0.99F));
        assertTrue(JockeyRules.carries(1.0F));
        // Knights only on the largest (1.0.22).
        assertFalse(JockeyRules.carriesKnight(1.49F));
        assertTrue(JockeyRules.carriesKnight(1.5F));
        assertTrue(JockeyRules.carries(1.65F));
    }

    @Test
    void aFewLargeOnesSpawnRidden() {
        assertTrue(JockeyRules.spawnsRidden(1.2F, 0.01));
        assertFalse(JockeyRules.spawnsRidden(1.2F, 0.5));
        assertFalse(JockeyRules.spawnsRidden(0.8F, 0.0));
    }

    @Test
    void aBiggerOneIsMountedFromFurther() {
        assertTrue(JockeyRules.mountDistance(1.65F) > JockeyRules.mountDistance(1.0F));
    }
}

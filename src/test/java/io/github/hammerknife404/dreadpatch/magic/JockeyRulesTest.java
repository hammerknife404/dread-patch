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
        assertTrue(JockeyRules.carries(1.65F));
    }

    @Test
    void aBiggerOneIsMountedFromFurther() {
        assertTrue(JockeyRules.mountDistance(1.65F) > JockeyRules.mountDistance(1.0F));
    }
}

package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SizeRulesTest {
    @Test
    void healthGoesWithSizeAndDamageHalfAsSteeply() {
        assertEquals(0.0, SizeRules.healthBonus(1.0F), 1e-9);
        // A scuttler of 1.65: 40 * 1.65 = 66 health, 7 * 1.325 ~ 9.3 bite.
        assertEquals(66.0, 40.0 * (1.0 + SizeRules.healthBonus(1.65F)), 1e-4);
        assertEquals(9.275, 7.0 * (1.0 + SizeRules.damageBonus(1.65F)), 1e-4);
        // One of 0.5: 20 health, 5.25 bite.
        assertEquals(20.0, 40.0 * (1.0 + SizeRules.healthBonus(0.5F)), 1e-4);
        assertEquals(5.25, 7.0 * (1.0 + SizeRules.damageBonus(0.5F)), 1e-4);
    }
}

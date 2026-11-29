package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RimeBoltRulesTest {
    @Test
    void aPlayersBoltScalesFromThreePercent() {
        assertEquals(0.03F, RimeBoltRules.spellShare(1), 1e-6F);
        assertEquals(0.05F, RimeBoltRules.spellShare(3), 1e-6F);
        assertEquals(0.07F, RimeBoltRules.spellShare(5), 1e-6F);
    }

    @Test
    void hersByDifficulty() {
        assertEquals(0.05F, RimeBoltRules.queenShare(1), 1e-6F);
        assertEquals(0.05F, RimeBoltRules.queenShare(2), 1e-6F);
        assertEquals(0.08F, RimeBoltRules.queenShare(3), 1e-6F);
    }

    @Test
    void itsShooterHealsHalfTheBonusThatLanded() {
        // 8 flat + 8 bonus (8% of 100), all landed: heals 4.
        org.junit.jupiter.api.Assertions.assertEquals(4.0F, RimeBoltRules.heal(16.0F, 8.0F, 16.0F), 1e-5F);
        // Armour took half: heals 2.
        org.junit.jupiter.api.Assertions.assertEquals(2.0F, RimeBoltRules.heal(8.0F, 8.0F, 16.0F), 1e-5F);
        org.junit.jupiter.api.Assertions.assertEquals(0.0F, RimeBoltRules.heal(0.0F, 8.0F, 16.0F));
        org.junit.jupiter.api.Assertions.assertEquals(0.0F, RimeBoltRules.heal(10.0F, 0.0F, 10.0F));
    }
}

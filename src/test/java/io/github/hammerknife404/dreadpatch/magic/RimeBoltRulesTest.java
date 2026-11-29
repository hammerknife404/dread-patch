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
    void itsShooterHealsItsShareOfTheirOwnHealth() {
        // A player's at level 3 (5%), 20 health: 1.
        org.junit.jupiter.api.Assertions.assertEquals(1.0F, RimeBoltRules.heal(RimeBoltRules.spellShare(3), 20.0F), 1e-5F);
        // Her 8% on Hard of 300 would be 24: capped at 20.
        org.junit.jupiter.api.Assertions.assertEquals(20.0F, RimeBoltRules.heal(RimeBoltRules.QUEEN_HARD_SHARE, 300.0F), 1e-5F);
    }
}

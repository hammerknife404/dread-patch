package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Assertions;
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
    void itsBonusIsAnExecute() {
        // Level 3 (5%): 15% of what's missing. Nothing on a fresh 100-health target, 7.5 at half, 13.5 at a tenth.
        float share = RimeBoltRules.spellShare(3);
        assertEquals(0.0F, RimeBoltRules.bonus(share, 100.0F, 100.0F), 1e-5F);
        assertEquals(7.5F, RimeBoltRules.bonus(share, 100.0F, 50.0F), 1e-5F);
        assertEquals(13.5F, RimeBoltRules.bonus(share, 100.0F, 10.0F), 1e-5F);
        // Its old max-health bonus at a third lost.
        assertEquals(share * 300.0F, RimeBoltRules.bonus(share, 300.0F, 200.0F), 1e-4F);
        // Capped at 20 on a big target.
        assertEquals(20.0F, RimeBoltRules.bonus(share, 1000.0F, 100.0F), 1e-5F);
        assertEquals(0.15F, RimeBoltRules.missingShare(share), 1e-6F);
    }

    @Test
    void itsShooterHealsAReverseExecute() {
        // A player's at level 3 (5%): 15% of what they've lost. Nothing whole, 1.5 at half of 20, 2.4 at 4 of 20.
        float share = RimeBoltRules.spellShare(3);
        Assertions.assertEquals(0.0F, RimeBoltRules.heal(share, 20.0F, 20.0F), 1e-5F);
        Assertions.assertEquals(1.5F, RimeBoltRules.heal(share, 20.0F, 10.0F), 1e-5F);
        Assertions.assertEquals(2.4F, RimeBoltRules.heal(share, 20.0F, 4.0F), 1e-5F);
        // Her 24% on Hard, at 100 of 300, would be 48: capped at 20.
        Assertions.assertEquals(20.0F, RimeBoltRules.heal(RimeBoltRules.QUEEN_HARD_SHARE, 300.0F, 100.0F), 1e-5F);
    }

    @Test
    void hersIsCappedAtTen() {
        // 15% of the 200 she's lost is 30: 10. Of 40 lost, 6.
        Assertions.assertEquals(10.0F, RimeBoltRules.queenHeal(RimeBoltRules.QUEEN_SHARE, 300.0F, 100.0F), 1e-5F);
        Assertions.assertEquals(6.0F, RimeBoltRules.queenHeal(RimeBoltRules.QUEEN_SHARE, 300.0F, 260.0F), 1e-5F);
    }
}

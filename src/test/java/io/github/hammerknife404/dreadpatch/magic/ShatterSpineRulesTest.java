package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShatterSpineRulesTest {
    @Test
    void shardDamageRunsFromThreeAndAHalfToEightAndAHalf() {
        assertEquals(3.5F, ShatterSpineRules.shardDamage(1));
        assertEquals(6.0F, ShatterSpineRules.shardDamage(3));
        assertEquals(8.5F, ShatterSpineRules.shardDamage(5));
        // Out of range levels are held to it.
        assertEquals(3.5F, ShatterSpineRules.shardDamage(0));
        assertEquals(8.5F, ShatterSpineRules.shardDamage(9));
    }

    @Test
    void moreShardsByLevel() {
        assertEquals(4, ShatterSpineRules.shardsMin(1));
        assertEquals(5, ShatterSpineRules.shardsMax(1));
        assertEquals(4, ShatterSpineRules.shardsMin(2));
        assertEquals(5, ShatterSpineRules.shardsMin(3));
        assertEquals(6, ShatterSpineRules.shardsMin(5));
        assertEquals(7, ShatterSpineRules.shardsMax(5));
    }

    @Test
    void oneVictimTakesThreeFullShardsThenAQuarter() {
        assertEquals(8.5F, ShatterSpineRules.capped(8.5F, 1));
        assertEquals(8.5F, ShatterSpineRules.capped(8.5F, 3));
        assertEquals(8.5F * 0.25F, ShatterSpineRules.capped(8.5F, 4));
        // All seven of a level 5 throw on one: 3 full and 4 at a quarter, 34 rather than 59.5.
        assertEquals(34.0F, ShatterSpineRules.mostOnOne(8.5F, 7), 1.0E-4F);
    }
}

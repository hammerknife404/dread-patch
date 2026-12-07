package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void shardsFlyUpAndOutLikeShrapnel() {
        for (double roll : new double[]{0.0, 0.3, 0.7, 0.999}) {
            double[] flight = ShatterSpineRules.shard(roll, roll, roll, false);
            double speed = Math.sqrt(flight[0] * flight[0] + flight[1] * flight[1] + flight[2] * flight[2]);
            assertTrue(speed >= ShatterSpineRules.SHARD_SPEED_MIN - 1.0E-9 && speed <= ShatterSpineRules.SHARD_SPEED_MAX + 1.0E-9);
            // Always rising, and always some way out.
            assertTrue(flight[1] >= ShatterSpineRules.SHARD_RISE_MIN * speed - 1.0E-9);
            assertTrue(Math.hypot(flight[0], flight[2]) > 0.05 * speed);
            // Off a ceiling, the same down.
            assertEquals(-flight[1], ShatterSpineRules.shard(roll, roll, roll, true)[1], 1.0E-12);
        }
    }
}

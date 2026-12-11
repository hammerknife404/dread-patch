package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DreadlandsSpawningTest {
    @Test
    void snowBringsMoreAndAStormMoreAgain() {
        int clear = DreadlandsSpawning.oneIn(DreadlandsSpawning.Weather.CLEAR, DreadlandsSpawning.CLEAR_ONE_IN, DreadlandsSpawning.SNOW_ONE_IN, DreadlandsSpawning.STORM_ONE_IN);
        int snow = DreadlandsSpawning.oneIn(DreadlandsSpawning.Weather.SNOW, DreadlandsSpawning.CLEAR_ONE_IN, DreadlandsSpawning.SNOW_ONE_IN, DreadlandsSpawning.STORM_ONE_IN);
        int storm = DreadlandsSpawning.oneIn(DreadlandsSpawning.Weather.STORM, DreadlandsSpawning.CLEAR_ONE_IN, DreadlandsSpawning.SNOW_ONE_IN, DreadlandsSpawning.STORM_ONE_IN);
        assertTrue(clear > snow && snow > storm, "rarer in clear weather, commonest in a storm");
        assertTrue(snow - storm < clear - snow, "a storm only a little more than snow");
        Random random = new Random(3);
        int hits = 0;
        for (int i = 0; i < 60000; i++) {
            hits += DreadlandsSpawning.comesUp(snow, random) ? 1 : 0;
        }
        assertEquals(1.0 / snow, hits / 60000.0, 0.01);
    }

    @Test
    void zeroMeansNever() {
        Random random = new Random(1);
        for (int i = 0; i < 1000; i++) {
            assertFalse(DreadlandsSpawning.comesUp(0, random));
        }
    }

    @Test
    void groupsAreSmallAndCapped() {
        Random random = new Random(2);
        for (int i = 0; i < 1000; i++) {
            int size = DreadlandsSpawning.groupSize(0, DreadlandsSpawning.CAP, random);
            assertTrue(size >= 1 && size <= 3);
            assertTrue(DreadlandsSpawning.groupSize(7, 8, random) <= 1);
            assertEquals(0, DreadlandsSpawning.groupSize(8, 8, random));
            int followers = DreadlandsSpawning.patrolFollowers(random);
            assertTrue(followers >= 2 && followers <= 4, "a small patrol");
        }
    }

    @Test
    void phantomsComeMoreOftenNearASpire() {
        assertTrue(DreadlandsSpawning.PHANTOM_NEAR_SPIRE_ONE_IN < DreadlandsSpawning.PHANTOM_ONE_IN);
    }

    @Test
    void strayUndeadAreFewerThanTheDreadAndMostlyCold() {
        assertTrue(DreadlandsSpawning.UNDEAD_ONE_IN > DreadlandsSpawning.CLEAR_ONE_IN, "rarer than the Dread in clear weather");
        assertTrue(DreadlandsSpawning.UNDEAD_CAP < DreadlandsSpawning.CAP);
        int[] counts = new int[DreadlandsSpawning.Undead.values().length];
        int total = 0;
        for (DreadlandsSpawning.Undead kind : DreadlandsSpawning.Undead.values()) {
            total += kind.weight;
        }
        assertEquals(DreadlandsSpawning.UNDEAD_WEIGHT, total);
        for (int roll = 0; roll < DreadlandsSpawning.UNDEAD_WEIGHT; roll++) {
            counts[DreadlandsSpawning.undead(roll).ordinal()]++;
        }
        for (DreadlandsSpawning.Undead kind : DreadlandsSpawning.Undead.values()) {
            assertEquals(kind.weight, counts[kind.ordinal()], kind.name());
        }
        assertEquals(DreadlandsSpawning.Undead.STRAY, DreadlandsSpawning.undead(0), "strays the commonest");
    }

    @Test
    void morePatrolsNearSpires() {
        assertTrue(DreadlandsSpawning.PATROL_NEAR_SPIRE_ONE_IN < DreadlandsSpawning.PATROL_ONE_IN);
        assertTrue(DreadlandsSpawning.patrolSpacing(true) < DreadlandsSpawning.patrolSpacing(false));
    }

    @Test
    void ratesRiseWithDifficultyAndAllSpawnMore() {
        double[] rates = DreadlandsSpawning.DEFAULT_RATES;
        assertTrue(rates[0] > 1.0, "more than before even on Easy");
        assertTrue(rates[0] < rates[1] && rates[1] < rates[2], "Easy, Normal, Hard each a little more");
    }

    @Test
    void aRateMakesAChanceThatManyTimesAsLikely() {
        Random random = new Random(4);
        int hits = 0;
        for (int i = 0; i < 60000; i++) {
            hits += DreadlandsSpawning.comesUp(12, 1.5, random) ? 1 : 0;
        }
        assertEquals(1.5 / 12, hits / 60000.0, 0.01);
        for (int i = 0; i < 1000; i++) {
            assertTrue(DreadlandsSpawning.comesUp(1, 1.25, random), "past certain is certain");
            assertFalse(DreadlandsSpawning.comesUp(0, 1.5, random), "0 is still never");
            assertFalse(DreadlandsSpawning.comesUp(5, 0.0, random), "a rate of 0 is never");
        }
    }

    @Test
    void capsScaleAndRound() {
        assertEquals(12, DreadlandsSpawning.scaledCap(8, 1.5));
        assertEquals(4, DreadlandsSpawning.scaledCap(2, 1.75));
        assertEquals(8, DreadlandsSpawning.scaledCap(8, 1.0));
        assertEquals(1, DreadlandsSpawning.scaledCap(1, 0.2), "never below one");
        assertEquals(0, DreadlandsSpawning.scaledCap(0, 1.5));
        assertEquals(0, DreadlandsSpawning.scaledCap(8, 0.0));
    }
}

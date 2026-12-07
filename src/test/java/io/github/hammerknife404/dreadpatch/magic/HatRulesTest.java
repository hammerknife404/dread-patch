package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HatRulesTest {
    @Test
    void aboutAThirdWearOneAndBothColoursShow() {
        Random random = new Random(7);
        int wearing = 0, red = 0;
        for (int i = 0; i < 10000; i++) {
            long most = random.nextLong(), least = random.nextLong();
            if (HatRules.wears(most, least, false)) {
                wearing++;
            }
            if (HatRules.red(most, least)) {
                red++;
            }
        }
        assertEquals(3500, wearing, 200);
        assertEquals(5000, red, 250);
    }

    @Test
    void theQueenAlways() {
        assertTrue(HatRules.wears(1L, 1L, true));
    }

    @Test
    void theSameOneAlwaysTheSame() {
        assertEquals(HatRules.wears(42L, 99L, false), HatRules.wears(42L, 99L, false));
        assertEquals(HatRules.red(42L, 99L), HatRules.red(42L, 99L));
    }

    @Test
    void ghoulsCockTheirsBothWays() {
        int left = 0;
        for (long i = 0; i < 2000; i++) {
            if (HatRules.left(i * 7919L, i)) {
                left++;
            }
        }
        assertEquals(1000, left, 150);
        assertEquals(HatRules.left(42L, 99L), HatRules.left(42L, 99L));
    }
}

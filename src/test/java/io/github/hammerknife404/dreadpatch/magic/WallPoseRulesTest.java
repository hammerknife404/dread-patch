package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WallPoseRulesTest {
    @Test
    void onlyTallWallsTurnIt() {
        assertFalse(WallPoseRules.tall(1));
        assertFalse(WallPoseRules.tall(3));
        assertTrue(WallPoseRules.tall(4));
    }

    @Test
    void itTurnsOverFourTicks() {
        float turn = 0.0F;
        for (int i = 0; i < 4; i++) {
            turn = WallPoseRules.step(turn, 1.0F);
        }
        assertEquals(1.0F, turn);
        assertEquals(0.75F, WallPoseRules.step(turn, 0.0F));
        assertEquals(1.0F, WallPoseRules.step(1.0F, 1.0F));
    }
}

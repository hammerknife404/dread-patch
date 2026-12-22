package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChainBendTest {
    private static ChainBend fish() {
        return new ChainBend(DreadFishRules.BODY_SEGMENTS, DreadFishRules.BEND_FOLLOW, DreadFishRules.BODY_TURN, DreadFishRules.BEND_MAX);
    }

    private static float sum(ChainBend chain, float partial) {
        float sum = 0.0F;
        for (int i = 0; i < DreadFishRules.BODY_SEGMENTS; i++) {
            sum += chain.at(i, partial);
        }
        return sum;
    }

    @Test
    void theBodyStaysBehindATurnThenTheTailLast() {
        ChainBend chain = fish();
        chain.tick(10.0F);
        assertTrue(chain.at(0, 1.0F) < 0.0F, "bends against the turn");
        assertTrue(Math.abs(chain.at(0, 1.0F)) > Math.abs(chain.at(1, 1.0F)), "nearest the head first");
        for (int i = 0; i < 4; i++) {
            chain.tick(0.0F);
        }
        assertTrue(Math.abs(chain.at(3, 1.0F)) > Math.abs(chain.at(0, 1.0F)), "then on down the body");
    }

    @Test
    void itStraightensOnceTheTurnIsOver() {
        ChainBend chain = fish();
        for (int i = 0; i < 40; i++) {
            chain.tick(DreadFishRules.BODY_TURN);
        }
        for (int i = 0; i < 40; i++) {
            chain.tick(0.0F);
        }
        assertEquals(0.0F, sum(chain, 1.0F), 0.1F);
    }

    /** Circling as tight as it can, its body follows round without closing on its head. */
    @Test
    void theTightestCircleNeverFoldsIt() {
        ChainBend chain = fish();
        for (int i = 0; i < 200; i++) {
            chain.tick(100.0F);
            for (int joint = 0; joint < DreadFishRules.BODY_SEGMENTS; joint++) {
                assertTrue(Math.abs(chain.at(joint, 1.0F)) <= DreadFishRules.BEND_MAX);
            }
        }
        assertTrue(Math.abs(sum(chain, 1.0F)) < 130.0F, "bent " + sum(chain, 1.0F));
    }

    @Test
    void drawnBetweenTicksWithoutAJump() {
        ChainBend chain = fish();
        chain.tick(8.0F);
        float end = sum(chain, 1.0F);
        chain.tick(8.0F);
        assertEquals(end, sum(chain, 0.0F), 1.0E-4F);
    }
}

package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuckRulesTest {
    @Test
    void thrallsCrouchAsAPlayer() {
        assertEquals(1.5F, DuckRules.playerCrouch(1.8F));
        assertEquals(1.2F, DuckRules.playerCrouch(1.2F));
    }

    @Test
    void aKnightOnItsHorseFitsThreeBlocksDucked() {
        // A Dread Horse grown 1.5 times is 2.4 tall; a knight 2.7, its hips 0.85 x 1.5 over its feet, 1.8 crouched.
        float hips = 0.85F * 1.5F;
        float standing = DuckRules.stackTop(2.4F, hips, 2.7F);
        float ducked = DuckRules.stackTop(DuckRules.horseCrouch(2.4F), hips, KnightRules.CROUCH_HEIGHT);
        assertEquals(3.825F, standing, 1.0E-4F);
        assertEquals(2.325F, ducked, 1.0E-4F);
        assertTrue(ducked < 3.0F && standing > 3.0F);
        // As drawn: leaning 45 degrees from the seat, its body above its hips (2.7 - 1.275) stays under 3 too.
        double seat = 1.8;
        assertTrue(seat + DuckRules.leaned(2.7 - hips, DuckRules.RIDER_LEAN_DEGREES) < 3.0);
        // Unridden, the horse alone fits 2 blocks.
        assertTrue(DuckRules.horseCrouch(2.4F) <= 2.0F);
    }

    @Test
    void scuttlersDuckLowAndLayTheirBacksFlat() {
        // The largest (size 1.65, 2.145 tall) ducks to about 1.5.
        assertEquals(1.5015F, DuckRules.scuttlerCrouch(1.3F * 1.65F), 1.0E-4F);
        assertEquals(1.0F, DuckRules.flattened(1.0F, 0.0F), 1.0E-6F);
        assertEquals(0.3F, DuckRules.flattened(1.0F, 1.0F), 1.0E-6F);
        assertEquals(0.65F, DuckRules.flattened(1.0F, 0.5F), 1.0E-6F);
        assertEquals(0.3F, DuckRules.flattened(1.0F, 3.0F), 1.0E-6F);
    }

    @Test
    void headroomUnderTopSlabsAndTrapdoors() {
        // A thrall crouched (1.5) over one block: a top slab (from 0.5) is room, a bottom slab's top half isn't.
        double thrall = DuckRules.headroomNeeded(DuckRules.PLAYER_CROUCH_HEIGHT, 1);
        assertTrue(DuckRules.roomUnder(0.5, thrall));
        assertFalse(DuckRules.roomUnder(0.0, thrall));
        // A knight crouched (1.8): a closed top trapdoor (from 13/16) is room, a top slab isn't.
        double knight = DuckRules.headroomNeeded(KnightRules.CROUCH_HEIGHT, 1);
        assertTrue(DuckRules.roomUnder(0.8125, knight));
        assertFalse(DuckRules.roomUnder(0.5, knight));
    }
}

package io.github.hammerknife404.dreadpatch.magic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FogShellsTest {
    @Test
    void behindEachShellTheFogIsVanillasLinearFogAtItsRadius() {
        int count = 16;
        float near = 4.0F;
        float far = 36.0F;
        float clear = 1.0F;
        for (int i = 0; i < count; i++) {
            clear *= 1.0F - FogShells.alpha(i, count, 1.0F);
            float radius = FogShells.radius(i, count, near, far);
            assertEquals((radius - near) / (far - near), 1.0F - clear, 1.0E-5F);
        }
    }

    @Test
    void theLastShellIsOpaqueAtTheFarPlane() {
        assertEquals(1.0F, FogShells.alpha(11, 12, 1.0F), 1.0E-6F);
        assertEquals(10.0F, FogShells.radius(11, 12, 0.0F, 10.0F), 1.0E-5F);
    }

    @Test
    void aCappedFogNeverCoversMoreThanItsCap() {
        int count = 16;
        float clear = 1.0F;
        for (int i = 0; i < count; i++) {
            clear *= 1.0F - FogShells.alpha(i, count, 0.7F);
            assertEquals(0.7F * (i + 1) / count, 1.0F - clear, 1.0E-5F);
        }
    }
}

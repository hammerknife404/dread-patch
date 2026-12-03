package io.github.hammerknife404.dreadpatch.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Whether something is completely inside (1.0.7, the owner: "implement being completely inside counts for clearng whiteout"):
 * no open sky over its eyes, nor over the block beside them on any side, so the edge of a roof or an overhang doesn't count.
 */
public final class Shelter {
    private Shelter() {
    }

    public static boolean inside(LivingEntity entity) {
        Level level = entity.level();
        BlockPos eye = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
        if (level.canSeeSky(eye)) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.canSeeSky(eye.relative(side))) {
                return false;
            }
        }
        return true;
    }
}

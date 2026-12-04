package io.github.hammerknife404.dreadpatch.entity;

import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.KnightRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Ducking like a player into a low passage, and the pathing of the walking Dread. Dread knights since 0.75.0
 * ({@link DreadKnights}); the queen since 1.0.8 (the owner: "Allow the queen to duck like dread knights"), a quarter
 * larger than a player and so too tall for a 2-block passage. Crouched, each stands {@link KnightRules#CROUCH_HEIGHT}
 * tall at most, and its navigation ({@link DreadNavigation}) plans for that height.
 * <p>The navigation also reads a closed fence gate as a way through (1.0.8, the owner: "fence gates can be opened or
 * broken") while the mob may break doors, as vanilla reads a wooden door for a zombie; {@link DreadDoors} breaks it.
 */
public final class Ducking {
    private Ducking() {
    }

    /** Its standing box's height, whatever its pose. */
    static float standingHeight(Mob mob) {
        return mob.getType().getDimensions().scale(mob.getScale()).height();
    }

    /** Its box crouched: no taller than {@link KnightRules#CROUCH_HEIGHT}, its eyes as a standing mob's. */
    public static EntityDimensions crouched(EntityDimensions standing) {
        float height = KnightRules.crouchedHeight(standing.height());
        return EntityDimensions.scalable(standing.width(), height).withEyeHeight(height * KnightRules.CROUCH_EYES);
    }

    /** Whether the part of its standing box above its crouched height, set at {@code at}, would be in a block. */
    static boolean lowCeiling(Mob mob, Vec3 at) {
        float standing = standingHeight(mob);
        float crouched = KnightRules.crouchedHeight(standing);
        double half = mob.getBbWidth() / 2.0;
        AABB upper = new AABB(at.x - half, at.y + crouched, at.z - half, at.x + half, at.y + standing, at.z + half);
        return mob.level().getBlockCollisions(mob, upper).iterator().hasNext();
    }

    /** Where it's about to be: its path's next node, else a little along its motion. */
    static Vec3 ahead(Mob mob) {
        Path path = mob.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            Node next = path.getNextNode();
            return new Vec3(next.x + 0.5, next.y, next.z + 0.5);
        }
        Vec3 motion = mob.getDeltaMovement().multiply(1.0, 0.0, 1.0);
        return motion.lengthSqr() < 1e-6 ? mob.position() : mob.position().add(motion.normalize().scale(0.6));
    }

    /** A server tick: crouched while its standing box, here or a step ahead, would reach into a block; standing when there's room. */
    static void updatePose(Mob mob) {
        Pose pose = mob.getPose();
        if (pose != Pose.STANDING && pose != Pose.CROUCHING) {
            return;
        }
        boolean low = !mob.isPassenger() && (lowCeiling(mob, mob.position()) || lowCeiling(mob, ahead(mob)));
        if (low && pose != Pose.CROUCHING) {
            mob.setPose(Pose.CROUCHING);
        } else if (!low && pose == Pose.CROUCHING) {
            mob.setPose(Pose.STANDING);
        }
    }

    private static final Field NAVIGATION = ObfuscationReflectionHelper.findField(Mob.class, "navigation");

    /**
     * {@code mob}'s navigation swapped for ours, keeping whether it floats (a goal like vanilla's {@code FloatGoal} sets that
     * on the navigation it was built with).
     */
    static void install(Mob mob, boolean ducks) {
        DreadNavigation navigation = new DreadNavigation(mob, mob.level(), ducks);
        navigation.setCanFloat(mob.getNavigation().canFloat());
        try {
            NAVIGATION.set(mob, navigation);
        } catch (IllegalAccessException e) {
            DreadPatch.LOGGER.warn("Couldn't give {} its navigation", mob.getType(), e);
        }
    }

    static boolean closedGate(BlockState state) {
        return state.getBlock() instanceof FenceGateBlock && !state.getValue(FenceGateBlock.OPEN);
    }

    /**
     * A ground navigation for the walking Dread: through closed fence gates while it may break doors, through iron doors
     * while it may break those (a knight, 0.99.0), and, for one that ducks, planning for its crouched height.
     */
    public static final class DreadNavigation extends GroundPathNavigation {
        private final boolean ducks;

        public DreadNavigation(Mob mob, Level level, boolean ducks) {
            super(mob, level);
            this.ducks = ducks;
        }

        @Override
        protected PathFinder createPathFinder(int maxVisitedNodes) {
            this.nodeEvaluator = new WalkNodeEvaluator() {
                private boolean ironDoors;
                private boolean gates;
                private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

                @Override
                public void prepare(PathNavigationRegion region, Mob mob) {
                    super.prepare(region, mob);
                    if (DreadNavigation.this.ducks) {
                        this.entityHeight = (int) Math.floor(KnightRules.crouchedHeight(standingHeight(mob)) + 1.0F);
                    }
                    this.ironDoors = DreadDoors.mayBreakIron(mob);
                    this.gates = DreadDoors.mayBreakWooden(mob);
                }

                /** A closed fence gate it may break, read as a door it can pass (1.0.8). */
                @Override
                public PathType getPathType(PathfindingContext context, int x, int y, int z) {
                    if (this.gates && closedGate(context.getBlockState(this.at.set(x, y, z)))) {
                        return PathType.WALKABLE_DOOR;
                    }
                    return super.getPathType(context, x, y, z);
                }

                /**
                 * A closed iron door read as a door it can pass, as vanilla reads a wooden one for a zombie (0.99.0, two
                 * reviews of the owner's "They still have issues targetting the villagers i used for testing behind iron
                 * doors"): with only its malus at 0, vanilla's pathfinder still never stepped on past one (from a closed
                 * door's node it sweeps the mob's box from where it stands now, through the panel), so a path to a
                 * villager in a house ended at the bit of wall nearest it, and the knight pushed at the wall, the door
                 * never in its way.
                 */
                @Override
                public Set<PathType> getPathTypeWithinMobBB(PathfindingContext context, int x, int y, int z) {
                    Set<PathType> types = super.getPathTypeWithinMobBB(context, x, y, z);
                    if (this.ironDoors && types.remove(PathType.DOOR_IRON_CLOSED)) {
                        types.add(PathType.WALKABLE_DOOR);
                    }
                    return types;
                }
            };
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }
    }
}

package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadGhoulEntity;
import com.iafenvoy.iceandfire.entity.DreadHorseEntity;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.DuckRules;
import io.github.hammerknife404.dreadpatch.magic.KnightRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityAttachment;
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
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Ducking like a player into a low passage, and the pathing of the walking Dread. Dread knights since 0.75.0
 * ({@link DreadKnights}); the queen since 1.0.8 (the owner: "Allow the queen to duck like dread knights"), a quarter
 * larger than a player and so too tall for a 2-block passage. Crouched, each stands {@link KnightRules#CROUCH_HEIGHT}
 * tall at most, and its navigation ({@link DreadNavigation}) plans for that height.
 * <p>The navigation also reads a closed fence gate as a way through (1.0.8, the owner: "fence gates can be opened or
 * broken") while the mob may break doors, as vanilla reads a wooden door for a zombie; {@link DreadDoors} breaks it.
 * <p>1.0.20 ({@link DuckRules}): dread thralls and ghouls duck too, to a player's 1.5, and Dread Horses to three quarters
 * of their height, ridden or not, and dread scuttlers to seven tenths, their backs laid flatter as drawn; a knight in the saddle ducks with its horse ({@link #updatePose}: a rider takes its
 * Dread Horse's or scuttler's pose), so a ridden horse ducks for the two of them ({@link #tops}). Its navigation plans for a crouched
 * height that isn't a whole number of blocks: a block at head height whose collision starts high enough in its cell (a top
 * slab, a closed top trapdoor) is room ({@link DreadNavigation}).
 */
public final class Ducking {
    private Ducking() {
    }

    /** Thralls', ghouls' and Dread Horses' ducking (1.0.20); the knights' is {@link DreadKnights}', the queen's her own. */
    public static void register(IEventBus gameBus) {
        gameBus.addListener(Ducking::onJoin);
        gameBus.addListener(Ducking::onSize);
        gameBus.addListener(Ducking::onTick);
    }

    private static boolean ducksHere(Entity entity) {
        return entity instanceof DreadThrallEntity || entity instanceof DreadGhoulEntity || entity instanceof DreadHorseEntity
                || entity instanceof DreadScuttlerEntity;
    }

    /** A Dread Horse plans for its ducked height (a thrall's and a ghoul's navigation is {@link DreadDoors}'). */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof DreadHorseEntity horse
                && horse.getNavigation().getClass() == GroundPathNavigation.class) {
            install(horse, true);
        }
    }

    private static void onSize(EntityEvent.Size event) {
        if (!ducksHere(event.getEntity()) || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        EntityDimensions size = event.getNewSize();
        if (size.height() < 0.1F) {
            // A ghoul summoned by command has a size of 0 (its DreadScale): its first box is its type's, but any refresh
            // (ducking's, standing's) sized it to nothing, and it fell through the floor. Its type's size, then.
            size = mob.getType().getDimensions().scale(mob.getScale());
            event.setNewSize(size);
        }
        if (event.getPose() == Pose.CROUCHING) {
            float height = mob instanceof DreadHorseEntity ? DuckRules.horseCrouch(size.height())
                    : mob instanceof DreadScuttlerEntity ? DuckRules.scuttlerCrouch(size.height()) : DuckRules.playerCrouch(size.height());
            event.setNewSize(crouched(size, height));
        }
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (ducksHere(event.getEntity()) && event.getEntity() instanceof Mob mob && !mob.level().isClientSide && mob.isAlive()) {
            updatePose(mob);
        }
    }

    /** Its standing box's height, whatever its pose. */
    public static float standingHeight(Mob mob) {
        // As Minecraft sizes it standing: its type's, by its age scale (Ice and Fire's ghouls' and scuttlers' own sizes),
        // then its scale. A ghoul summoned by command has a size of 0 (its DreadScale) yet a full box: then its type's.
        float height = mob.getDimensions(Pose.STANDING).height();
        return height > 0.1F ? height : mob.getType().getDimensions().scale(mob.getScale()).height();
    }

    /** Its box crouched: no taller than {@link KnightRules#CROUCH_HEIGHT}, its eyes as a standing mob's. */
    public static EntityDimensions crouched(EntityDimensions standing) {
        return crouched(standing, KnightRules.crouchedHeight(standing.height()));
    }

    /** Its box crouched to {@code height}, its eyes as a standing mob's, the rest of its attachments kept where they stand. */
    static EntityDimensions crouched(EntityDimensions standing, float height) {
        // Its attachments kept (a rider's seat on its scuttler, ScuttlerJockeys'), whichever size listener runs first.
        return new EntityDimensions(standing.width(), height, height * KnightRules.CROUCH_EYES, standing.attachments(), standing.fixed());
    }

    /** The ones that duck (1.0.20 adds the thralls, ghouls and Dread Horses to the knights and the queen). */
    public static boolean ducks(Entity entity) {
        return entity instanceof DreadKnightEntity || entity instanceof DreadQueen || entity instanceof DreadThrallEntity
                || entity instanceof DreadGhoulEntity || entity instanceof DreadHorseEntity || entity instanceof DreadScuttlerEntity;
    }

    /** What a rider ducks with: a Dread Horse or a dread scuttler, whose rider takes its pose. */
    static boolean carriesDucking(Entity vehicle) {
        return vehicle instanceof DreadHorseEntity || vehicle instanceof DreadScuttlerEntity;
    }

    /** How tall it stands crouched. */
    static float crouchedHeight(Mob mob) {
        float standing = standingHeight(mob);
        if (mob instanceof DreadThrallEntity || mob instanceof DreadGhoulEntity) {
            return DuckRules.playerCrouch(standing);
        }
        if (mob instanceof DreadHorseEntity) {
            return DuckRules.horseCrouch(standing);
        }
        if (mob instanceof DreadScuttlerEntity) {
            return DuckRules.scuttlerCrouch(standing);
        }
        return KnightRules.crouchedHeight(standing);
    }

    /** Its rider, if one that ducks with it: a mob of those that duck. A player (or anything else) in the saddle stops it ducking. */
    static Mob duckingRider(Mob mob) {
        return mob.getFirstPassenger() instanceof Mob rider && ducks(rider) ? rider : null;
    }

    /**
     * How high it reaches crouched and standing, {crouched, standing}, over its feet: its own heights, or for a ridden
     * horse, its rider's top too ({@link DuckRules#stackTop}). Null while it doesn't duck: ridden by what doesn't.
     */
    static float[] tops(Mob mob) {
        float standing = standingHeight(mob);
        float crouched = crouchedHeight(mob);
        if (!mob.isVehicle()) {
            return new float[]{crouched, standing};
        }
        Mob rider = duckingRider(mob);
        if (rider == null) {
            return null;
        }
        float riderHips = riderHips(rider);
        return new float[]{DuckRules.stackTop(crouched, riderHips, crouchedHeight(rider)),
                DuckRules.stackTop(standing, riderHips, standingHeight(rider))};
    }

    /**
     * How much lower a rider sits while its Dread Horse ducks: Minecraft seats a passenger by its vehicle's standing size
     * ({@code getDimensions(pose)}, not the box {@link EntityEvent.Size} gives), so the rider's own vehicle attachment
     * takes the drop ({@link DreadKnights}' size).
     */
    public static float seatDrop(Entity rider, Pose riderPose) {
        if (riderPose == Pose.CROUCHING && rider.getVehicle() instanceof Mob vehicle && carriesDucking(vehicle)) {
            return standingHeight(vehicle) - crouchedHeight(vehicle);
        }
        return 0.0F;
    }

    /** Its hips over its feet, where it sits in a saddle: its vehicle attachment, less any {@link #seatDrop}. */
    public static float riderHips(Entity rider) {
        float attachment = (float) Math.abs(rider.getAttachments().get(EntityAttachment.VEHICLE, 0, rider.getYRot()).y);
        return attachment - seatDrop(rider, rider.getPose());
    }

    /** Whether the part of its standing reach above its crouched one, set at {@code at}, would be in a block. */
    static boolean lowCeiling(Mob mob, Vec3 at, float[] tops) {
        double half = mob.getBbWidth() / 2.0;
        AABB upper = new AABB(at.x - half, at.y + tops[0], at.z - half, at.x + half, at.y + tops[1], at.z + half);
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

    /**
     * A server tick: crouched while its standing box (and its rider's, a ridden horse), here or a step ahead, would reach
     * into a block; standing when there's room. A rider takes its Dread Horse's pose, ducking with it; on anything else it
     * sits up.
     */
    static void updatePose(Mob mob) {
        Pose pose = mob.getPose();
        if (pose != Pose.STANDING && pose != Pose.CROUCHING) {
            return;
        }
        // A scuttler up a wall or on a ceiling (1.0.22, ScuttlerCeilings) keeps its pose: shrinking there let go of it. (Not
        // merely off the ground: one grown into a low ceiling is, and has to duck out of it.)
        if (mob instanceof DreadScuttlerEntity && !mob.isPassenger() && (mob.isNoGravity() || mob.onClimbable() && !mob.onGround())) {
            return;
        }
        boolean low;
        if (mob.isPassenger()) {
            low = mob.getVehicle() != null && carriesDucking(mob.getVehicle()) && mob.getVehicle().getPose() == Pose.CROUCHING;
        } else {
            float[] tops = tops(mob);
            low = tops != null && (lowCeiling(mob, mob.position(), tops) || lowCeiling(mob, ahead(mob), tops));
        }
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
                /** The row its head's in, while one cell's checked ({@link #getPathTypeWithinMobBB}); none otherwise. */
                private int headY = Integer.MIN_VALUE;
                /** How far up its cell a block at head height may start and leave it room; NaN for any. */
                private double headroom = Double.NaN;
                private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

                @Override
                public void prepare(PathNavigationRegion region, Mob mob) {
                    super.prepare(region, mob);
                    this.headY = Integer.MIN_VALUE;
                    this.headroom = Double.NaN;
                    if (DreadNavigation.this.ducks) {
                        float[] tops = tops(mob);
                        if (tops != null) {
                            this.entityHeight = (int) Math.floor(tops[0] + 1.0F);
                            // Not a whole number of blocks: what it needs of the block its head reaches into (1.0.20).
                            this.headroom = DuckRules.headroomNeeded(tops[0], this.entityHeight - 1);
                        }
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
                    PathType type = super.getPathType(context, x, y, z);
                    if (y == this.headY && type == PathType.BLOCKED && this.roomUnder(context, x, y, z)) {
                        // A top slab or a closed top trapdoor over a ducking thrall's head (1.0.20): room crouched.
                        return PathType.OPEN;
                    }
                    return type;
                }

                private boolean roomUnder(PathfindingContext context, int x, int y, int z) {
                    if (Double.isNaN(this.headroom)) {
                        return false;
                    }
                    this.at.set(x, y, z);
                    VoxelShape shape = context.getBlockState(this.at).getCollisionShape(context.level(), this.at);
                    return !shape.isEmpty() && DuckRules.roomUnder(shape.min(Direction.Axis.Y), this.headroom);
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
                    this.headY = Double.isNaN(this.headroom) ? Integer.MIN_VALUE : y + this.entityHeight - 1;
                    Set<PathType> types;
                    try {
                        types = super.getPathTypeWithinMobBB(context, x, y, z);
                    } finally {
                        this.headY = Integer.MIN_VALUE;
                    }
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

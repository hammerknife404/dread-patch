package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.util.IDreadMob;
import io.github.hammerknife404.dreadpatch.magic.CeilingRules;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Dread scuttlers crawling along ceilings and dropping on what they hunt, or waiting there for it (1.0.22,
 * {@link CeilingRules}). One clinging
 * has no gravity (Minecraft's own flag, which reaches its clients, so they draw it upside down: {@code ScuttlerWallPose}),
 * marked {@link #CLINGING} in its persistent data as ours to undo; it's steered from here, its own navigation stopped.
 * A rider hangs beneath it: Minecraft seats a passenger from its own vehicle attachment (after any tick event of the
 * passenger's, so moving it there did nothing, probed), so that's mirrored while its mount clings ({@link #onSize}), its
 * box refreshed as that changes, on both sides ({@link #hang}).
 * <p>Steps (1.0.25, the owner: "Scuttlers should treat vertical or when upside down 1 block tall or less obstacles to be
 * walked over with spider climbing so scuttlers do not fall trying to jump 'up'"): along a ceiling, a lower one ahead or
 * a higher one over it, a block or less, is crawled onto ({@link #stepDown}, {@link #stepUp}), where it let go before (or
 * pressed on into it until it tired); up a wall, a ledge jutting a block or less over it is crawled out round
 * ({@link #ledge}); and one beside a wall it can climb doesn't jump ({@link #onJump}): it climbs. Not one carrying anyone:
 * a rider's mount jumps as a horse does.
 */
public final class ScuttlerCeilings {
    /** It's clinging, by our hand: the game time it began. */
    static final String CLINGING = "dreadpatch:ceiling_since";
    /** When it began hunting up there; 0 while it waits. */
    static final String HUNTING = "dreadpatch:ceiling_hunting";
    /** When it may cling again. */
    static final String NEXT = "dreadpatch:ceiling_next";

    private ScuttlerCeilings() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(ScuttlerCeilings::onTick);
        gameBus.addListener(EventPriority.LOWEST, ScuttlerCeilings::onSize);
        gameBus.addListener(ScuttlerCeilings::onJump);
    }

    /** Whether there's a ceiling within {@link CeilingRules#REACH} above {@code entity}'s top. */
    public static boolean underCeiling(Entity entity) {
        return underCeiling(entity, entity.getBoundingBox());
    }

    /** Whether there's a ceiling within {@link CeilingRules#REACH} above {@code box}. */
    static boolean underCeiling(Entity entity, AABB box) {
        AABB above = new AABB(box.minX + 0.05, box.maxY, box.minZ + 0.05, box.maxX - 0.05, box.maxY + CeilingRules.REACH, box.maxZ - 0.05);
        for (VoxelShape shape : entity.level().getBlockCollisions(entity, above)) {
            if (!shape.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Whether there's at least {@link CeilingRules#DROP_ROOM} of air under {@code entity}. */
    static boolean roomBelow(Entity entity) {
        AABB box = entity.getBoundingBox();
        return entity.level().noBlockCollision(entity, new AABB(box.minX, box.minY - CeilingRules.DROP_ROOM, box.minZ, box.maxX, box.minY, box.maxZ));
    }

    /** Whether {@code scuttler} is on a ceiling: as its clients see it too. */
    public static boolean clinging(Entity scuttler) {
        return scuttler instanceof DreadScuttlerEntity && scuttler.isNoGravity() && !scuttler.onGround() && underCeiling(scuttler);
    }

    /** What it hunts: its own target, or a rider's (a rider steers it). */
    static LivingEntity hunted(DreadScuttlerEntity scuttler) {
        LivingEntity target = scuttler.getTarget();
        if ((target == null || !target.isAlive()) && scuttler.getControllingPassenger() instanceof Mob rider) {
            target = rider.getTarget();
        }
        return target != null && target.isAlive() ? target : null;
    }

    private static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.getVehicle() instanceof DreadScuttlerEntity mount) {
            hang(entity, mount);
            return;
        }
        if (!(entity instanceof DreadScuttlerEntity scuttler) || scuttler.level().isClientSide) {
            return;
        }
        CompoundTag data = scuttler.getPersistentData();
        long now = scuttler.level().getGameTime();
        LivingEntity target = hunted(scuttler);
        // Something above it to go for: it's no use up here.
        boolean above = target != null && !CeilingRules.below(target.getY(), scuttler.getY());
        if (!data.contains(CLINGING)) {
            // A ledge a block deep up a wall is crawled round, not clung under.
            if (!ledge(scuttler) && !above && scuttler.isAlive() && !scuttler.isNoAi() && !scuttler.isNoGravity() && !scuttler.onGround() && !scuttler.isInWater()
                    && !scuttler.isPassenger() && !(scuttler.getFirstPassenger() instanceof Player) && now >= data.getLong(NEXT) && underCeiling(scuttler) && roomBelow(scuttler)) {
                data.putLong(CLINGING, now);
                data.putLong(HUNTING, target != null ? now : 0L);
                scuttler.setNoGravity(true);
                scuttler.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        if (target != null && data.getLong(HUNTING) == 0L) {
            data.putLong(HUNTING, now);
        }
        double dx = target != null ? target.getX() - scuttler.getX() : 0.0, dz = target != null ? target.getZ() - scuttler.getZ() : 0.0;
        double across = Math.sqrt(dx * dx + dz * dz);
        boolean tired = target != null ? now - data.getLong(HUNTING) > CeilingRules.GIVE_UP_TICKS : now - data.getLong(CLINGING) > CeilingRules.IDLE_TICKS;
        if (above || tired || !scuttler.isAlive() || scuttler.isNoAi() || scuttler.isPassenger() || scuttler.isInWater()
                || !underCeiling(scuttler) && !stepUp(scuttler)
                || target != null && CeilingRules.dropsNow(across, scuttler.getBbWidth())) {
            letGo(scuttler, target != null && across > 1.0E-3 ? new Vec3(dx / across, 0.0, dz / across) : Vec3.ZERO);
            return;
        }
        scuttler.getNavigation().stop();
        scuttler.resetFallDistance();
        if (target == null) {
            // In wait, pressed up against it, watching below: Ice and Fire's targeting wants a path, and there's none from here.
            scuttler.setDeltaMovement(0.0, 0.02, 0.0);
            if (scuttler.tickCount % 10 == 0) {
                LivingEntity prey = prey(scuttler);
                if (prey != null) {
                    scuttler.setTarget(prey);
                }
            }
            return;
        }
        // Something hanging down in its way, a block or less: down round it, still upside down. More, and it lets go.
        if (scuttler.horizontalCollision && !stepDown(scuttler, dx / across, dz / across)) {
            letGo(scuttler, new Vec3(dx / across, 0.0, dz / across));
            return;
        }
        // Along the ceiling toward it, pressed up against it, facing the way it goes.
        double speed = scuttler.getAttributeValue(Attributes.MOVEMENT_SPEED) * CeilingRules.SPEED_SHARE;
        scuttler.setDeltaMovement(dx / across * speed, 0.02, dz / across * speed);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        scuttler.setYRot(yaw);
        scuttler.setYBodyRot(yaw);
        scuttler.setYHeadRot(yaw);
    }

    /** The finest step tried, and the most: a block, and a little for a block's edge. */
    private static final double STEP = 0.125;
    private static final double MOST_STEP = 1.07;

    /** Onto a lower ceiling ahead (toward {@code ux}, {@code uz}): forward a little and down as little as clears it. */
    static boolean stepDown(DreadScuttlerEntity scuttler, double ux, double uz) {
        AABB box = scuttler.getBoundingBox();
        double ahead = Math.min(0.4, scuttler.getBbWidth() * 0.3);
        for (double down = STEP; down <= MOST_STEP; down += STEP) {
            AABB to = box.move(ux * ahead, -down, uz * ahead);
            if (scuttler.level().noCollision(scuttler, to) && scuttler.level().noCollision(scuttler, box.move(0.0, -down, 0.0)) && underCeiling(scuttler, to)) {
                scuttler.setPos(scuttler.getX() + ux * ahead, scuttler.getY() - down, scuttler.getZ() + uz * ahead);
                return true;
            }
        }
        return false;
    }

    /**
     * Up onto a higher ceiling over it, as little as reaches it. Whether it's still up there: something in the way of
     * that counts (the edge of the lower one it's leaving, still over a sliver of it).
     */
    static boolean stepUp(DreadScuttlerEntity scuttler) {
        AABB box = scuttler.getBoundingBox();
        for (double up = STEP; up <= MOST_STEP; up += STEP) {
            AABB to = box.move(0.0, up, 0.0);
            if (!scuttler.level().noCollision(scuttler, to)) {
                return true;
            }
            if (underCeiling(scuttler, to)) {
                scuttler.setPos(scuttler.getX(), scuttler.getY() + up, scuttler.getZ());
                return true;
            }
        }
        return false;
    }

    /**
     * Up a wall under a ledge jutting over it, a block or less: out round its edge, to climb its face. Climbing (beside a
     * wall, off the ground) with something within {@link CeilingRules#REACH} over it; it moves once it's stopped there
     * ({@code verticalCollision}, not below). Whether there's such a ledge (so it's not to cling under it).
     */
    static boolean ledge(DreadScuttlerEntity scuttler) {
        if (!scuttler.isAlive() || scuttler.isNoAi() || scuttler.isPassenger() || scuttler.onGround() || !scuttler.isBesideClimbableBlock()
                || scuttler.isInWater()) {
            return false;
        }
        AABB box = scuttler.getBoundingBox();
        if (scuttler.level().noCollision(scuttler, box.move(0.0, CeilingRules.REACH, 0.0))) {
            return false;
        }
        // The wall it's on: the side it touches, the one nearest the way it faces.
        Direction wall = null;
        double best = -2.0;
        Vec3 facing = Vec3.directionFromRotation(0.0F, scuttler.getYRot());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            double toward = side.getStepX() * facing.x + side.getStepZ() * facing.z;
            if (toward > best && !scuttler.level().noCollision(scuttler, box.move(side.getStepX() * 0.1, 0.0, side.getStepZ() * 0.1))) {
                wall = side;
                best = toward;
            }
        }
        if (wall == null) {
            return false;
        }
        double wx = wall.getStepX(), wz = wall.getStepZ();
        for (double out = 0.2; out <= MOST_STEP + 0.15; out += 0.1) {
            AABB to = box.move(-wx * out, 0.0, -wz * out);
            if (!scuttler.level().noCollision(scuttler, to)) {
                return false;
            }
            AABB risen = to.move(0.0, 0.3, 0.0);
            // Clear above, and the ledge's face to hold to.
            if (scuttler.level().noCollision(scuttler, risen) && !scuttler.level().noCollision(scuttler, risen.move(wx * 0.15, 0.0, wz * 0.15))) {
                if (scuttler.verticalCollision && !scuttler.verticalCollisionBelow) {
                    scuttler.setPos(scuttler.getX() - wx * out, scuttler.getY() + 0.1, scuttler.getZ() - wz * out);
                    scuttler.setDeltaMovement(wx * 0.05, 0.2, wz * 0.05);
                    scuttler.resetFallDistance();
                }
                return true;
            }
        }
        return false;
    }

    /** One beside a wall it can climb climbs it rather than jumping (and falling back), but one carrying a rider. */
    private static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof DreadScuttlerEntity scuttler && !scuttler.level().isClientSide && !scuttler.isVehicle()
                && scuttler.isBesideClimbableBlock()) {
            Vec3 motion = scuttler.getDeltaMovement();
            scuttler.setDeltaMovement(motion.x, 0.0, motion.z);
        }
    }

    private static final TargetingConditions PREY = TargetingConditions.forCombat().range(CeilingRules.WATCH);

    /** The nearest it would go for below it, in sight: what a court's may fight, or for a wild one, anything not of the Dread. */
    static LivingEntity prey(DreadScuttlerEntity scuttler) {
        AABB box = scuttler.getBoundingBox();
        AABB watched = new AABB(box.minX - CeilingRules.WATCH, box.minY - CeilingRules.WATCH, box.minZ - CeilingRules.WATCH,
                box.maxX + CeilingRules.WATCH, box.minY, box.maxZ + CeilingRules.WATCH);
        boolean court = SummonedCourt.isMember(scuttler);
        LivingEntity best = null;
        for (LivingEntity found : scuttler.level().getEntitiesOfClass(LivingEntity.class, watched,
                e -> e != scuttler && !(e instanceof IDreadMob) && !(e instanceof ArmorStand) && !e.isPassengerOfSameVehicle(scuttler))) {
            if ((court ? SummonedCourt.mayFight(scuttler, found) : true) && PREY.test(scuttler, found) && scuttler.hasLineOfSight(found)
                    && (best == null || scuttler.distanceToSqr(found) < scuttler.distanceToSqr(best))) {
                best = found;
            }
        }
        return best;
    }

    /** Off the ceiling: gravity back, and a push toward {@code toward}. */
    private static void letGo(DreadScuttlerEntity scuttler, Vec3 toward) {
        CompoundTag data = scuttler.getPersistentData();
        data.remove(CLINGING);
        data.remove(HUNTING);
        data.putLong(NEXT, scuttler.level().getGameTime() + CeilingRules.RECLING_TICKS);
        scuttler.setNoGravity(false);
        scuttler.setDeltaMovement(toward.scale(CeilingRules.DROP_PUSH));
    }

    /** Whether each rider was last sized hanging, on each side (clients are told a scuttler clings by its no-gravity flag). */
    private static final Map<Entity, Boolean> HUNG = Collections.synchronizedMap(new WeakHashMap<>());

    /** A rider's box refreshed when its mount takes to or leaves a ceiling, so {@link #onSize} hangs or seats it. */
    private static void hang(Entity rider, DreadScuttlerEntity mount) {
        boolean hung = clinging(mount);
        Boolean was = HUNG.put(rider, hung);
        if (was == null ? hung : was != hung) {
            rider.refreshDimensions();
        }
        if (hung) {
            rider.resetFallDistance();
        }
    }

    /**
     * A rider of a clinging scuttler seated beneath it, mirrored about its middle ({@link CeilingRules#hungY}): its vehicle
     * attachment lowered by what that takes. Last, after the rider's own seat (a jockey's, a knight's).
     */
    private static void onSize(EntityEvent.Size event) {
        Entity rider = event.getEntity();
        if (!(rider.getVehicle() instanceof DreadScuttlerEntity mount) || !clinging(mount)) {
            return;
        }
        EntityDimensions size = event.getNewSize();
        Vec3 attached = size.attachments().get(EntityAttachment.VEHICLE, 0, 0.0F);
        double seat = mount.getPassengerRidingPosition(rider).y - mount.getY();
        double sat = seat - attached.y;
        double hung = CeilingRules.hungY(0.0, mount.getBbHeight(), sat, size.height());
        event.setNewSize(size.withAttachments(EntityAttachments.builder()
                .attach(EntityAttachment.VEHICLE, (float) attached.x, (float) (attached.y + sat - hung), (float) attached.z)));
    }
}

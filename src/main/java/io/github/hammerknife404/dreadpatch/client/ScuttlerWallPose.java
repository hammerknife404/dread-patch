package io.github.hammerknife404.dreadpatch.client;

import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.hammerknife404.dreadpatch.entity.ScuttlerCeilings;
import io.github.hammerknife404.dreadpatch.magic.WallPoseRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Quaternionf;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A scuttler climbing a wall 4 or more blocks tall ({@link WallPoseRules}) drawn turned up it, belly to the wall and head
 * up, and whatever rides it turned with it about the same point (0.98.21). Off the ground, beside a tall face: a step or a
 * low ledge it climbs leaves it level, so it doesn't flip back and forth. The turn eases over 4 ticks either way.
 * <p>
 * Pushed on {@link RenderLivingEvent.Pre} (lowest priority, as {@link DreadKnightCrouch}) and popped on Post. Turned
 * about the middle of its box, and to face the wall: the renderer then turns it by its own facing, which a climber's
 * target can pull askew.
 */
public final class ScuttlerWallPose {
    /** Each scuttler's turn: the tick it was worked out on, the turn before and now (0 flat, 1 up), the wall's way. */
    private static final class Turn {
        int tick = Integer.MIN_VALUE;
        float before;
        float now;
        Direction wall = Direction.NORTH;
        /** On a ceiling (1.0.22): 0 upright, 1 upside down, before and now. */
        float ceilingBefore;
        float ceilingNow;
    }

    private static final Map<DreadScuttlerEntity, Turn> TURNS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<LivingEntity> PUSHED = Collections.newSetFromMap(new WeakHashMap<>());

    private ScuttlerWallPose() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, ScuttlerWallPose::onPre);
        gameBus.addListener(ScuttlerWallPose::onPost);
        gameBus.addListener(ScuttlerWallPose::onTick);
    }

    /**
     * Its legs going as it climbs (0.98.22, the owner: "their legs do not move when doing so"): a mob's walk animation
     * runs off how far it moves across, so climbing straight up it stood still. Climbing, how far it rose or fell this
     * tick is worked in too, as vanilla works in a step: a second update after vanilla's, for the difference.
     */
    private static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof DreadScuttlerEntity scuttler) || !scuttler.level().isClientSide || !scuttler.onClimbable() || scuttler.onGround()) {
            return;
        }
        double dx = scuttler.getX() - scuttler.xo, dy = scuttler.getY() - scuttler.yo, dz = scuttler.getZ() - scuttler.zo;
        float across = (float) Math.sqrt(dx * dx + dz * dz);
        float all = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (all > across + 1.0E-3F) {
            scuttler.walkAnimation.update(Math.min(all * 4.0F, 1.0F), 0.4F);
        }
    }

    /** Its turn, brought up to this tick. */
    private static Turn turn(DreadScuttlerEntity scuttler) {
        Turn turn = TURNS.computeIfAbsent(scuttler, s -> new Turn());
        if (turn.tick != scuttler.tickCount) {
            boolean ceiling = ScuttlerCeilings.clinging(scuttler);
            Direction wall = !ceiling && scuttler.onClimbable() && !scuttler.onGround() ? tallWall(scuttler) : null;
            if (wall != null) {
                turn.wall = wall;
            }
            float target = wall != null ? 1.0F : 0.0F;
            if (turn.tick == scuttler.tickCount - 1) {
                turn.before = turn.now;
                turn.now = WallPoseRules.step(turn.now, target);
                turn.ceilingBefore = turn.ceilingNow;
                turn.ceilingNow = WallPoseRules.step(turn.ceilingNow, ceiling ? 1.0F : 0.0F);
            } else {
                // Back in sight after a while (or first seen): a step, without easing from where it was.
                turn.now = WallPoseRules.step(turn.now, target);
                turn.before = turn.now;
                turn.ceilingNow = WallPoseRules.step(turn.ceilingNow, ceiling ? 1.0F : 0.0F);
                turn.ceilingBefore = turn.ceilingNow;
            }
            turn.tick = scuttler.tickCount;
        }
        return turn;
    }

    /** The way to a face beside it at least {@link WallPoseRules#MIN_WALL} tall, nearest its facing; or none. */
    static Direction tallWall(DreadScuttlerEntity scuttler) {
        Level level = scuttler.level();
        Vec3 mid = scuttler.position().add(0.0, scuttler.getBbHeight() * 0.5, 0.0);
        double reach = scuttler.getBbWidth() * 0.5 + 0.3;
        Direction facing = Direction.fromYRot(scuttler.yBodyRot);
        Direction best = null;
        for (Direction way : Direction.Plane.HORIZONTAL) {
            BlockPos at = BlockPos.containing(mid.x + way.getStepX() * reach, mid.y, mid.z + way.getStepZ() * reach);
            if (!solid(level, at) || height(level, at) < WallPoseRules.MIN_WALL) {
                continue;
            }
            if (best == null || way == facing || best != facing && way != facing.getOpposite() && best == facing.getOpposite()) {
                best = way;
            }
        }
        return best;
    }

    private static boolean solid(Level level, BlockPos at) {
        return !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    /** How tall the face is that {@code at} is part of: solid blocks straight up and down from it. */
    private static int height(Level level, BlockPos at) {
        int height = 1;
        for (int up = 1; up <= WallPoseRules.SCAN && solid(level, at.above(up)); up++) {
            height++;
        }
        for (int down = 1; down <= WallPoseRules.SCAN && solid(level, at.below(down)); down++) {
            height++;
        }
        return height;
    }

    private static Vec3 drawnAt(Entity entity, float partialTick) {
        return new Vec3(Mth.lerp(partialTick, entity.xo, entity.getX()), Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ()));
    }

    private static void onPre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        DreadScuttlerEntity scuttler = entity instanceof DreadScuttlerEntity own ? own
                : entity.getVehicle() instanceof DreadScuttlerEntity mount ? mount : null;
        if (scuttler == null) {
            return;
        }
        Turn turn = turn(scuttler);
        float partialTick = event.getPartialTick();
        float ceiling = Mth.lerp(partialTick, turn.ceilingBefore, turn.ceilingNow);
        if (ceiling > 0.0F) {
            upsideDown(event, entity, scuttler, ceiling);
            return;
        }
        float amount = Mth.lerp(partialTick, turn.before, turn.now);
        if (amount <= 0.0F) {
            return;
        }
        // Its pivot, the middle of the scuttler's box, from where this one is drawn.
        Vec3 pivot = drawnAt(scuttler, partialTick).add(0.0, scuttler.getBbHeight() * 0.5, 0.0).subtract(drawnAt(entity, partialTick));
        float fx = turn.wall.getStepX();
        float fz = turn.wall.getStepZ();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(pivot.x, pivot.y, pivot.z);
        // Head up the wall, back away from it: a turn about (facing x up), (-fz, 0, fx).
        pose.mulPose(new Quaternionf().rotateAxis(amount * Mth.HALF_PI, -fz, 0.0F, fx));
        pose.translate(-pivot.x, -pivot.y, -pivot.z);
        if (entity == scuttler) {
            // Facing the wall: the renderer turns it by 180 - its body's yaw after this.
            float body = Mth.rotLerp(partialTick, scuttler.yBodyRotO, scuttler.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(amount * Mth.wrapDegrees(body - turn.wall.toYRot())));
        }
        PUSHED.add(entity);
    }

    /**
     * On a ceiling (1.0.22): rolled over about the way it faces, so it keeps its heading, about the middle of its box. A
     * rider, already hung beneath it (ScuttlerCeilings), is rolled about its own middle, feet up against its mount.
     */
    private static void upsideDown(RenderLivingEvent.Pre<?, ?> event, LivingEntity entity, DreadScuttlerEntity scuttler, float amount) {
        float body = Mth.rotLerp(event.getPartialTick(), scuttler.yBodyRotO, scuttler.yBodyRot) * Mth.DEG_TO_RAD;
        float height = entity.getBbHeight() * 0.5F;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0F, height, 0.0F);
        pose.mulPose(new Quaternionf().rotateAxis(amount * Mth.PI, -Mth.sin(body), 0.0F, Mth.cos(body)));
        pose.translate(0.0F, -height, 0.0F);
        PUSHED.add(entity);
    }

    private static void onPost(RenderLivingEvent.Post<?, ?> event) {
        if (PUSHED.remove(event.getEntity())) {
            event.getPoseStack().popPose();
        }
    }
}

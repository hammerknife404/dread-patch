package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadBeastEntity;
import com.iafenvoy.iceandfire.entity.DreadKnightEntity;
import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import com.iafenvoy.iceandfire.registry.IafEntities;
import com.iafenvoy.uranus.animation.IAnimatedEntity;
import io.github.hammerknife404.dreadpatch.magic.JockeyRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Dread thralls and liches riding large scuttlers, as skeletons ride spiders (0.98.18, {@link JockeyRules}). One with
 * nothing to fight walks to an unridden scuttler of {@link JockeyRules#MIN_SIZE} or more within {@link JockeyRules#LOOK}
 * and climbs on; the rider steers it then, as a skeleton does its spider (vanilla hands a mob riding a mob its vehicle's
 * navigation). A rider sits with a skeleton's riding offset, which Ice and Fire never gave either of them.
 * <p>Dread knights too, on the largest ({@link JockeyRules#KNIGHT_MIN_SIZE}; 1.0.22, the owner: "Max sized scuttlers can
 * carry dread knights"), a Dread Horse first (theirs is the goal before this one), seated as on a horse.
 * <p>And thralls and liches on large dread beasts and Rime Wyrms (1.0.23, the owner: riding for "large enough dread beasts
 * and dread fish, likely just the rime wyrm alpha type variants", by "Players and the Dread"; {@link PlayerMounts#large}).
 * Never on a player's own court unless it's of the same court.
 */
public final class ScuttlerJockeys {
    private ScuttlerJockeys() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(ScuttlerJockeys::onJoin);
        gameBus.addListener(ScuttlerJockeys::onSize);
        gameBus.addListener(ScuttlerJockeys::onFinalizeSpawn);
        gameBus.addListener(ScuttlerJockeys::onTick);
    }

    /** Scuttlers come naturally, not yet looked at: Ice and Fire rolls a scuttler's size after this event, in its finalizeSpawn. */
    private static final Set<DreadScuttlerEntity> FRESH = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    private static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        MobSpawnType type = event.getSpawnType();
        if (event.getEntity() instanceof DreadScuttlerEntity scuttler && (type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION)) {
            FRESH.add(scuttler);
        }
    }

    /** A dread jockey (0.98.19): on its first tick, a large one that came naturally carries a thrall one time in 20. */
    private static void onTick(EntityTickEvent.Post event) {
        // A rider facing what it fights (0.98.20, as a mounted knight: it's handed its mount's look control).
        if (event.getEntity() instanceof Mob mob && rider(mob) && !(mob instanceof DreadKnightEntity) && !mob.level().isClientSide) {
            DreadKnights.aimFromSaddle(mob);
            return;
        }
        if (!(event.getEntity() instanceof DreadScuttlerEntity scuttler) || !(scuttler.level() instanceof ServerLevel level) || !FRESH.remove(scuttler)) {
            return;
        }
        if (!scuttler.isAlive() || scuttler.isVehicle() || !JockeyRules.spawnsRidden(scuttler.getSize(), scuttler.getRandom().nextDouble())) {
            return;
        }
        DreadThrallEntity thrall = IafEntities.DREAD_THRALL.get().create(level);
        if (thrall == null) {
            return;
        }
        thrall.moveTo(scuttler.getX(), scuttler.getY(), scuttler.getZ(), scuttler.getYRot(), 0.0F);
        EventHooks.finalizeMobSpawn(thrall, level, level.getCurrentDifficultyAt(scuttler.blockPosition()), MobSpawnType.JOCKEY, null);
        // Not rising from the ground, on its mount's back.
        thrall.setAnimation(IAnimatedEntity.NO_ANIMATION);
        if (level.addFreshEntity(thrall)) {
            thrall.startRiding(scuttler, true);
        }
    }

    static boolean rider(Object entity) {
        return entity instanceof DreadThrallEntity || entity instanceof DreadLichEntity || entity instanceof DreadKnightEntity;
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob) || !rider(mob)) {
            return;
        }
        if (mob.goalSelector.getAvailableGoals().stream().noneMatch(wrapped -> wrapped.getGoal() instanceof MountScuttlerGoal)) {
            mob.goalSelector.addGoal(1, new MountScuttlerGoal(mob));
        }
    }

    /** Seated as a skeleton on its spider, not standing on the scuttler's back. The size given is already scaled. */
    private static void onSize(EntityEvent.Size event) {
        // A knight's seat is its own (DreadKnights), as on its horse.
        if (event.getEntity() instanceof Mob mob && rider(mob) && !(mob instanceof DreadKnightEntity)) {
            event.setNewSize(event.getNewSize().withAttachments(EntityAttachments.builder()
                    .attach(EntityAttachment.VEHICLE, 0.0F, -JockeyRules.RIDING_OFFSET * mob.getScale() + Ducking.seatDrop(mob, event.getPose()), 0.0F)));
        }
    }

    /** Whether {@code mount} would take {@code rider} now: a scuttler (a knight only the largest), or a large beast or Rime Wyrm. */
    static boolean free(Mob mount, Mob rider) {
        if (!mount.isAlive() || mount.isVehicle() || mount.isPassenger() || mount.isNoAi() || !sameSide(rider, mount)) {
            return false;
        }
        if (mount instanceof DreadScuttlerEntity scuttler) {
            return rider instanceof DreadKnightEntity ? JockeyRules.carriesKnight(scuttler.getSize()) : JockeyRules.carries(scuttler.getSize());
        }
        return !(rider instanceof DreadKnightEntity) && (mount instanceof DreadBeastEntity || mount instanceof DreadFish) && PlayerMounts.large(mount);
    }

    /** A player's own court carries only its own court. */
    private static boolean sameSide(Mob rider, Mob mount) {
        return !SummonedCourt.playersOwn(mount)
                || SummonedCourt.isMember(rider) && java.util.Objects.equals(SummonedCourt.commanderId(rider), SummonedCourt.commanderId(mount));
    }

    /** Walks to a free scuttler near it and climbs on, while it has nothing to fight. */
    static final class MountScuttlerGoal extends Goal {
        private final Mob mob;
        private Mob scuttler;
        private int scanIn;

        MountScuttlerGoal(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.mob.isPassenger() || this.mob.getTarget() != null || this.mob.isNoAi() || --this.scanIn > 0) {
                return false;
            }
            // Now and then: it's only a look round, not a hunt.
            this.scanIn = 20;
            List<Mob> near = this.mob.level().getEntitiesOfClass(Mob.class,
                    this.mob.getBoundingBox().inflate(JockeyRules.LOOK, 4.0, JockeyRules.LOOK), scuttler -> free(scuttler, this.mob));
            this.scuttler = near.stream().min(Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
            return this.scuttler != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.scuttler != null && !this.mob.isPassenger() && this.mob.getTarget() == null && free(this.scuttler, this.mob)
                    && this.mob.distanceToSqr(this.scuttler) < (JockeyRules.LOOK + 4.0) * (JockeyRules.LOOK + 4.0);
        }

        @Override
        public void start() {
            this.scuttler.getNavigation().stop();
        }

        @Override
        public void stop() {
            this.scuttler = null;
            this.mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.mob.getLookControl().setLookAt(this.scuttler, 30.0F, 30.0F);
            this.mob.getNavigation().moveTo(this.scuttler, 1.1);
            double reach = this.scuttler instanceof DreadScuttlerEntity own ? JockeyRules.mountDistance(own.getSize())
                    : JockeyRules.MOUNT + this.scuttler.getBbWidth() * 0.5;
            if (this.mob.distanceToSqr(this.scuttler) < reach * reach) {
                this.mob.getNavigation().stop();
                this.mob.startRiding(this.scuttler);
            }
        }
    }
}

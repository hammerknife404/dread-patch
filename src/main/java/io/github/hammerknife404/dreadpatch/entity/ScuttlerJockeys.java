package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import com.iafenvoy.iceandfire.entity.DreadThrallEntity;
import io.github.hammerknife404.dreadpatch.magic.JockeyRules;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.EnumSet;
import java.util.List;

/**
 * Dread thralls and liches riding large scuttlers, as skeletons ride spiders (0.98.18, {@link JockeyRules}). One with
 * nothing to fight walks to an unridden scuttler of {@link JockeyRules#MIN_SIZE} or more within {@link JockeyRules#LOOK}
 * and climbs on; the rider steers it then, as a skeleton does its spider (vanilla hands a mob riding a mob its vehicle's
 * navigation). A rider sits with a skeleton's riding offset, which Ice and Fire never gave either of them.
 */
public final class ScuttlerJockeys {
    private ScuttlerJockeys() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(ScuttlerJockeys::onJoin);
        gameBus.addListener(ScuttlerJockeys::onSize);
    }

    static boolean rider(Object entity) {
        return entity instanceof DreadThrallEntity || entity instanceof DreadLichEntity;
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
        if (event.getEntity() instanceof Mob mob && rider(mob)) {
            event.setNewSize(event.getNewSize().withAttachments(EntityAttachments.builder()
                    .attach(EntityAttachment.VEHICLE, 0.0F, -JockeyRules.RIDING_OFFSET * mob.getScale(), 0.0F)));
        }
    }

    /** Whether {@code scuttler} would take a rider now. */
    static boolean free(DreadScuttlerEntity scuttler) {
        return scuttler.isAlive() && !scuttler.isVehicle() && !scuttler.isPassenger() && !scuttler.isNoAi()
                && JockeyRules.carries(scuttler.getSize());
    }

    /** Walks to a free scuttler near it and climbs on, while it has nothing to fight. */
    static final class MountScuttlerGoal extends Goal {
        private final Mob mob;
        private DreadScuttlerEntity scuttler;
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
            List<DreadScuttlerEntity> near = this.mob.level().getEntitiesOfClass(DreadScuttlerEntity.class,
                    this.mob.getBoundingBox().inflate(JockeyRules.LOOK, 4.0, JockeyRules.LOOK), ScuttlerJockeys::free);
            this.scuttler = near.stream().min(java.util.Comparator.comparingDouble(this.mob::distanceToSqr)).orElse(null);
            return this.scuttler != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.scuttler != null && !this.mob.isPassenger() && this.mob.getTarget() == null && free(this.scuttler)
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
            double reach = JockeyRules.mountDistance(this.scuttler.getSize());
            if (this.mob.distanceToSqr(this.scuttler) < reach * reach) {
                this.mob.getNavigation().stop();
                this.mob.startRiding(this.scuttler);
            }
        }
    }
}

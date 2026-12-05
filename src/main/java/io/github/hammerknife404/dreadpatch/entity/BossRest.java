package io.github.hammerknife404.dreadpatch.entity;

import io.github.hammerknife404.dreadpatch.magic.BossRestRules;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The queen's and the boss Syndrigossa's rest ({@link BossRestRules}, 1.0.6): how long she's been out of a fight (no
 * target, nothing hurting her), not saved, so a reload starts the count again. Past 15 s she mends 5 a second until
 * something engages her; past 10 s she may eat.
 */
final class BossRest {
    private int idle;

    /** Each server tick: counts her idle time and mends her once she's rested. */
    void tick(Mob mob) {
        if (mob.getTarget() != null || mob.hurtTime > 0) {
            this.idle = 0;
            return;
        }
        this.idle++;
        float mend = BossRestRules.regen(this.idle);
        if (mend > 0.0F && mob.getHealth() < mob.getMaxHealth()) {
            mob.heal(mend);
        }
    }

    boolean mayEat() {
        return BossRestRules.mayEat(this.idle);
    }

    /** Swaps every goal of {@code type} in {@code selector} for one that runs only while {@code allowed}, at its priority. */
    static void gate(GoalSelector selector, Class<? extends Goal> type, BooleanSupplier allowed) {
        List<WrappedGoal> found = selector.getAvailableGoals().stream().filter(goal -> type.isInstance(goal.getGoal())).toList();
        for (WrappedGoal wrapped : found) {
            selector.removeGoal(wrapped.getGoal());
            selector.addGoal(wrapped.getPriority(), new Gated(wrapped.getGoal(), allowed));
        }
    }

    /** A goal that runs only while its condition holds. */
    static final class Gated extends Goal {
        private final Goal inner;
        private final BooleanSupplier allowed;

        Gated(Goal inner, BooleanSupplier allowed) {
            this.inner = inner;
            this.allowed = allowed;
            this.setFlags(inner.getFlags());
        }

        @Override
        public boolean canUse() {
            return this.allowed.getAsBoolean() && this.inner.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.allowed.getAsBoolean() && this.inner.canContinueToUse();
        }

        @Override
        public boolean isInterruptable() {
            return this.inner.isInterruptable();
        }

        @Override
        public void start() {
            this.inner.start();
        }

        @Override
        public void stop() {
            this.inner.stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return this.inner.requiresUpdateEveryTick();
        }

        @Override
        public void tick() {
            this.inner.tick();
        }
    }
}

package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadGhoulEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A dread ghoul's slash, at a mob's standard melee reach (1.0.32, the owner: "Dread Ghouls feel like their reach is about a
 * half block farther than it should be"; 1.0.33: "align their attack range to the standard range"). Ice and Fire's ghoul
 * hurts its target straight from its {@code aiStep}, on its slash's ticks 9 and 19, whenever its feet are within 4 blocks
 * of the target's, and knocks it back in the same tick. A slash that lands where vanilla's melee wouldn't
 * ({@code Mob.isWithinMeleeAttackRange}: its box widened by about 0.83 touching the target's, as a zombie's) is cancelled,
 * and so is the knockback that follows it. The swing is still drawn; it just misses.
 */
public final class GhoulSlashes {
    /** Server thread only: who a ghoul's slash missed, and on which tick. */
    private static final Map<LivingEntity, Integer> MISSED = new WeakHashMap<>();

    private GhoulSlashes() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(GhoulSlashes::onIncoming);
        gameBus.addListener(GhoulSlashes::onKnockBack);
    }

    private static void onIncoming(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity target = event.getEntity();
        if (source.getEntity() instanceof DreadGhoulEntity ghoul && source.getDirectEntity() == ghoul
                && source.is(DamageTypes.MOB_ATTACK) && !target.level().isClientSide
                && !ghoul.isWithinMeleeAttackRange(target)) {
            event.setCanceled(true);
            MISSED.put(target, target.tickCount);
        }
    }

    private static void onKnockBack(LivingKnockBackEvent event) {
        Integer tick = MISSED.get(event.getEntity());
        if (tick != null && tick == event.getEntity().tickCount) {
            event.setCanceled(true);
        }
    }
}

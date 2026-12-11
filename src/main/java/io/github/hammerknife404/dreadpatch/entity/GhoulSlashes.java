package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadGhoulEntity;
import io.github.hammerknife404.dreadpatch.magic.GhoulReach;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A dread ghoul's slash, half a block shorter ({@link GhoulReach}). Ice and Fire hurts its target straight from the
 * ghoul's {@code aiStep} and knocks it back in the same tick: a slash from past {@link GhoulReach#REACH} is cancelled, and
 * so is the knockback that follows it. The swing is still drawn; it just misses.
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
                && !GhoulReach.lands(ghoul.distanceTo(target))) {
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

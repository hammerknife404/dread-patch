package io.github.hammerknife404.dreadpatch.entity;

import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * An icy aura (1.0.7, the owner: "Dread Queen should have a subtle icy aura while on the ground. Up to 4 blocks of her it
 * applies rimefrost. Apply the rimefrost aura to Syndragossa too just larger."): Rimefrost I on everything it may harm
 * ({@link RimefireCrown#canHarm}) within its reach of her body, renewed each second while they stay, and a few snowflakes
 * drifting over the ground round her.
 */
final class FrostAura {
    /** The queen's reach, on foot; Syndrigossa's, from her body. */
    static final double QUEEN = 4.0;
    static final double DRAGON = 6.0;
    /** Renewed this often, for this long (so it fades a moment after leaving). */
    static final int EVERY = 20;
    static final int TICKS = 40;

    private FrostAura() {
    }

    /** Each server tick, on {@code source}. */
    static void tick(ServerLevel level, LivingEntity source, double reach) {
        if (source.tickCount % 4 == 0) {
            double width = source.getBbWidth() / 2.0 + reach;
            for (int i = 0; i < 2; i++) {
                double angle = source.getRandom().nextDouble() * Mth.TWO_PI;
                double out = width * Math.sqrt(source.getRandom().nextDouble());
                level.sendParticles(ParticleTypes.SNOWFLAKE, source.getX() + Math.cos(angle) * out, source.getY() + 0.2,
                        source.getZ() + Math.sin(angle) * out, 1, 0.0, 0.05, 0.0, 0.01);
            }
        }
        if (source.tickCount % EVERY != 0) {
            return;
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, source.getBoundingBox().inflate(reach),
                e -> e.isAlive() && !e.isSpectator() && RimefireCrown.canHarm(source, e))) {
            victim.addEffect(new MobEffectInstance(ModRegistries.RIMEFROST, TICKS, 0, true, true), source);
        }
    }
}

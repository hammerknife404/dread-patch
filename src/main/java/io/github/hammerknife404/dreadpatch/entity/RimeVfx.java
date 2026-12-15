package io.github.hammerknife404.dreadpatch.entity;

import io.github.hammerknife404.dreadpatch.DreadPatchConfig;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.particle.SparkParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Her spells drawn with Iron's own spell effects, recoloured to the Rimefrost's cyan (1.0.30, the owner: "Hook into Iron's
 * spells if legal to use more of its spell vfx or variants. Like withering Rimebolt could use a similar particle style that
 * firebolt has, just recolored? Keep these new spell vfx behind an on by default toggle in the mod configs"). Iron's
 * particle types are used as it registers them, through its own tintable options ({@link SparkParticleOptions},
 * {@link BlastwaveParticleOptions}): nothing of Iron's ships, as with any addon of it. All behind the server config's
 * {@code irons_spell_vfx} ({@link DreadPatchConfig#ironsSpellVfx}), which NeoForge sends its clients, so the trails (drawn
 * client-side) follow it too. On top of our own particles, never in place of them. Off by default since 1.0.31 (benched).
 */
public final class RimeVfx {
    /** The breath's cyan, and its pale core. */
    private static final Vector3f CYAN = new Vector3f(0.30F, 0.85F, 1.0F);
    private static final Vector3f PALE = new Vector3f(0.80F, 0.97F, 1.0F);
    /** Iron's firebolt's spiral: 4 a tick, a quarter block out, a turn every 7.5 ticks. */
    private static final int SPIRAL_STEPS = 4;
    private static final double SPIRAL_RADIUS = 0.25;
    private static final double SPIRAL_PERIOD = 7.5;

    private RimeVfx() {
    }

    public static boolean on() {
        return DreadPatchConfig.ironsSpellVfx();
    }

    private static ParticleOptions spark(boolean pale) {
        return new SparkParticleOptions(pale ? PALE : CYAN);
    }

    /**
     * Iron's firebolt's trail, recoloured (client side, each tick): its embers' spiral round the line it flew this tick,
     * here Iron's sparks in cyan and pale.
     */
    public static void spiralTrail(Entity bolt) {
        Level level = bolt.level();
        if (!level.isClientSide || !on() || bolt.tickCount < 2) {
            return;
        }
        Vec3 motion = bolt.getDeltaMovement();
        if (motion.lengthSqr() < 1.0E-6) {
            return;
        }
        Vec3 forward = motion.normalize();
        Vec3 side = forward.cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 1.0E-6) {
            side = forward.cross(new Vec3(1.0, 0.0, 0.0));
        }
        side = side.normalize();
        Vec3 up = side.cross(forward);
        double cy = bolt.getY() + bolt.getBbHeight() * 0.5;
        for (int i = 0; i < SPIRAL_STEPS; i++) {
            float t = (float) i / SPIRAL_STEPS;
            double x = Mth.lerp(t, bolt.getX() - motion.x, bolt.getX());
            double y = Mth.lerp(t, cy - motion.y, cy);
            double z = Mth.lerp(t, bolt.getZ() - motion.z, bolt.getZ());
            double angle = (bolt.tickCount + t) / SPIRAL_PERIOD * Math.PI * 2.0;
            double c = Math.cos(angle) * SPIRAL_RADIUS;
            double s = Math.sin(angle) * SPIRAL_RADIUS;
            level.addParticle(spark((i & 1) == 1), true, x + side.x * c + up.x * s, y + side.y * c + up.y * s, z + side.z * c + up.z * s,
                    (bolt.getRandom().nextDouble() - 0.5) * 0.05, (bolt.getRandom().nextDouble() - 0.5) * 0.05, (bolt.getRandom().nextDouble() - 0.5) * 0.05);
        }
    }

    /** A few of Iron's sparks off a breath of Rimefire Blast (client side), along {@code motion}. */
    public static void coneSparks(Level level, Vec3 from, Vec3 motion) {
        if (!level.isClientSide || !on()) {
            return;
        }
        level.addParticle(spark(level.random.nextBoolean()), from.x, from.y, from.z, motion.x * 1.2, motion.y * 1.2, motion.z * 1.2);
    }

    /**
     * Where a spell of hers bursts (server side, sent to those near): Iron's blastwave, a flat ring as wide as the burst's
     * {@code radius}, in cyan, and a spray of its sparks.
     */
    public static void burst(Level level, double x, double y, double z, double radius) {
        if (level.isClientSide || !on()) {
            return;
        }
        MagicManager.spawnParticles(level, new BlastwaveParticleOptions(CYAN, (float) radius), x, y, z, 1, 0.0, 0.0, 0.0, 0.0, true);
        MagicManager.spawnParticles(level, spark(false), x, y, z, Math.max(6, (int) Math.round(8 * radius)), 0.15, 0.15, 0.15, 0.25, false);
        MagicManager.spawnParticles(level, spark(true), x, y, z, Math.max(3, (int) Math.round(4 * radius)), 0.1, 0.1, 0.1, 0.18, false);
    }
}

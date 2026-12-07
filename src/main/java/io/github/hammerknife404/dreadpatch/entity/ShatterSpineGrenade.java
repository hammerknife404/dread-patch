package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.registry.IafParticles;
import io.github.hammerknife404.dreadpatch.magic.ShatterSpineRules;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The player's Shatter-Spine (1.0.19, {@code ShatterSpineSpell}): the dragons' core as a mid-range icy grenade,
 * lobbed under gravity ({@link ShatterSpineRules}). It bursts on touching anything, a block or anyone the
 * thrower may harm, or after {@link ShatterSpineRules#FUSE_TICKS}, into {@link ShatterSpineShard}s thrown up and
 * out to rain down round it (down and out off a ceiling; {@link ShatterSpineRules#shard}), which share one {@link ShatterSpineShard.Volley} (the per-victim cap). Drawn as the dragons' core
 * ({@code ShatterSpineRenderer}). Never saved.
 */
public class ShatterSpineGrenade extends ThrowableProjectile {
    private static final ParticleOptions ICE_SHARDS = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState());
    private static final ParticleOptions BONE_DUST = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());

    @Nullable
    private AbstractSpell spell;
    private int spellLevel = 1;
    private float shardDamage;

    public ShatterSpineGrenade(EntityType<? extends ShatterSpineGrenade> type, Level level) {
        super(type, level);
    }

    /** Thrown from {@code caster}'s eyes the way it looks. */
    public static ShatterSpineGrenade throwFrom(Level level, LivingEntity caster, AbstractSpell spell, int spellLevel, float shardDamage) {
        ShatterSpineGrenade grenade = new ShatterSpineGrenade(ModRegistries.SHATTER_SPINE_GRENADE.get(), level);
        grenade.setOwner(caster);
        grenade.spell = spell;
        grenade.spellLevel = spellLevel;
        grenade.shardDamage = shardDamage;
        Vec3 look = caster.getLookAngle();
        grenade.setPos(caster.getX() + look.x * 0.5, caster.getEyeY() - 0.3, caster.getZ() + look.z * 0.5);
        grenade.shoot(look.x, look.y, look.z, (float) ShatterSpineRules.THROW_SPEED, 0.0F);
        return grenade;
    }

    @Override
    protected double getDefaultGravity() {
        return ShatterSpineRules.GRAVITY;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(ModRegistries.RIME_SMOKE_SMALL.get(), this.getX(), this.getY(0.5), this.getZ(), 0.0, 0.0, 0.0);
            this.level().addParticle(IafParticles.DREAD_TORCH.get(), this.getRandomX(0.4), this.getY(0.5), this.getRandomZ(0.4), 0.0, 0.0, 0.0);
            if (this.tickCount % 3 == 0) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(0.5), this.getZ(), 0.0, 0.0, 0.0);
            }
        } else if (!this.isRemoved() && this.tickCount >= ShatterSpineRules.FUSE_TICKS) {
            this.burst(this.position().add(0.0, this.getBbHeight() * 0.5, 0.0), false);
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof ShatterSpineShard) && !(target instanceof ShatterSpineCore)
                && !(this.getOwner() != null && !RimefireCrown.canHarm(this.getOwner(), target));
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!this.level().isClientSide && !this.isRemoved()) {
            Vec3 at = hit.getLocation();
            boolean ceiling = false;
            if (hit instanceof BlockHitResult block) {
                // Back off the face it struck, so no shard starts inside the block.
                Vec3 normal = Vec3.atLowerCornerOf(block.getDirection().getNormal());
                at = at.add(normal.scale(0.3));
                ceiling = block.getDirection() == Direction.DOWN;
            }
            this.burst(at, ceiling);
        }
    }

    /** Bursts at {@code at} into shards thrown up and out (down and out off a {@code ceiling}), and is gone. */
    void burst(Vec3 at, boolean ceiling) {
        if (this.level() instanceof ServerLevel level && !this.isRemoved()) {
            Entity owner = this.getOwner();
            ShatterSpineShard.Volley volley = new ShatterSpineShard.Volley();
            int min = ShatterSpineRules.shardsMin(this.spellLevel);
            int shards = min + this.random.nextInt(ShatterSpineRules.shardsMax(this.spellLevel) - min + 1);
            for (int i = 0; i < shards; i++) {
                // Shrapnel: up and out, to rain down round the burst. Spread evenly round, each a little turned at random.
                double around = (i + this.random.nextDouble() * 0.6) / shards;
                double[] flight = ShatterSpineRules.shard(around, this.random.nextDouble(), this.random.nextDouble(), ceiling);
                ShatterSpineShard shard = new ShatterSpineShard(ModRegistries.SHATTER_SPINE_SHARD.get(), level);
                shard.setOwner(owner);
                if (this.spell != null) {
                    shard.thrownBy(this.spell, this.shardDamage, volley);
                }
                shard.setPos(at.x, at.y - shard.getBbHeight() * 0.5, at.z);
                shard.setDeltaMovement(flight[0], flight[1], flight[2]);
                level.addFreshEntity(shard);
            }
            level.sendParticles(new BlastwaveParticleOptions(new Vector3f(0.25F, 0.75F, 1.0F), 3.0F), at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(ModRegistries.RIME_FLAME_SMALL.get(), at.x, at.y, at.z, 24, 0.4, 0.4, 0.4, 0.2);
            level.sendParticles(ModRegistries.RIME_SMOKE_SMALL.get(), at.x, at.y, at.z, 12, 0.5, 0.4, 0.5, 0.08);
            level.sendParticles(ICE_SHARDS, at.x, at.y, at.z, 40, 0.6, 0.6, 0.6, 0.25);
            level.sendParticles(BONE_DUST, at.x, at.y, at.z, 16, 0.4, 0.4, 0.4, 0.15);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 2.0F, 0.6F);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6F, 1.6F);
        }
        this.discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    /** Never saved: it lasts two seconds at most. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}

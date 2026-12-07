package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Ice and Fire's dread scuttlers, the Dread's spiders (the owner's ask), spit a weakened Withering
 * Rime-Bolt at what they hunt: {@link #DAMAGE} + {@link #MAX_HEALTH_SHARE} of max health (at most
 * 20) and {@link #RIME_TICKS} of Withering Rime, from {@link #MIN_RANGE} to {@link #MAX_RANGE} blocks
 * (closer, they bite; since 0.75.1 they notice from 24 and open with webs, ScuttlerWebs), every 3-4 s. Every scuttler, hers or Ice and Fire's own; not
 * while rising out of the ground. The class is Ice and Fire's, so it's done from its tick.
 * <p>Dread Liches too (1.0.21, the owner: "Dread Liches can fire a weaker withering rimebolt attack scaled like the
 * scuttlers but on roughly double the cooldown so its lich skulls remain its primary attack. Its withering rimbebolt can
 * heal its dread lich caster"): the scuttler's bolt, every {@link #LICH_COOLDOWN} to {@link #LICH_COOLDOWN} +
 * {@link #LICH_COOLDOWN_SPREAD} - 1 ticks (120-160, its skulls' 100 being Ice and Fire's), out to {@link #LICH_MAX_RANGE}
 * (it keeps its distance). A bolt heals whoever shot it on a hit and its Withering Rime feeds them
 * ({@link WitheringRimeBolt}), a lich as a scuttler.
 */
public final class ScuttlerBolts {
    public static final float DAMAGE = 3.0F;
    public static final float MAX_HEALTH_SHARE = 0.04F;
    public static final int RIME_TICKS = 40;
    public static final double MIN_RANGE = 3.0;
    public static final double MAX_RANGE = 12.0;
    /** Ticks between bolts: 60 to 80. */
    static final int COOLDOWN = 60;
    static final int COOLDOWN_SPREAD = 21;
    /** A lich's: about double a scuttler's, so its skulls stay its main attack. */
    static final int LICH_COOLDOWN = 120;
    static final int LICH_COOLDOWN_SPREAD = 41;
    public static final double LICH_MAX_RANGE = 16.0;
    /** When its next bolt is ready (game time), in its persistent data. */
    static final String NEXT_BOLT = "dreadpatch:next_bolt";

    private ScuttlerBolts() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(ScuttlerBolts::onTick);
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof DreadScuttlerEntity scuttler) {
            if (scuttler.getAnimation() != DreadScuttlerEntity.ANIMATION_SPAWN) {
                spit(scuttler, MAX_RANGE, COOLDOWN, COOLDOWN_SPREAD);
            }
        } else if (event.getEntity() instanceof DreadLichEntity lich) {
            if (lich.getAnimation() != DreadLichEntity.ANIMATION_SPAWN) {
                spit(lich, LICH_MAX_RANGE, LICH_COOLDOWN, LICH_COOLDOWN_SPREAD);
            }
        }
    }

    /** A bolt at its target, if it's ready and its target in range and sight. */
    private static void spit(Mob mob, double maxRange, int cooldown, int spread) {
        if (mob.level().isClientSide || !mob.isAlive()) {
            return;
        }
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        long now = mob.level().getGameTime();
        CompoundTag data = mob.getPersistentData();
        if (now < data.getLong(NEXT_BOLT)) {
            return;
        }
        double distance = mob.distanceTo(target);
        if (distance < MIN_RANGE || distance > maxRange || !mob.hasLineOfSight(target)) {
            return;
        }
        WitheringRimeBolt bolt = new WitheringRimeBolt(mob.level(), mob, DAMAGE, MAX_HEALTH_SHARE, RIME_TICKS);
        bolt.setPos(mob.getX(), mob.getEyeY() - 0.2, mob.getZ());
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(bolt.position());
        bolt.shoot(aim.normalize());
        mob.level().addFreshEntity(bolt);
        mob.swing(InteractionHand.MAIN_HAND);
        mob.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.7F, mob instanceof DreadLichEntity ? 1.1F : 1.5F);
        data.putLong(NEXT_BOLT, now + cooldown + mob.getRandom().nextInt(spread));
    }
}

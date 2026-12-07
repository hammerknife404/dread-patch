package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadBeastEntity;
import com.iafenvoy.iceandfire.entity.DreadScuttlerEntity;
import io.github.hammerknife404.dreadpatch.DreadPatch;
import io.github.hammerknife404.dreadpatch.magic.SizeRules;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Dread beasts and scuttlers as strong as they're big ({@link SizeRules}, 0.99.0). Their size is Ice and Fire's, rolled
 * in its {@code finalizeSpawn} after every event of ours, and saved; so it's read on their ticks, a second apart (and on
 * the first), and their health and damage modifiers set to it whenever it differs from what they carry. Saved with them
 * (permanent modifiers), so a reload doesn't cut a big one's health to its kind's first. One at full health stays full as
 * its health grows.
 */
public final class DreadSizes {
    static final ResourceLocation HEALTH = DreadPatch.id("size_health");
    static final ResourceLocation DAMAGE = DreadPatch.id("size_damage");

    private DreadSizes() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadSizes::onTick);
        gameBus.addListener(DreadSizes::onJoin);
    }

    /** Its size, if it's a beast or scuttler; else NaN. */
    static float size(LivingEntity entity) {
        return entity instanceof DreadScuttlerEntity scuttler ? scuttler.getSize()
                : entity instanceof DreadBeastEntity beast ? beast.getSize() : Float.NaN;
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.tickCount % 20 != 1) {
            return;
        }
        float size = size(living);
        // Unrolled (1.0.0, the smoke test): one summoned with data skips Ice and Fire's finalizeSpawn, so its size stays 0,
        // and scaling by it cut its max health to 1. It keeps its kind's.
        if (Float.isNaN(size) || size < SizeRules.MIN_ROLLED) {
            return;
        }
        fitBox(living);
        if (living.level().isClientSide()) {
            return;
        }
        boolean full = living.getHealth() >= living.getMaxHealth();
        set(living, Attributes.ATTACK_DAMAGE, DAMAGE, SizeRules.damageBonus(size));
        if (set(living, Attributes.MAX_HEALTH, HEALTH, SizeRules.healthBonus(size)) && full) {
            living.setHealth(living.getMaxHealth());
        }
    }

    /** Sized as it joins a level (loaded, or spawned: its size is set by then), so it's never a tick in the wrong box. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity living && size(living) >= SizeRules.MIN_ROLLED) {
            fitBox(living);
        }
    }

    /**
     * Its box its size (1.0.22, probed): Ice and Fire sizes them by their age scale but never refreshes the box, so every
     * one kept a size-1 box (a scuttler's 1.5 x 1.3) until something else did, drawn larger or smaller than it.
     */
    private static void fitBox(LivingEntity living) {
        EntityDimensions box = living.getDimensions(living.getPose());
        if (Math.abs(box.height() - living.getBbHeight()) > 0.01F || Math.abs(box.width() - living.getBbWidth()) > 0.01F) {
            living.refreshDimensions();
        }
    }

    /** Its modifier for its size; whether it changed. */
    private static boolean set(LivingEntity living, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance == null) {
            return false;
        }
        AttributeModifier now = instance.getModifier(id);
        if (now != null && Math.abs(now.amount() - amount) < 1.0E-6) {
            return false;
        }
        instance.addOrReplacePermanentModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        return true;
    }
}

package io.github.hammerknife404.dreadpatch.effect;

import io.github.hammerknife404.dreadpatch.DreadPatchConfig;
import io.github.hammerknife404.dreadpatch.entity.RimefrostDragon;
import io.github.hammerknife404.dreadpatch.entity.RisenDread;
import io.github.hammerknife404.dreadpatch.magic.DreadDebuffs;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import io.github.hammerknife404.dreadpatch.world.Dreadlands;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.Nullable;

/** Game-bus rules for her effects. */
public final class DreadEvents {
    private DreadEvents() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadEvents::onHeal);
        gameBus.addListener(DreadEvents::onEffectApplicable);
        RimeSiphon.register(gameBus);
        DreadHits.register(gameBus);
        WebEase.register(gameBus);
    }

    /**
     * Nothing heals under Withering Rime: regeneration, potions, food and mod healing alike. But Hearthblood (1.0.11) lets half
     * of each heal through at I, all of it at II ({@link DreadDebuffs#healThrough}).
     */
    private static void onHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect(ModRegistries.WITHERING_RIME)) {
            return;
        }
        MobEffectInstance hearth = entity.getEffect(ModRegistries.HEARTHBLOOD);
        float share = DreadDebuffs.healThrough(hearth == null ? -1 : hearth.getAmplifier());
        if (share <= 0.0F) {
            event.setCanceled(true);
        } else if (share < 1.0F) {
            event.setAmount(event.getAmount() * share);
        }
    }

    /**
     * Pure Dread doesn't wither the Dread (the queen, her court and Ice and Fire's dread mobs), and
     * they see and walk through its storms, and its cold doesn't slow them (Rimefrost): they're of them.
     */
    private static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (RisenDread.dread(event.getEntity())
                && (event.getEffectInstance().is(ModRegistries.WITHERING_RIME) || event.getEffectInstance().is(ModRegistries.WHITEOUT)
                || event.getEffectInstance().is(ModRegistries.RIMEFROST) || infection(event.getEffectInstance()))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
        if (outsidersGift(event.getEntity(), event.getEffectInstance(), event.getEffectSource())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
        // Wither neither (0.99.2, the owner: "Also add wither immunity to all dreadlands mobs. The withering roses cause them
        // harm and thats silly"): the Dread anywhere, and every other mob while it's in the Dreadlands (its strays, zombies,
        // ice spiders), where the plains' grave patches grow wither roses. Players still feel them.
        if (event.getEffectInstance().is(MobEffects.WITHER)
                && (RisenDread.dread(event.getEntity())
                || event.getEntity() instanceof Mob && Dreadlands.is(event.getEntity().level()))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /**
     * A wild Rimefrost dragon (Syndrigossa too) takes no beacon's blessing nor anyone's gift (1.0.11, the owner: "wild rimefrost
     * dragons are accepting friendly beacon/potion effects - filters double checked on beacons"): Friendly Beacons counts a
     * dragon with no owner as a passive mob, neither hostile (not an {@code Enemy}) nor anyone's pet. So it refuses a helpful
     * effect that's a beacon's or conduit's (ambient) or laid by someone not of the Dread (a thrown or lingering potion's
     * thrower, an arrow's shooter). A tamed one (Create Rimefrost Dragon's) takes them as any pet does.
     */
    static boolean outsidersGift(LivingEntity entity, MobEffectInstance effect, @Nullable Entity source) {
        if (!(entity instanceof RimefrostDragon dragon) || dragon.getOwnerUUID() != null
                || effect.getEffect().value().getCategory() != MobEffectCategory.BENEFICIAL) {
            return false;
        }
        return effect.isAmbient() || source != null && !RisenDread.dread(source);
    }

    /**
     * An infection mod's effect (0.85.0, the owner: "Blacklist all Dread and Rimefire mobs from body-conversion/infection
     * mods (e.g., Spore, The Flesh That Hates)"): one of a mod named in the config's {@code infection_mods}. Both those
     * mods infect, and convert, through their effects (The Flesh That Hates' {@code flesh_that_hates:flesh_infection}),
     * so the Dread refusing them is never infected.
     */
    static boolean infection(MobEffectInstance effect) {
        return effect.getEffect().unwrapKey().map(key -> DreadPatchConfig.infectionMods()
                .contains(key.location().getNamespace())).orElse(false);
    }
}

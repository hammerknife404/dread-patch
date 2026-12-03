package io.github.hammerknife404.dreadpatch.entity;

import com.iafenvoy.iceandfire.entity.DreadLichEntity;
import com.iafenvoy.iceandfire.entity.DreadLichSkullEntity;
import com.iafenvoy.iceandfire.registry.IafItems;
import io.github.hammerknife404.dreadpatch.magic.SkullRules;
import io.github.hammerknife404.dreadpatch.registry.ModRegistries;
import io.github.hammerknife404.dreadpatch.spell.LichSkullSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A Dread Lich casting its staff's Lich Skull (0.98.24, the owner: "Dread lich also gets this spell baked into the dread
 * lich staff. Makes sure the dread lich can use its own spell, currently it does not"). Ice and Fire's lich looses its
 * own skull every 5 s, one that steers at its target as it likes, outside the spell; since 0.98.5 the staff in its hand
 * holds Lich Skull instead. So that skull is turned away as it comes into the world, and on the lich's next tick it casts
 * the spell: a volley of {@link SkullRules#lichLevel} skulls, at its staff's level or its difficulty's (its own target
 * first, then others against it), with the spell's damage and spell power. Ice and Fire's cooldown, swing, sound and
 * summoning stand.
 */
public final class DreadLichCasting {
    /** Liches whose skull was turned away this tick, to cast on their next. */
    private static final Set<DreadLichEntity> CASTING = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private DreadLichCasting() {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(DreadLichCasting::onJoin);
        gameBus.addListener(DreadLichCasting::onTick);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        // Ice and Fire's own skull, not ours (a subclass of it), loosed by a lich with its staff.
        if (event.getLevel().isClientSide() || event.getEntity().getClass() != DreadLichSkullEntity.class
                || !(((DreadLichSkullEntity) event.getEntity()).getOwner() instanceof DreadLichEntity lich) || !holdsStaff(lich)) {
            return;
        }
        event.setCanceled(true);
        CASTING.add(lich);
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof DreadLichEntity lich) || lich.level().isClientSide() || !CASTING.remove(lich) || !lich.isAlive()) {
            return;
        }
        int level = SkullRules.lichLevel(staffLevel(lich.getMainHandItem()), lich.level().getDifficulty().getId());
        LichSkullSpell spell = ModRegistries.LICH_SKULL_SPELL.get();
        // One skull, at its level's power (1.0.7, the owner: "Reduce lich projeciles shot by dread lich and queen to only 1";
        // a volley of a skull a level until then). A player's spell still fans its level's.
        LichSkullSpell.volley(lich.level(), lich, SkullRules.LICH_SKULLS, spell.getSpellPower(level, lich));
    }

    static boolean holdsStaff(DreadLichEntity lich) {
        return lich.getMainHandItem().is(IafItems.LICH_STAFF.get());
    }

    /** Lich Skull's level in {@code staff}'s spells, or 1. */
    static int staffLevel(ItemStack staff) {
        if (!ISpellContainer.isSpellContainer(staff)) {
            return 1;
        }
        for (SpellSlot slot : ISpellContainer.get(staff).getActiveSpells()) {
            if (slot.getSpell() == ModRegistries.LICH_SKULL_SPELL.get()) {
                return slot.getLevel();
            }
        }
        return 1;
    }
}

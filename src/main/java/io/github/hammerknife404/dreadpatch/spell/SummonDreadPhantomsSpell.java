package io.github.hammerknife404.dreadpatch.spell;

import io.github.hammerknife404.dreadpatch.entity.SummonedCourt;
import io.github.hammerknife404.dreadpatch.magic.PhantomRules;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Summon Dread Phantoms (0.45.0): dread phantoms rise over the caster and fight for them for a
 * minute, by a summoned court's rules ({@link SummonedCourt#raisePhantoms}). The owner: a spell scroll
 * players can learn, not on her staff; ours: 90 s cooldown. Three levels since 1.0.3, 2, 3 and 5 phantoms,
 * the third legendary (Iron's gives the top level legendary; epic below); one level of two until then.
 */
public class SummonDreadPhantomsSpell extends RimefrostSpell {
    public SummonDreadPhantomsSpell() {
        super("summon_dread_phantoms", new DefaultConfig()
                .setMinRarity(SpellRarity.EPIC)
                .setSchoolResource(DreadSpells.RIMEFROST)
                .setMaxLevel(PhantomRules.SPELL_MAX_LEVEL)
                .setCooldownSeconds(90)
                .setAllowCrafting(false)
                .build());
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 0;
        this.baseManaCost = 50;
        this.manaCostPerLevel = 0;
        this.castTime = 0;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public boolean allowLooting() {
        return false;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.dreadpatch.phantoms", PhantomRules.spellCount(spellLevel)),
                Component.translatable("ui.dreadpatch.court_seconds", PhantomRules.SPELL_SECONDS));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        if (level instanceof ServerLevel server) {
            SummonedCourt.raisePhantoms(server, entity, spellLevel);
        }
        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}

package io.github.hammerknife404.dreadpatch.spell;

import io.github.hammerknife404.dreadpatch.entity.SummonedCourt;
import io.github.hammerknife404.dreadpatch.magic.SummonRules;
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
 * Summon Dread Beast (0.98.2, the owner's handoff: "Add Summon Dread Beast spell: Rank 1 summons 2 Dread Beasts capable of
 * entering 1x1 spaces"): {@link SummonRules#beastCount} small dread beasts rise round the caster and fight for them for a
 * minute by a summoned court's rules ({@link SummonedCourt#raiseBeastSpell}), each small enough for a 1 by 1 hole. Made
 * at Iron's Scroll Forge (dread shard focus, from common ink), as Summon Dread Fish; in her loot and the spire summit
 * chest's.
 */
public class SummonDreadBeastSpell extends RimefrostSpell {
    public SummonDreadBeastSpell() {
        super("summon_dread_beast", new DefaultConfig()
                .setMinRarity(SpellRarity.COMMON)
                .setSchoolResource(DreadSpells.RIMEFROST)
                .setMaxLevel(SummonRules.BEAST_SPELL_MAX_LEVEL)
                .setCooldownSeconds(60)
                .setAllowCrafting(true)
                .build());
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 0;
        this.baseManaCost = 40;
        this.manaCostPerLevel = 10;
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
                Component.translatable("ui.dreadpatch.dread_beasts", SummonRules.beastCount(spellLevel)),
                Component.translatable("ui.dreadpatch.court_seconds", SummonRules.BEAST_SPELL_SECONDS));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        if (level instanceof ServerLevel server) {
            SummonedCourt.raiseBeastSpell(server, entity, spellLevel);
        }
        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }
}

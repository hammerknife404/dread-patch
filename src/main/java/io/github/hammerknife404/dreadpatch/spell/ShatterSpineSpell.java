package io.github.hammerknife404.dreadpatch.spell;

import io.github.hammerknife404.dreadpatch.entity.ShatterSpineGrenade;
import io.github.hammerknife404.dreadpatch.magic.DragonBreath;
import io.github.hammerknife404.dreadpatch.magic.ShatterSpineRules;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Shatter-Spine (1.0.19), the Rimefrost dragons' charge as the player's own (the owner: "a mid range icy
 * grenade"): a core lobbed where the caster looks, bursting on whatever it touches into shards flung every way
 * ({@link ShatterSpineGrenade}, {@link ShatterSpineRules}). Each shard cuts everyone within 1.5 blocks of where it
 * lands the caster may harm, for its damage (spell power times {@link ShatterSpineRules#shardDamage}), and leaves
 * Withering Rime; a throw's shards hit any one victim in full only three times. A player's only: no mob casts it.
 * Its scroll comes from the hearts of wild Rimefrost dragons and Syndrigossa (the owner's pick), and the queen's
 * table; kept out of Iron's random loot, as all of hers; made at the Scroll Forge from rare ink up (1.0.35).
 */
public class ShatterSpineSpell extends RimefrostSpell {
    public ShatterSpineSpell() {
        super("shatter_spine", new DefaultConfig()
                .setMinRarity(SpellRarity.RARE)
                .setSchoolResource(DreadSpells.RIMEFROST)
                .setMaxLevel(ShatterSpineRules.MAX_LEVEL)
                .setCooldownSeconds(7)
                .setAllowCrafting(true)
                .build());
        // Spell power is a multiplier here: the shard's own damage by level is ShatterSpineRules'.
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 0;
        this.baseManaCost = 30;
        this.manaCostPerLevel = 5;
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
                Component.translatable("ui.dreadpatch.shard_damage", Utils.stringTruncation(this.getShardDamage(spellLevel, caster), 2)),
                Component.translatable("ui.dreadpatch.shards", ShatterSpineRules.shardsMin(spellLevel) + "-" + ShatterSpineRules.shardsMax(spellLevel)),
                Component.translatable("ui.dreadpatch.withering_rime_seconds", Utils.stringTruncation(DragonBreath.RIME_TICKS / 20.0F, 1)));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData magicData) {
        if (!level.isClientSide) {
            level.addFreshEntity(ShatterSpineGrenade.throwFrom(level, caster, this, spellLevel, this.getShardDamage(spellLevel, caster)));
        }
        super.onCast(level, spellLevel, caster, castSource, magicData);
    }

    /** One shard's damage, before the per-victim cap. */
    public float getShardDamage(int spellLevel, LivingEntity caster) {
        return ShatterSpineRules.shardDamage(spellLevel) * this.getSpellPower(spellLevel, caster);
    }
}
